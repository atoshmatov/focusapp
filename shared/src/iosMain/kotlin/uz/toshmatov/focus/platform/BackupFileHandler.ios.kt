package uz.toshmatov.focus.platform

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.stringWithContentsOfURL
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIPopoverArrowDirectionAny
import platform.UIKit.popoverPresentationController
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.UniformTypeIdentifiers.UTTypePlainText
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Share sheet for export (Save to Files, AirDrop, Mail...), document picker for import. */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosBackupFileHandler : BackupFileHandler {

    /** Held while the picker is up: UIKit keeps its delegate weakly. */
    private var pickerDelegate: PickerDelegate? = null

    override suspend fun export(fileName: String, content: String): Boolean {
        val path = NSTemporaryDirectory() + fileName
        val written = (content as NSString).writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
        if (!written) return false
        val presenter = topViewController() ?: return false
        return suspendCancellableCoroutine { cont ->
            val sheet = UIActivityViewController(activityItems = listOf(NSURL.fileURLWithPath(path)), applicationActivities = null)
            sheet.completionWithItemsHandler = { _, completed, _, _ ->
                NSFileManager.defaultManager.removeItemAtPath(path, error = null)
                if (cont.isActive) cont.resume(completed)
            }
            // iPad presents the sheet as a popover and needs an anchor.
            sheet.popoverPresentationController?.apply {
                sourceView = presenter.view
                sourceRect = presenter.view.bounds
                permittedArrowDirections = UIPopoverArrowDirectionAny
            }
            presenter.presentViewController(sheet, animated = true, completion = null)
        }
    }

    override suspend fun pick(): String? {
        val presenter = topViewController() ?: return null
        return suspendCancellableCoroutine { cont ->
            val delegate = PickerDelegate(
                onPicked = { url ->
                    pickerDelegate = null
                    val accessed = url.startAccessingSecurityScopedResource()
                    try {
                        val size = NSFileManager.defaultManager.attributesOfItemAtPath(url.path ?: "", error = null)
                            ?.get("NSFileSize") as? Number
                        if (size != null && size.toLong() > MAX_BACKUP_BYTES) {
                            cont.resumeWithException(IllegalStateException("Backup file too large"))
                        } else {
                            val text = NSString.stringWithContentsOfURL(url, encoding = NSUTF8StringEncoding, error = null)
                            if (text != null) cont.resume(text) else cont.resumeWithException(IllegalStateException("Unreadable backup file"))
                        }
                    } finally {
                        if (accessed) url.stopAccessingSecurityScopedResource()
                    }
                },
                onCancelled = {
                    pickerDelegate = null
                    if (cont.isActive) cont.resume(null)
                }
            )
            pickerDelegate = delegate
            val picker = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeJSON, UTTypePlainText), asCopy = true)
            picker.delegate = delegate
            picker.allowsMultipleSelection = false
            presenter.presentViewController(picker, animated = true, completion = null)
        }
    }

    private class PickerDelegate(
        private val onPicked: (NSURL) -> Unit,
        private val onCancelled: () -> Unit
    ) : NSObject(), UIDocumentPickerDelegateProtocol {
        override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
            val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
            if (url != null) onPicked(url) else onCancelled()
        }

        override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = onCancelled()
    }

    private fun topViewController(): UIViewController? {
        val scene = UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
            ?: UIApplication.sharedApplication.connectedScenes.filterIsInstance<UIWindowScene>().firstOrNull()
        var top = (scene?.windows?.firstOrNull { (it as? platform.UIKit.UIWindow)?.isKeyWindow() == true }
            ?: scene?.windows?.firstOrNull()) as? platform.UIKit.UIWindow
        var controller = top?.rootViewController
        while (controller?.presentedViewController != null) controller = controller.presentedViewController
        return controller
    }
}

actual fun createPlatformBackupFileHandler(): BackupFileHandler = IosBackupFileHandler()
