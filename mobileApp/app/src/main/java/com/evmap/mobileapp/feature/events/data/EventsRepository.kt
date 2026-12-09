package com.evmap.mobileapp.feature.events.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.evmap.mobileapp.core.data.dto.CreateEventRequest
import com.evmap.mobileapp.core.data.dto.EventDto
import com.evmap.mobileapp.core.data.dto.PageResponse
import com.evmap.mobileapp.core.data.remote.EventsApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import okhttp3.MultipartBody
import retrofit2.HttpException
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

/** Łączy klienta z API w zakresie wydarzeń, formularza i galerii. */
@Singleton
class EventsRepository @Inject constructor(private val api: EventsApi) {
    private val eventChanges = MutableStateFlow(0L)

    /** Udostępnia stronicowane dane strumienia wydarzeń. */
    fun feed() = pagedEvents(startFromFirstPage = true) { page, size -> api.getFeed(page = page, size = size) }
    /** Udostępnia dane katalogu wydarzeń z paginacją. */
    fun catalog() = pagedEvents(loadPage = api::getEvents)
    /**
     * Udostępnia stronicowane wydarzenia wskazanego autora.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun byAuthor(userId: Long) = pagedEvents { page, size -> api.getUserEvents(userId, page, size) }

    /** Tworzy przepływ stronicowanych wydarzeń dla określonego źródła pobierania. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun pagedEvents(
        startFromFirstPage: Boolean = false,
        loadPage: suspend (Int, Int) -> PageResponse<EventDto>,
    ) = eventChanges.flatMapLatest {
        Pager(PagingConfig(pageSize = PAGE_SIZE, initialLoadSize = PAGE_SIZE)) {
            EventPagingSource(startFromFirstPage, loadPage)
        }.flow
    }

    /** Pobiera szczegóły wskazanego wydarzenia z API. */
    suspend fun getEvent(id: Long) = call { api.getEvent(id) }
    /** Pobiera kategorie używane przy obsłudze wydarzeń, formularza i galerii. */
    suspend fun getCategories() = call { api.getCategories() }
    /**
     * Pobiera stronicowane komentarze wskazanego wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    suspend fun getComments(eventId: Long, page: Int) = call { api.getComments(eventId, page) }
    /**
     * Pobiera uporządkowaną galerię wskazanego wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    suspend fun getPhotos(eventId: Long) = call { api.getPhotos(eventId) }

    /** Wysyła dane formularza w celu utworzenia wydarzenia. */
    suspend fun createEvent(request: CreateEventRequest) = change { api.createEvent(request) }
    /** Przesyła zmienione dane wskazanego wydarzenia. */
    suspend fun updateEvent(id: Long, request: CreateEventRequest) = change { api.updateEvent(id, request).requireSuccess() }
    /** Usuwa wskazane wydarzenie. */
    suspend fun deleteEvent(id: Long) = change { api.deleteEvent(id).requireSuccess() }
    /** Zapisuje komentarz powiązany z wydarzeniem i jego autorem. */
    suspend fun addComment(id: Long, comment: String) = change { api.addComment(id, comment).requireSuccess() }
    /** Przekazuje indywidualną ocenę wskazanego wydarzenia. */
    suspend fun rate(id: Long, rating: Int) = change { api.addReaction(id, rating.toString()).requireSuccess() }
    /** Przekazuje akcję udostępnienia wydarzenia. */
    suspend fun share(id: Long) = change { api.shareEvent(id).requireSuccess() }
    /** Wysyła utworzenie albo cofnięcie udostępnienia zgodnie z żądanym stanem. */
    suspend fun setRepost(id: Long, shared: Boolean) = change {
        (if (shared) api.shareEvent(id) else api.unshareEvent(id)).requireSuccess()
    }
    /**
     * Wysyła zdjęcie wydarzenia lub profilu w postaci żądania wieloczęściowego.
     *
     * @param eventId identyfikator wydarzenia.
     * @param uploadId identyfikator przesłania przydatny do rozpoznania ponowienia.
     */
    suspend fun uploadPhoto(eventId: Long, uploadId: String, file: MultipartBody.Part) =
        change { api.uploadPhoto(eventId, uploadId, file) }

    /**
     * Zapisuje kolejność galerii zdjęć wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    suspend fun orderPhotos(eventId: Long, ids: List<Long>) = change { api.orderPhotos(eventId,ids).requireSuccess() }

    /**
     * Usuwa wskazane zdjęcie z zasobu.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    suspend fun deletePhoto(eventId: Long, photoId: Long) = change {
        val response = api.deletePhoto(eventId, photoId)
        // A retry after the first DELETE was committed can find the photo already gone.
        if (response.code() != 404) response.requireSuccess()
    }

    /** Wykonuje żądanie wydarzenia i zwraca wynik operacji do warstwy wywołującej. */
    private suspend fun <T> change(block: suspend () -> T): Result<T> =
        call(block).onSuccess { eventChanges.update { it + 1 } }

    /** Wykonuje żądanie wydarzenia i zwraca wynik operacji do warstwy wywołującej. */
    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Kończy nieudaną odpowiedź HTTP wyjątkiem, aby obsłużyła ją warstwa repozytorium. */
    private fun Response<Unit>.requireSuccess() {
        if (!isSuccessful) throw HttpException(this)
    }
}

private const val PAGE_SIZE = 20

/** Pobiera kolejne strony API w stałym rozmiarze i obsługuje odświeżanie listy wydarzeń. */
internal class EventPagingSource(
    private val startFromFirstPage: Boolean = false,
    private val loadPage: suspend (Int, Int) -> PageResponse<EventDto>,
) : PagingSource<Int, EventDto>() {
    private val feedEventIds = if (startFromFirstPage) mutableSetOf<Long>() else null

    /** Inicjuje pobranie danych wydarzenia i przekazuje wynik do bieżącego widoku. */
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, EventDto> = try {
        val page = params.key ?: 0
        val response = loadPage(page, PAGE_SIZE)
        // Ranked events can shift across offset pages between requests.
        val items = feedEventIds?.let { seen -> response.content.filter { seen.add(it.id) } } ?: response.content
        LoadResult.Page(
            data = items,
            prevKey = (page - 1).takeIf { page > 0 && !startFromFirstPage },
            nextKey = (page + 1).takeUnless { response.last },
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        LoadResult.Error(e)
    }

    /** Ustala klucz pierwszej strony po odświeżeniu na podstawie pozycji kotwicy lub trybu strumienia. */
    override fun getRefreshKey(state: PagingState<Int, EventDto>): Int? {
        if (startFromFirstPage) return null
        return state.anchorPosition?.let(state::closestPageToPosition)?.let { page ->
            page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
        }
    }
}
