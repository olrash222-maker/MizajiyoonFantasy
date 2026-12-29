package com.mizajiyoon.fantasy.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface FplApiService {

    @GET("leagues-classic/{leagueId}/standings/")
    suspend fun getLeagueStandings(
        @Path("leagueId") leagueId: Int,
        @Query("page_standings") page: Int = 1
    ): LeagueStandingsResponse

    @GET("bootstrap-static/")
    suspend fun getBootstrapStatic(): BootstrapStaticResponse

    @GET("entry/{entryId}/history/")
    suspend fun getEntryHistory(
        @Path("entryId") entryId: Int
    ): EntryHistoryResponse

    @GET("entry/{entryId}/event/{eventId}/picks/")
    suspend fun getEntryPicks(
        @Path("entryId") entryId: Int,
        @Path("eventId") eventId: Int
    ): EntryPicksResponse

    @GET("entry/{entryId}/transfers/")
    suspend fun getEntryTransfers(
        @Path("entryId") entryId: Int
    ): List<EntryTransfer>

    @GET("event/{eventId}/live/")
    suspend fun getEventLive(
        @Path("eventId") eventId: Int
    ): EventLiveResponse

    @GET("fixtures/")
    suspend fun getFixtures(): List<FplFixture>

    companion object {
        private const val BASE_URL = "https://fantasy.premierleague.com/api/"

        fun create(): FplApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "MizajiyoonFantasy-Android/1.0")
                        .build()
                    chain.proceed(request)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(FplApiService::class.java)
        }
    }
}
