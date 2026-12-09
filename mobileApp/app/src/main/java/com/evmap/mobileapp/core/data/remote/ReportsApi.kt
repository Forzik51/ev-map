package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.CreateReportRequest
import com.evmap.mobileapp.core.data.dto.DecideReportRequest
import com.evmap.mobileapp.core.data.dto.ReportCategoryDto
import com.evmap.mobileapp.core.data.dto.ReportDetailsDto
import com.evmap.mobileapp.core.data.dto.ReportDto
import com.evmap.mobileapp.core.data.dto.ReportStatus
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Kontrakt Retrofit określający żądania HTTP dla aplikacji. */
interface ReportsApi {
    /** Tworzy nowy zapis zgłoszenia. */
    @POST("api/reports")
    suspend fun create(@Body request: CreateReportRequest): Long

    /** Pobiera kategorie używane przy obsłudze aplikacji. */
    @GET("api/reports/categories")
    suspend fun categories(): List<ReportCategoryDto>

    /** Pobiera zestaw wpisów przewidziany dla bieżącego widoku. */
    @GET("api/reports")
    suspend fun all(@Query("status") status: ReportStatus): List<ReportDto>

    /**
     * Odczytuje dane wskazanego zasobu zgłoszenia.
     *
     * @param reportId identyfikator zgłoszenia.
     */
    @GET("api/reports/{reportId}")
    suspend fun details(@Path("reportId") reportId: Long): ReportDetailsDto

    /**
     * Przyjmuje żądane rozstrzygnięcie i aktualizuje stan odpowiedniego zgłoszenia lub propozycji.
     *
     * @param reportId identyfikator zgłoszenia.
     */
    @POST("api/reports/{reportId}/decision")
    suspend fun decide(
        @Path("reportId") reportId: Long,
        @Body request: DecideReportRequest,
    ): ReportDetailsDto

    /**
     * Usuwa wskazany zapis zgłoszenia.
     *
     * @param reportId identyfikator zgłoszenia.
     */
    @DELETE("api/reports/{reportId}")
    suspend fun delete(@Path("reportId") reportId: Long): Response<Unit>
}
