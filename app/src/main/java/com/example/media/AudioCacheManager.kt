package com.example.media

import android.content.Context
import com.example.data.model.NumberUtils
import com.example.data.model.SurahDownloadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class AudioCacheManager(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val _downloadStates = MutableStateFlow<Map<String, SurahDownloadState>>(emptyMap())
    val downloadStates: StateFlow<Map<String, SurahDownloadState>> = _downloadStates.asStateFlow()

    private fun keyFor(reciterFolder: String, surahNumber: Int): String = "$reciterFolder:$surahNumber"

    private fun audioFile(reciterFolder: String, surahNumber: Int, ayahNumber: Int): File {
        val dir = File(context.filesDir, "audio/$reciterFolder")
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return File(dir, "$s$a.mp3")
    }

    fun getLocalFileIfExists(reciterFolder: String, surahNumber: Int, ayahNumber: Int): File? {
        val file = audioFile(reciterFolder, surahNumber, ayahNumber)
        return if (file.exists() && file.length() > 500L) file else null
    }

    fun getPlayableSource(reciterFolder: String, surahNumber: Int, ayahNumber: Int): String {
        val local = getLocalFileIfExists(reciterFolder, surahNumber, ayahNumber)
        return local?.absolutePath ?: NumberUtils.buildEveryAyahUrl(reciterFolder, surahNumber, ayahNumber)
    }

    fun getDownloadedCount(reciterFolder: String, surahNumber: Int, ayahCount: Int): Int {
        var count = 0
        for (a in 1..ayahCount) {
            if (getLocalFileIfExists(reciterFolder, surahNumber, a) != null) count++
        }
        return count
    }

    fun isSurahFullyDownloaded(reciterFolder: String, surahNumber: Int, ayahCount: Int): Boolean {
        return ayahCount > 0 && getDownloadedCount(reciterFolder, surahNumber, ayahCount) == ayahCount
    }

    fun refreshSurahStatus(reciterFolder: String, surahNumber: Int, ayahCount: Int) {
        val key = keyFor(reciterFolder, surahNumber)
        val existing = _downloadStates.value[key]
        if (existing?.isDownloading == true) return
        val downloaded = getDownloadedCount(reciterFolder, surahNumber, ayahCount)
        _downloadStates.update {
            it + (key to SurahDownloadState(
                isDownloading = false,
                downloadedCount = downloaded,
                totalCount = ayahCount,
                isFullyDownloaded = downloaded >= ayahCount && ayahCount > 0
            ))
        }
    }

    fun getOfflineSurahNumbers(reciterFolder: String, surahCounts: Map<Int, Int>): Set<Int> {
        return surahCounts.filter { (num, count) ->
            isSurahFullyDownloaded(reciterFolder, num, count)
        }.keys
    }

    suspend fun downloadSurahAudio(
        reciterFolder: String,
        surahNumber: Int,
        ayahCount: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val key = keyFor(reciterFolder, surahNumber)
        val dir = File(context.filesDir, "audio/$reciterFolder").apply { mkdirs() }
        var downloaded = 0
        _downloadStates.update {
            it + (key to SurahDownloadState(
                isDownloading = true,
                downloadedCount = 0,
                totalCount = ayahCount,
                isFullyDownloaded = false,
                errorMessage = null
            ))
        }
        try {
            for (ayah in 1..ayahCount) {
                val targetFile = audioFile(reciterFolder, surahNumber, ayah)
                if (targetFile.exists() && targetFile.length() > 500L) {
                    downloaded++
                    _downloadStates.update {
                        it + (key to SurahDownloadState(true, downloaded, ayahCount, false, null))
                    }
                    continue
                }
                val url = NumberUtils.buildEveryAyahUrl(reciterFolder, surahNumber, ayah)
                val request = Request.Builder().url(url).build()
                val tempFile = File(dir, "${targetFile.name}.tmp")
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("خطا در دریافت فایل صوتی آیه $ayah")
                    }
                    val body = response.body ?: error("پاسخ خالی از سرور صوتی")
                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                if (tempFile.length() > 500L) {
                    tempFile.renameTo(targetFile)
                    downloaded++
                } else {
                    tempFile.delete()
                    error("فایل صوتی ناقص دریافت شد")
                }
                _downloadStates.update {
                    it + (key to SurahDownloadState(true, downloaded, ayahCount, false, null))
                }
            }
            _downloadStates.update {
                it + (key to SurahDownloadState(
                    isDownloading = false,
                    downloadedCount = downloaded,
                    totalCount = ayahCount,
                    isFullyDownloaded = downloaded >= ayahCount
                ))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            _downloadStates.update {
                it + (key to SurahDownloadState(
                    isDownloading = false,
                    downloadedCount = downloaded,
                    totalCount = ayahCount,
                    isFullyDownloaded = false,
                    errorMessage = "دانلود کامل نشد. لطفاً اینترنت را بررسی کن."
                ))
            }
            Result.failure(e)
        }
    }

    suspend fun deleteSurahAudio(reciterFolder: String, surahNumber: Int, ayahCount: Int) =
        withContext(Dispatchers.IO) {
            for (ayah in 1..ayahCount) {
                runCatching { audioFile(reciterFolder, surahNumber, ayah).delete() }
            }
            val key = keyFor(reciterFolder, surahNumber)
            _downloadStates.update {
                it + (key to SurahDownloadState(
                    isDownloading = false,
                    downloadedCount = 0,
                    totalCount = ayahCount,
                    isFullyDownloaded = false
                ))
            }
        }
}
