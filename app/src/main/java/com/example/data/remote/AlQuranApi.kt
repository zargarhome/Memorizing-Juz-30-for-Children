package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlQuranMultiEditionResponse(
    val code: Int,
    val status: String,
    val data: List<AlQuranSurahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahDto(
    val number: Int,
    val name: String,
    val ayahs: List<AlQuranAyahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val numberInSurah: Int,
    val text: String
)

interface AlQuranApiService {
    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,fa.makarem")
    suspend fun getSurahWithPersianTranslation(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranMultiEditionResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/"

        fun create(): AlQuranApiService {
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(AlQuranApiService::class.java)
        }
    }
}
