package com.ehsaan.play.feature.setting

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.room.withTransaction
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.data.local.WatchMasterDatabase
import com.ehsaan.play.data.local.entity.CustomListEntity
import com.ehsaan.play.data.local.entity.SeasonEntity
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ExportData(
    val version: Int = 4,
    val watchlist: List<WatchlistItemEntity>? = emptyList(),
    val tvSeasons: List<SeasonEntity>? = emptyList(),
    val movieLists: List<CustomListEntity>? = emptyList()
)

@Composable
fun exportLauncher(
    context: Context,
    exportWatchlist: Boolean = false,
    exportMovieList: Boolean = false
): (Intent) -> Unit {
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        uri?.let {
            scope.launch {
                export(context, uri, exportWatchlist, exportMovieList)
            }
        }
    }

    return { intent ->
        launcher.launch(intent)
    }
}

@Composable
fun importLauncher(context: Context): (Intent) -> Unit {
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        uri?.let {
            scope.launch {
                import(context, uri)
            }
        }
    }

    return { intent ->
        launcher.launch(intent)
    }
}

private suspend fun export(
    context: Context,
    uri: Uri,
    exportWatchlist: Boolean = false,
    exportMovieList: Boolean = false
) {
    runCatching {
        withContext(Dispatchers.IO) {
            val db = WatchMasterDatabase.getInstance(context)
            val watchlistData = if (exportWatchlist) db.watchlistDao().getAll().first() else emptyList()
            val tvSeasons = if (exportWatchlist) db.seasonDao().getAllSeasons().first() else emptyList()
            val movieLists = if (exportMovieList) db.movieListsDao().getAllCustomLists().first() else emptyList()

            val json = Gson().toJson(ExportData(4, watchlistData, tvSeasons, movieLists))
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: throw IllegalStateException("Could not open output file")
        }
    }.onSuccess {
        SnackbarManager.show("Exported successfully")
    }.onFailure { err ->
        SnackbarManager.show("Export failed: ${err.message ?: "Unknown error"}")
    }
}

private suspend fun import(context: Context, uri: Uri) {
    runCatching {
        val data = withContext(Dispatchers.IO) {
            val json = context.contentResolver.openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                ?: throw IllegalStateException("Could not read selected file")

            Gson().fromJson(json, ExportData::class.java)
                ?: throw IllegalStateException("Invalid backup JSON format")
        }

        val watchlist = data.watchlist.orEmpty()
        val tvSeasons = data.tvSeasons.orEmpty()
        val movieLists = data.movieLists.orEmpty()

        if (watchlist.isEmpty() && movieLists.isEmpty()) {
            SnackbarManager.show("No data to import")
            return
        }

        val unsupportedVersions = listOf(0, 1, 2, 3)
        if (data.version in unsupportedVersions) {
            SnackbarManager.show("Unsupported backup version (${data.version})")
            return
        }

        withContext(Dispatchers.IO) {
            val db = WatchMasterDatabase.getInstance(context)
            db.withTransaction {
                if (watchlist.isNotEmpty()) {
                    db.watchlistDao().clearAll()
                    db.seasonDao().clearAll()
                    db.watchlistDao().insertAll(watchlist)
                    if (tvSeasons.isNotEmpty()) {
                        db.seasonDao().insertSeasons(tvSeasons)
                    }
                }
                if (movieLists.isNotEmpty()) {
                    db.movieListsDao().clearAll()
                    db.movieListsDao().insertAll(movieLists)
                }
            }
        }
    }.onSuccess {
        SnackbarManager.show("Imported successfully")
    }.onFailure { err ->
        SnackbarManager.show("Import failed: ${err.message ?: "Invalid file"}")
    }
}

fun createNewDocumentIntent(): Intent {
    val randomId = (100000..999999).random()
    return Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "application/json"
        putExtra(Intent.EXTRA_TITLE, "ehsaanplay-native_backup-${randomId}-v4.json")
        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }
}

fun createOpenDocumentIntent(): Intent {
    return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "*/*"
        putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/plain"))
        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }
}
