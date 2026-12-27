package pt.canja.api.identity.testing

import org.springframework.boot.test.context.TestComponent
import org.springframework.transaction.event.TransactionalEventListener
import pt.canja.api.identity.events.SignInLinkRequested
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.PersonId
import java.util.concurrent.CopyOnWriteArrayList

@TestComponent
class RequestedLinks {
    private val published = CopyOnWriteArrayList<SignInLinkRequested>()

    @TransactionalEventListener
    fun on(event: SignInLinkRequested) {
        published += event
    }

    fun latestIn(account: AccountId): SignInLinkRequested? =
        published.lastOrNull {
            it.account ==
                account
        }

    fun latestFor(person: PersonId): SignInLinkRequested? =
        published.lastOrNull {
            it.person ==
                person
        }

    fun allFor(person: PersonId): List<SignInLinkRequested> =
        published.filter { it.person == person }
}
