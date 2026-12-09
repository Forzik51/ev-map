package com.evmap.mobileapp.feature.saved.data

import com.evmap.mobileapp.core.data.dto.CreateListRequest
import com.evmap.mobileapp.core.data.remote.ListsApi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

/** Łączy klienta z API w zakresie prywatnych list zapisanych wydarzeń. */
@Singleton
class ListsRepository @Inject constructor(private val api: ListsApi) {
    /** Pobiera prywatne listy aktualnie zalogowanego użytkownika. */
    suspend fun mine() = call { api.mine() }
    /** Odczytuje dane wskazanego zasobu listy. */
    suspend fun details(id: Long) = call { api.details(id) }
    /** Tworzy nowy zapis listy. */
    suspend fun create(name: String) = call { api.create(CreateListRequest(name)) }
    /** Zmienia nazwę wskazanego zasobu listy. */
    suspend fun rename(id: Long, name: String) = call { api.rename(id, name).requireSuccess() }
    /** Usuwa wskazany zapis listy. */
    suspend fun delete(id: Long) = call { api.delete(id).requireSuccess() }
    /**
     * Dodaje wydarzenie do zapisanej listy.
     *
     * @param eventId identyfikator wydarzenia.
     */
    suspend fun addEvent(id: Long, eventId: Long) = call { api.addEvent(id, eventId).requireSuccess() }
    /**
     * Usuwa powiązanie wydarzenia z prywatną listą.
     *
     * @param eventId identyfikator wydarzenia.
     */
    suspend fun removeEvent(id: Long, eventId: Long) = call { api.removeEvent(id, eventId).requireSuccess() }

    /** Kończy nieudaną odpowiedź HTTP wyjątkiem, aby obsłużyła ją warstwa repozytorium. */
    private fun Response<Unit>.requireSuccess() {
        if (!isSuccessful) throw HttpException(this)
    }

    /** Wykonuje żądanie listy i zwraca wynik operacji do warstwy wywołującej. */
    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }
}
