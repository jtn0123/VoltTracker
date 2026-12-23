package com.volttracker.obdpoc.hub

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.volttracker.obdpoc.widget.WidgetSnapshotStore

/**
 * Tells the Hub the car's last known charge, in one row: `level`, `text` and `as_of_ms`. Read-only,
 * and only for the Hub ([HubApp]). It reads the widget's saved snapshot, so it neither starts a
 * session nor shares anything else (no VIN, location or trips).
 */
class HubStatusProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val app = checkNotNull(context)
        if (!HubApp.isHub(app.packageManager, callingPackage)) {
            throw SecurityException("Only the Hub may read this")
        }
        val status = hubStatus(WidgetSnapshotStore(app).read(), System.currentTimeMillis(), app.resources)
        return MatrixCursor(COLUMNS, 1).apply { addRow(arrayOf<Any?>(status.level, status.text, status.asOfMs)) }
    }

    override fun getType(uri: Uri): String? = null

    override fun insert(
        uri: Uri,
        values: ContentValues?,
    ): Uri = readOnly()

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = readOnly()

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = readOnly()

    private fun readOnly(): Nothing = throw UnsupportedOperationException("Read-only")

    private companion object {
        val COLUMNS = arrayOf("level", "text", "as_of_ms")
    }
}
