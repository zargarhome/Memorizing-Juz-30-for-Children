package com.example.data.model

import androidx.compose.ui.graphics.Color

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val persianName: String,
    val meaningFa: String,
    val ayahCount: Int,
    val isMeccan: Boolean,
    val difficulty: Int, // 1 = آسان (short), 2 = متوسط, 3 = قهرمان
    val accentHex: Long,
    val hasOfflineSeed: Boolean = false
)

data class AyahItem(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val persianText: String
)

data class ReciterInfo(
    val id: String,
    val nameFa: String,
    val subtitleFa: String,
    val everyAyahFolder: String,
    val isTeacherStyle: Boolean = false
)

enum class QuizMode(val titleFa: String, val subtitleFa: String) {
    VISUAL_WORDS("مسابقه تصویری کلمات", "با تصویرهای شاد، کلمه درست آیه را پیدا کن"),
    COMPLETE_AYAH("کامل کردن آیه", "کلمه‌ی جاافتاده را پیدا کن"),
    GUESS_SURAH("حدس نام سوره", "این آیه مال کدام سوره است؟"),
    MEANING_MATCH("معنی ساده آیه", "معنی قشنگ این آیه چیست؟"),
    ORDER_AYAHS("مرتب کردن آیات", "آیات را به ترتیب درست بچین"),
    AUDIO_QUIZ("آزمون شنیداری", "بشنو و حدس بزن کدام سوره است")
}

enum class VisualWordIcon {
    PEOPLE,
    DAWN,
    FOUNTAIN,
    ELEPHANT,
    FIRE,
    HOURGLASS,
    HEART,
    SUN,
    MOON,
    NIGHT,
    BIRD,
    SKY,
    STONE,
    MOUNTAIN,
    FIG,
    KAABA
}

data class VisualWordOption(
    val wordArabic: String,
    val meaningFa: String,
    val icon: VisualWordIcon,
    val accentHex: Long
)

data class QuizQuestion(
    val id: Int,
    val mode: QuizMode,
    val surahNumber: Int,
    val surahNameFa: String,
    val promptArabic: String,
    val promptFa: String,
    val options: List<String>,
    val correctIndex: Int,
    val encouragementFa: String,
    val orderedAyahsCorrect: List<String> = emptyList(),
    val visualOptions: List<VisualWordOption> = emptyList(),
    val audioUrl: String? = null,
    val audioAyahNumber: Int = 1
)

data class SurahDownloadState(
    val isDownloading: Boolean = false,
    val downloadedCount: Int = 0,
    val totalCount: Int = 0,
    val isFullyDownloaded: Boolean = false,
    val errorMessage: String? = null
)

data class BadgeInfo(
    val id: String,
    val titleFa: String,
    val descFa: String,
    val iconKey: String,
    val isUnlocked: Boolean,
    val progressText: String
)

data class KidLevel(
    val levelNumber: Int,
    val titleFa: String,
    val minStars: Int,
    val nextLevelStars: Int
)

data class SurahWithProgress(
    val meta: SurahMeta,
    val isMemorized: Boolean,
    val practicedCount: Int,
    val starsEarned: Int,
    val listenCount: Int,
    val lastPracticedAt: Long
) {
    val progressFraction: Float
        get() = if (meta.ayahCount <= 0) 0f else (practicedCount.toFloat() / meta.ayahCount).coerceIn(0f, 1f)
}

object NumberUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun Int.toPersianDigits(): String = toString().toPersianDigits()

    fun String.toPersianDigits(): String {
        val sb = StringBuilder(length)
        for (ch in this) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun Int.toArabicDigits(): String {
        val s = toString()
        val sb = StringBuilder(s.length)
        for (ch in s) {
            if (ch in '0'..'9') sb.append(arabicDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun formatDurationMs(ms: Long): String {
        val totalSeconds = (ms / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%d:%02d".format(minutes, seconds).toPersianDigits()
    }

    fun buildEveryAyahUrl(folder: String, surahNumber: Int, ayahNumber: Int): String {
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/$folder/$s$a.mp3"
    }

    fun kidLevelForStars(stars: Int): KidLevel {
        return when {
            stars < 10 -> KidLevel(1, "نوآموز نور", 0, 10)
            stars < 25 -> KidLevel(2, "دوست‌دار قرآن", 10, 25)
            stars < 50 -> KidLevel(3, "ستاره قرآن", 25, 50)
            stars < 85 -> KidLevel(4, "حافظ کوچولو", 50, 85)
            else -> KidLevel(5, "قهرمان جزء ۳۰", 85, 111)
        }
    }
}

fun SurahMeta.accentColor(): Color = Color(accentHex)
