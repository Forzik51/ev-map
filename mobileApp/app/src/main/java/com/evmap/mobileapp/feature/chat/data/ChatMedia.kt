package com.evmap.mobileapp.feature.chat.data

import android.content.Context
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okio.Buffer
import okio.BufferedSink
import okio.source
import java.io.File
import java.io.InputStream
import java.util.UUID
import javax.inject.Inject

/** Rodzaje załączników obsługiwane przez rozmowę. */
enum class ChatMediaKind {
    /** Rozróżnia zdjęcie od innych rodzajów załączników. */
    IMAGE,
/** Rozróżnia zwykły plik od zdjęcia i wiadomości głosowej. */
FILE,
/** Rozróżnia nagranie głosowe do odtworzenia w rozmowie. */
VOICE }

/** Lokalny załącznik przygotowany do wysłania wraz z informacją o jego rodzaju i rozmiarze. */
data class ChatMediaDraft(
    val file: File,
    val name: String,
    val contentType: String,
    val kind: ChatMediaKind,
    val durationMs: Long? = null,
    val clientId: String = UUID.randomUUID().toString(),
)

/** Przygotowuje, buforuje i zapisuje lokalne pliki oraz uruchamia nagrywanie dla czatu. */
class ChatMedia @Inject constructor(@ApplicationContext private val context: Context) {
    private val resolver = context.contentResolver

    /** Przygotowuje lokalną kopię załącznika zgodną z wymaganiami przesyłania. */
    suspend fun prepare(uri: Uri, kind: ChatMediaKind): ChatMediaDraft = withContext(Dispatchers.IO) {
        val contentType = resolver.getType(uri) ?: "application/octet-stream"
        require(kind != ChatMediaKind.IMAGE || contentType in setOf("image/jpeg", "image/png", "image/webp")) {
            "Choose a JPEG, PNG or WebP image."
        }
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }.orEmpty().filterNot { it.isISOControl() }.take(160).ifBlank { "attachment" }
        val target = tempFile(".upload")
        try {
            val input = requireNotNull(resolver.openInputStream(uri)) { "This file is unavailable." }
            input.use { copyBounded(it, target) }
            ChatMediaDraft(target, name, contentType, kind)
        } catch (error: Exception) {
            target.delete()
            throw error
        }
    }

    /** Tworzy część żądania multipart z przygotowanego pliku. */
    fun multipart(media: ChatMediaDraft, progress: (Int) -> Unit): MultipartBody.Part {
        val size = media.file.length()
        val body = object : RequestBody() {
            /** Zwraca typ MIME przesyłanej treści. */
            override fun contentType() = media.contentType.toMediaType()
            /** Zwraca liczbę bajtów przesyłanej treści. */
            override fun contentLength() = size
            /** Zapisuje zawartość przygotowanego pliku w strumieniu żądania. */
            override fun writeTo(sink: BufferedSink) {
                var written = 0L
                var reported = -1
                val buffer = Buffer()
                media.file.source().use { source ->
                    while (true) {
                        val count = source.read(buffer, 8192)
                        if (count == -1L) break
                        sink.write(buffer, count)
                        written += count
                        val percent = (written * 100 / size).toInt()
                        if (percent != reported) {
                            progress(percent)
                            reported = percent
                        }
                    }
                }
            }
        }
        return MultipartBody.Part.createFormData("file", media.name, body)
    }

    /** Kopiuje plik do wskazanego miejsca zapisu. */
    suspend fun saveFile(body: ResponseBody, uri: Uri) = withContext(Dispatchers.IO) {
        body.use { response ->
            requireNotNull(resolver.openOutputStream(uri, "wt")) { "Could not open the destination file." }.use { output ->
                response.byteStream().copyTo(output)
            }
        }
    }

    /** Umieszcza nagranie pobrane z rozmowy w lokalnej pamięci podręcznej. */
    suspend fun cacheVoice(body: ResponseBody): File = withContext(Dispatchers.IO) {
        val target = tempFile(".m4a")
        try {
            body.use { copyBounded(it.byteStream(), target) }
            target
        } catch (error: Exception) {
            target.delete()
            throw error
        }
    }

    /** Rozpoczyna nagrywanie wiadomości głosowej do pliku tymczasowego. */
    @Suppress("DEPRECATION")
    fun startRecording(onLimit: () -> Unit): ChatRecording {
        val target = tempFile(".m4a")
        val recorder = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
        try {
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioEncodingBitRate(64_000)
            recorder.setOutputFile(target.absolutePath)
            recorder.setMaxFileSize(MAX_BYTES.toLong() - 65_536)
            recorder.setOnInfoListener { _, what, _ ->
                if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED) onLimit()
            }
            recorder.prepare()
            recorder.start()
            return ChatRecording(recorder, target, SystemClock.elapsedRealtime())
        } catch (error: Exception) {
            recorder.release()
            target.delete()
            throw error
        }
    }

    /** Tworzy tymczasową ścieżkę przechowania przetwarzanego pliku. */
    private fun tempFile(suffix: String): File = File.createTempFile("chat-", suffix, context.cacheDir)

    /** Kopiuje zawartość strumienia, przestrzegając limitu rozmiaru załącznika. */
    private suspend fun copyBounded(input: InputStream, target: File) {
        target.outputStream().use { output ->
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                currentCoroutineContext().ensureActive()
                val count = input.read(buffer)
                if (count == -1) break
                total += count
                require(total <= MAX_BYTES) { "Choose a file up to 5 MB." }
                output.write(buffer, 0, count)
            }
            require(total > 0) { "This file is empty." }
        }
    }

    /** Przechowuje deklaracje powiązane z typem [ChatMedia]. */
    private companion object {
        const val MAX_BYTES = 5 * 1024 * 1024
    }
}

/** Uchwyt rozpoczętego nagrywania głosu, które można zakończyć lub anulować. */
class ChatRecording(private val recorder: MediaRecorder, private val file: File, private val startedAt: Long) {
    val elapsedMs: Long get() = SystemClock.elapsedRealtime() - startedAt

    /** Zamyka nagrywanie i zwraca plik przygotowany jako wiadomość głosowa. */
    fun finish(): ChatMediaDraft {
        try {
            recorder.stop()
            require(file.length() > 0) { "The recording is empty." }
            return ChatMediaDraft(file, "Voice message.m4a", "audio/mp4", ChatMediaKind.VOICE, elapsedMs.coerceAtLeast(1))
        } catch (error: Exception) {
            file.delete()
            throw error
        } finally {
            recorder.release()
        }
    }

    /** Przerywa nagrywanie i usuwa jego plik roboczy. */
    fun cancel() {
        recorder.release()
        file.delete()
    }
}
