package pt.canja.api.listing.internal.core.application.permission

import pt.canja.api.platform.security.DeclaredPermissions
import pt.canja.api.platform.security.Permission
import pt.canja.api.shared.Module

object ListingPermissions : DeclaredPermissions {
    val PHOTOS_SWEEP = Permission(Module.LISTING, "photos", "sweep")

    override val system = setOf(PHOTOS_SWEEP)
}
