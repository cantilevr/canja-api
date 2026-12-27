package pt.canja.api.cellar.internal.core.application.port

import pt.canja.api.cellar.internal.core.domain.Grapes
import pt.canja.api.cellar.internal.core.domain.Producer
import pt.canja.api.cellar.internal.core.domain.Vintage
import pt.canja.api.cellar.internal.core.domain.Wine
import pt.canja.api.platform.files.FileKey
import pt.canja.api.platform.web.Page
import pt.canja.api.platform.web.PageRequest
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId

interface WineRepository {
    fun find(
        account: AccountId,
        id: ListingId,
    ): Wine?

    fun lock(
        account: AccountId,
        id: ListingId,
    ): Wine?

    fun page(
        account: AccountId,
        request: PageRequest,
        query: WineQuery,
    ): Page<Wine>

    fun count(
        account: AccountId,
        query: WineQuery,
    ): Long

    fun countPublished(
        account: AccountId,
        ids: List<ListingId>,
    ): Long

    fun insert(wine: Wine)

    fun update(wine: Wine): Wine?

    fun delete(
        account: AccountId,
        id: ListingId,
        version: Long,
    ): Boolean

    fun suggest(
        account: AccountId,
        field: SuggestionField,
        prefix: String,
    ): List<String>

    fun filters(account: AccountId): WineFilters

    fun sheetKeys(account: AccountId): Set<FileKey>

    fun findSame(
        account: AccountId,
        producer: Producer,
        vintage: Vintage?,
        except: ListingId?,
    ): List<ListingId>

    fun producersAlike(
        account: AccountId,
        producer: Producer,
        others: List<Producer>,
    ): List<Int>

    fun grapesAlike(
        account: AccountId,
        grapes: Grapes,
    ): Boolean
}
