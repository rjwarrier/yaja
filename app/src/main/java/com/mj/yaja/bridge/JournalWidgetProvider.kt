package com.mj.yaja.bridge

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.OperationCanceledException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking

/**
 * The read-only snapshot for Nerd Widgets. Only that app, signed with the same key as this one, is
 * answered; Android is asked on every call, so no certificate is stored here.
 */
class JournalWidgetProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
        cancellationSignal: CancellationSignal?
    ): Cursor {
        val context = requireTrustedCaller()
        require(uri.toString() == SNAPSHOT_URI) { "Unknown URI" }
        cancellationSignal?.throwIfCanceled()
        if (!JournalWidgetBridge.isShared(context)) return row("disabled")
        val json = JournalWidgetBridge.current(context) ?: awaitSnapshot(context, cancellationSignal)
        return if (json != null) row("ok", json) else row("unavailable")
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor = query(uri, projection, selection, selectionArgs, sortOrder, null)

    private fun awaitSnapshot(context: Context, signal: CancellationSignal?): String? =
        try {
            runBlocking {
                val waiting = coroutineContext[Job]
                signal?.setOnCancelListener { waiting?.cancel() }
                JournalWidgetBridge.awaitCurrent(context, READY_TIMEOUT_MS)
            }
        } catch (_: CancellationException) {
            throw OperationCanceledException()
        } finally {
            signal?.setOnCancelListener(null)
        }

    private fun row(status: String, json: String? = null): Cursor =
        MatrixCursor(arrayOf("status", "snapshot_json"), 1).apply { addRow(arrayOf(status, json)) }

    private fun requireTrustedCaller(): Context {
        val context = requireNotNull(context)
        val trusted = callingPackage == JournalWidgetBridge.CLIENT_PACKAGE &&
            context.packageManager.checkSignatures(
                context.packageName,
                JournalWidgetBridge.CLIENT_PACKAGE
            ) == PackageManager.SIGNATURE_MATCH
        if (!trusted) throw SecurityException("Not available to this app")
        return context
    }

    private fun refuse(): Nothing {
        requireTrustedCaller()
        throw UnsupportedOperationException("Read-only snapshot")
    }

    override fun getType(uri: Uri): String? = refuse()
    override fun getStreamTypes(uri: Uri, mimeTypeFilter: String): Array<String>? = refuse()
    override fun insert(uri: Uri, values: ContentValues?): Uri? = refuse()
    override fun bulkInsert(uri: Uri, values: Array<out ContentValues>): Int = refuse()
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = refuse()
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = refuse()
    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? = refuse()
    override fun openFile(uri: Uri, mode: String) = refuse()
    override fun openAssetFile(uri: Uri, mode: String) = refuse()

    private companion object {
        private const val SNAPSHOT_URI = "content://com.mj.yaja.journalwidget/v1/snapshot"
        // Nerd Widgets gives up after three seconds, which may include starting this app.
        private const val READY_TIMEOUT_MS = 1_500L
    }
}
