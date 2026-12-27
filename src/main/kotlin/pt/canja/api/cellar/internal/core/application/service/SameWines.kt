package pt.canja.api.cellar.internal.core.application.service

import org.springframework.stereotype.Component
import pt.canja.api.cellar.internal.core.application.port.WineRepository
import pt.canja.api.cellar.internal.core.domain.Grapes
import pt.canja.api.cellar.internal.core.domain.WineFacts
import pt.canja.api.cellar.internal.core.domain.WineIdentity
import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.listing.ListingApi
import pt.canja.api.listing.TranslatedText
import pt.canja.api.platform.command.LockSpace
import pt.canja.api.platform.command.TransactionLocks
import pt.canja.api.platform.error.Refused
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId

@Component
class SameWines(
    private val wines: WineRepository,
    private val listings: ListingApi,
    private val locks: TransactionLocks,
) {
    fun lock(account: AccountId) = locks.lock(LockSpace.WINE_IDENTITY, account.value.toString())

    fun check(
        account: AccountId,
        facts: WineFacts,
        name: TranslatedText?,
        except: ListingId?,
    ) {
        val producer = facts.producer ?: return
        val identity = identityOf(facts, name) ?: return
        val candidates = wines.findSame(account, producer, facts.vintage, except)
        if (candidates.isEmpty()) return
        val names = listings.getAll(account, candidates).associate { it.id to it.name }
        val same = candidates.firstOrNull { identityOf(facts, names[it])?.sameAs(identity) == true }
        if (same != null) throw Refused(CellarErrors.WINE_DUPLICATE, mapOf("wine" to same.value))
    }

    fun checkWithin(
        account: AccountId,
        wine: NewWine,
        before: List<NewWine>,
    ) {
        val producer = wine.facts.producer ?: return
        val identity = identityOf(wine.facts, wine.listing.name) ?: return
        val named =
            before.filter {
                it.facts.producer != null &&
                    it.facts.vintage?.year == wine.facts.vintage?.year &&
                    identityOf(wine.facts, it.listing.name)?.sameAs(identity) == true
            }
        if (named.isEmpty()) return
        val alike =
            wines.producersAlike(
                account,
                producer,
                named.map { checkNotNull(it.facts.producer) },
            )
        val twin = alike.firstOrNull()?.let(named::get) ?: return
        throw Refused(CellarErrors.WINE_DUPLICATE, mapOf("index" to twin.index))
    }

    fun grapesAlike(
        account: AccountId,
        grapes: Grapes,
    ): Boolean = grapes.values.size > 1 && wines.grapesAlike(account, grapes)

    private fun identityOf(
        facts: WineFacts,
        name: TranslatedText?,
    ): WineIdentity? = WineIdentity.of(facts, name?.values?.values.orEmpty())
}
