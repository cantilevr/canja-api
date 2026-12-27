package pt.canja.api.cellar.internal.adapter.web

import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import pt.canja.api.cellar.internal.core.application.command.ChangePhoto
import pt.canja.api.cellar.internal.core.application.command.ChangeSheet
import pt.canja.api.cellar.internal.core.application.command.RemovePhoto
import pt.canja.api.cellar.internal.core.application.command.RemoveSheet
import pt.canja.api.cellar.internal.core.application.query.PreparePhotoUpload
import pt.canja.api.cellar.internal.core.application.query.PrepareSheetUpload
import pt.canja.api.cellar.internal.core.domain.error.CellarErrors
import pt.canja.api.listing.ListingCodes
import pt.canja.api.platform.command.Dispatcher
import pt.canja.api.platform.error.PlatformErrors
import pt.canja.api.platform.files.FileKey
import pt.canja.api.platform.web.Refuses
import pt.canja.api.platform.web.Sends
import pt.canja.api.platform.web.UploadResponse
import pt.canja.api.shared.AccountId
import pt.canja.api.shared.ListingId
import java.util.UUID

@RestController
class WineFileController(
    private val dispatcher: Dispatcher,
) {
    @PostMapping(
        "/accounts/{accountId}/cellar/wines/{wineId}/photo/upload",
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    @Sends(PreparePhotoUpload.Query::class)
    @Refuses(ListingCodes.PHOTO_WRONG_TYPE, ListingCodes.PHOTO_TOO_LARGE)
    fun preparePhotoUpload(
        @PathVariable accountId: UUID,
        @PathVariable wineId: UUID,
        @RequestBody request: PreparePhotoUploadRequest,
    ): UploadResponse =
        UploadResponse.of(
            dispatcher.ask(
                PreparePhotoUpload.Query(
                    AccountId(accountId),
                    ListingId(wineId),
                    request.contentType,
                    request.size,
                ),
            ),
        )

    @PutMapping(
        "/accounts/{accountId}/cellar/wines/{wineId}/photo",
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    @Sends(ChangePhoto.Command::class)
    @Refuses(
        ListingCodes.PHOTO_NOT_UPLOADED,
        ListingCodes.PHOTO_WRONG_TYPE,
        ListingCodes.PHOTO_TOO_LARGE,
        PlatformErrors.CONFLICT_STALE,
        CellarErrors.WINE_NOT_FOUND,
        PlatformErrors.SERVER_UNAVAILABLE,
    )
    fun changePhoto(
        @PathVariable accountId: UUID,
        @PathVariable wineId: UUID,
        @RequestBody request: FileRequest,
    ): WineResponse =
        WineResponse.of(
            dispatcher.send(
                ChangePhoto.Command(
                    AccountId(accountId),
                    ListingId(wineId),
                    request.version,
                    FileKey(request.key),
                ),
            ),
        )

    @DeleteMapping(
        "/accounts/{accountId}/cellar/wines/{wineId}/photo",
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    @Sends(RemovePhoto.Command::class)
    @Refuses(PlatformErrors.CONFLICT_STALE, CellarErrors.WINE_NOT_FOUND)
    fun removePhoto(
        @PathVariable accountId: UUID,
        @PathVariable wineId: UUID,
        @RequestParam version: Long,
    ): WineResponse =
        WineResponse.of(
            dispatcher.send(RemovePhoto.Command(AccountId(accountId), ListingId(wineId), version)),
        )

    @PostMapping(
        "/accounts/{accountId}/cellar/wines/{wineId}/sheet/upload",
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    @Sends(PrepareSheetUpload.Query::class)
    @Refuses(CellarErrors.SHEET_WRONG_TYPE, CellarErrors.SHEET_TOO_LARGE)
    fun prepareSheetUpload(
        @PathVariable accountId: UUID,
        @PathVariable wineId: UUID,
        @RequestBody request: PrepareSheetUploadRequest,
    ): UploadResponse =
        UploadResponse.of(
            dispatcher.ask(
                PrepareSheetUpload.Query(
                    AccountId(accountId),
                    ListingId(wineId),
                    request.contentType,
                    request.size,
                ),
            ),
        )

    @PutMapping(
        "/accounts/{accountId}/cellar/wines/{wineId}/sheet",
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    @Sends(ChangeSheet.Command::class)
    @Refuses(
        CellarErrors.SHEET_NOT_UPLOADED,
        CellarErrors.SHEET_WRONG_TYPE,
        CellarErrors.SHEET_TOO_LARGE,
        PlatformErrors.CONFLICT_STALE,
        CellarErrors.WINE_NOT_FOUND,
        PlatformErrors.SERVER_UNAVAILABLE,
    )
    fun changeSheet(
        @PathVariable accountId: UUID,
        @PathVariable wineId: UUID,
        @RequestBody request: FileRequest,
    ): WineResponse =
        WineResponse.of(
            dispatcher.send(
                ChangeSheet.Command(
                    AccountId(accountId),
                    ListingId(wineId),
                    request.version,
                    FileKey(request.key),
                ),
            ),
        )

    @DeleteMapping(
        "/accounts/{accountId}/cellar/wines/{wineId}/sheet",
        produces = [MediaType.APPLICATION_JSON_VALUE],
    )
    @Sends(RemoveSheet.Command::class)
    @Refuses(PlatformErrors.CONFLICT_STALE, CellarErrors.WINE_NOT_FOUND)
    fun removeSheet(
        @PathVariable accountId: UUID,
        @PathVariable wineId: UUID,
        @RequestParam version: Long,
    ): WineResponse =
        WineResponse.of(
            dispatcher.send(RemoveSheet.Command(AccountId(accountId), ListingId(wineId), version)),
        )
}
