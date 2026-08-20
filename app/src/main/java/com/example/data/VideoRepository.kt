package com.example.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class VideoRepository(private val context: Context) {

    suspend fun getRecordedVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        val videoList = mutableListOf<VideoItem>()

        // 1. Scan app internal/external video files
        val videosDir = File(context.getExternalFilesDir(null), "Videos")
        if (videosDir.exists()) {
            videosDir.listFiles { file -> file.extension.lowercase() in listOf("mp4", "mkv", "webm") }
                ?.sortedByDescending { it.lastModified() }
                ?.forEach { file ->
                    videoList.add(
                        VideoItem(
                            uri = Uri.fromFile(file),
                            name = file.name,
                            durationMs = getMediaDuration(file),
                            sizeBytes = file.length(),
                            dateAddedMs = file.lastModified(),
                            filePath = file.absolutePath
                        )
                    )
                }
        }

        // 2. Scan MediaStore if available
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED
        )
        val selection = "${MediaStore.Video.Media.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("REC_%")
        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

        try {
            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn)
                    val duration = cursor.getLong(durationColumn)
                    val size = cursor.getLong(sizeColumn)
                    val dateAdded = cursor.getLong(dateColumn) * 1000

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        id
                    )

                    // Avoid duplicate if file already added
                    if (videoList.none { it.name == name }) {
                        videoList.add(
                            VideoItem(
                                uri = contentUri,
                                name = name,
                                durationMs = duration,
                                sizeBytes = size,
                                dateAddedMs = dateAdded
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        videoList.sortedByDescending { it.dateAddedMs }
    }

    private fun getMediaDuration(file: File): Long {
        return try {
            val retriever = android.media.MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)
            val time = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()
            time?.toLongOrNull() ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    suspend fun deleteVideo(video: VideoItem): Boolean = withContext(Dispatchers.IO) {
        try {
            if (video.filePath != null) {
                val file = File(video.filePath)
                if (file.exists()) {
                    return@withContext file.delete()
                }
            }
            val rows = context.contentResolver.delete(video.uri, null, null)
            rows > 0
        } catch (e: Exception) {
            false
        }
    }
}
