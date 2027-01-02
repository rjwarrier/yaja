package com.mj.yaja.data.storage

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.time.LocalDate

/** A file or folder as its parent's listing describes it. */
internal data class ListedDocument(
    val id: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val modifiedAt: Long
)

/**
 * Lists a picked folder with one request per folder. DocumentFile asks the storage provider again
 * for the name and type of every single file, which is slow for Drive and SD cards.
 */
internal class SafFolderLister(
    private val context: Context,
    private val treeUri: Uri,
    private val logError: (String, Exception) -> Unit
) {
    val rootId: String =
        if (DocumentsContract.isDocumentUri(context, treeUri)) DocumentsContract.getDocumentId(treeUri)
        else DocumentsContract.getTreeDocumentId(treeUri)

    fun uriOf(document: ListedDocument): Uri =
        DocumentsContract.buildDocumentUriUsingTree(treeUri, document.id)

    /** What is in a folder; empty when it can't be read, as with DocumentFile. */
    fun children(folderId: String): List<ListedDocument> {
        val found = mutableListOf<ListedDocument>()
        try {
            context.contentResolver.query(
                DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, folderId),
                COLUMNS, null, null, null
            )?.use { rows ->
                while (rows.moveToNext()) {
                    found += ListedDocument(
                        id = rows.getString(0) ?: continue,
                        name = rows.getString(1) ?: continue,
                        isDirectory = rows.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR,
                        size = if (rows.isNull(3)) 0L else rows.getLong(3),
                        modifiedAt = if (rows.isNull(4)) 0L else rows.getLong(4)
                    )
                }
            }
        } catch (e: Exception) {
            logError("Failed to list a journal folder", e)
        }
        return found
    }

    private companion object {
        val COLUMNS = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
    }
}

/** Every `year/month/yyyy-mm-dd.md` file below [rootId], ignoring anything else in the folder. */
internal fun listDayFiles(
    rootId: String,
    children: (String) -> List<ListedDocument>
): List<Pair<LocalDate, ListedDocument>> {
    fun numberedFolders(id: String) =
        children(id).filter { it.isDirectory && it.name.toIntOrNull() != null }
    return numberedFolders(rootId)
        .flatMap { year -> numberedFolders(year.id) }
        .flatMap { month -> children(month.id) }
        .mapNotNull { file ->
            if (file.isDirectory || !file.name.endsWith(".md")) return@mapNotNull null
            runCatching { LocalDate.parse(file.name.removeSuffix(".md")) }.getOrNull()?.let { it to file }
        }
}
