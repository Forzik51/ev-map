package com.evmap.mobileapp.feature.profile.data

import com.evmap.mobileapp.core.data.dto.UpdateProfileRequest
import com.evmap.mobileapp.core.data.dto.UserDto
import com.evmap.mobileapp.core.data.dto.PublicUserDto
import com.evmap.mobileapp.core.data.dto.UserShortDto
import com.evmap.mobileapp.core.data.remote.UsersApi
import com.evmap.mobileapp.core.data.session.TokenStore
import kotlinx.coroutines.CancellationException
import okhttp3.MultipartBody
import retrofit2.HttpException
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

/** Łączy klienta z API w zakresie profilu i relacji obserwowania. */
@Singleton
class UsersRepository @Inject constructor(
    private val usersApi: UsersApi,
    private val tokenStore: TokenStore,
) {
    /** Zwraca identyfikator zalogowanego użytkownika z bieżącej sesji. */
    fun currentUserId(): Long? = tokenStore.session()?.userId?.takeIf { it > 0 }

    /** Pobiera pełny profil bieżącego użytkownika. */
    suspend fun getMe(): Result<UserDto> = call {
        usersApi.getMe().also { tokenStore.updateUsername(it.id, it.username) }
    }

    /**
     * Pobiera publiczne dane wskazanego profilu.
     *
     * @param userId identyfikator konta użytkownika.
     */
    suspend fun getUser(userId: Long): Result<PublicUserDto> = call {
        usersApi.getUser(userId)
    }

    /**
     * Pobiera listę użytkowników obserwujących wskazane konto.
     *
     * @param userId identyfikator konta użytkownika.
     */
    suspend fun getFollowers(userId: Long): Result<List<UserShortDto>> = call {
        usersApi.getFollowers(userId)
    }

    /**
     * Pobiera listę kont obserwowanych przez wskazanego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    suspend fun getFollowing(userId: Long): Result<List<UserShortDto>> = call {
        usersApi.getFollowing(userId)
    }

    /** Zapisuje edytowalne pola konta. */
    suspend fun updateProfile(profile: UpdateProfileRequest): Result<UserDto> = call {
        usersApi.updateMe(profile).also { tokenStore.updateUsername(it.id, it.username) }
    }

    /**
     * Zastępuje dotychczasowe zdjęcie wskazaną zawartością.
     *
     * @param userId identyfikator konta użytkownika.
     */
    suspend fun replacePhoto(userId: Long, file: MultipartBody.Part) = call { usersApi.replacePhoto(userId, file) }

    /**
     * Usuwa wskazane zdjęcie z zasobu.
     *
     * @param userId identyfikator konta użytkownika.
     */
    suspend fun deletePhoto(userId: Long) = call { usersApi.deletePhoto(userId).requireSuccess() }

    /**
     * Tworzy relację obserwowania wskazanego konta.
     *
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    suspend fun follow(targetUserId: Long): Result<Unit> = call {
        val userId = requireNotNull(currentUserId()) { "Missing current user" }
        usersApi.follow(userId, targetUserId).requireSuccess()
    }

    /**
     * Usuwa relację obserwowania wskazanego konta.
     *
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    suspend fun unfollow(targetUserId: Long): Result<Unit> = call {
        val userId = requireNotNull(currentUserId()) { "Missing current user" }
        usersApi.unfollow(userId, targetUserId).requireSuccess()
    }

    /** Kończy nieudaną odpowiedź HTTP wyjątkiem, aby obsłużyła ją warstwa repozytorium. */
    private fun Response<Unit>.requireSuccess() {
        if (!isSuccessful) throw HttpException(this)
    }

    /** Wykonuje żądanie profilu i zwraca wynik operacji do warstwy wywołującej. */
    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }
}
