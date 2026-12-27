package pt.canja.api.listing.internal.core.application.port

import pt.canja.api.listing.internal.core.domain.Listing
import pt.canja.api.platform.files.FileKey
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.Languages
import pt.canja.api.shared.ListingId

interface ListingRepository {
    fun find(
        account: AccountId,
        id: ListingId,
    ): Listing?

    fun findAll(
        account: AccountId,
        ids: List<ListingId>,
    ): List<Listing>

    fun insert(listing: Listing)

    fun update(listing: Listing): Boolean

    fun delete(listing: Listing)

    fun photoKeys(account: AccountId): Set<FileKey>

    fun nameOnlyIn(
        account: AccountId,
        languages: Languages,
    ): List<ListingId>
}
