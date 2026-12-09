package com.evmap.mobileapp.core.data.media

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import javax.inject.Inject

/** Przygotowuje zweryfikowany plik obrazu do wysłania w żądaniu wieloczęściowym. */
class ImageMultipart @Inject constructor(@ApplicationContext context: Context) {
    private val resolver = context.contentResolver
    private val mediaRoot = java.io.File(context.filesDir,"event-draft-media")
    /** Tworzy styl typografii aplikacji dla podanego rozmiaru i kroju. */
    private fun type(uri: Uri) = resolver.getType(uri)?.lowercase() ?: when(uri.lastPathSegment?.substringAfterLast('.')) { "jpg","jpeg"->"image/jpeg";"png"->"image/png";"webp"->"image/webp";else->"" }

    /** Kopiuje wybrane zdjęcie do katalogu roboczego właściciela i sprawdza rozmiar oraz format pliku. */
    suspend fun prepare(uri: Uri,owner: Long,id: String): Uri = withContext(Dispatchers.IO) {
        val mime=type(uri)
        val extension=when(mime) { "image/jpeg"->"jpg";"image/png"->"png";"image/webp"->"webp";else->throw IllegalArgumentException("Choose a JPEG, PNG or WebP image") }
        val bytes=resolver.openInputStream(uri)?.use { it.readBytesLimited() } ?: throw IllegalArgumentException("Photo is unavailable")
        val options=android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds=true }
        android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.size,options)
        require(options.outWidth>0 && options.outHeight>0) { "The file is not a valid image" }
        val target=java.io.File(mediaRoot,"$owner/$id.$extension");target.parentFile!!.mkdirs();target.writeBytes(bytes)
        Uri.fromFile(target)
    }
    /** Odczytuje strumień do tablicy bajtów zgodnie z ograniczeniem rozmiaru. */
    private fun java.io.InputStream.readBytesLimited(): ByteArray {
        val output=ByteArrayOutputStream();val buffer=ByteArray(8192)
        while(true) { val count=read(buffer);if(count<0) break;require(output.size()+count<=MAX_PHOTO_BYTES) { "Photos must be up to 5 MB" };output.write(buffer,0,count) }
        return output.toByteArray().also { require(it.isNotEmpty()) { "The file is empty" } }
    }
    /** Usuwa lokalną kopię zdjęcia przygotowaną dla danego szkicu. */
    fun removePrepared(uri: Uri,owner: Long) {
        if(uri.scheme!="file") return
        val target=java.io.File(uri.path.orEmpty()).canonicalFile
        val parent=java.io.File(mediaRoot,owner.toString()).canonicalFile
        if(target.parentFile==parent) target.delete()
    }

    /** Przygotowuje obraz z URI jako część żądania wieloczęściowego. */
    suspend fun filePart(uri: Uri): MultipartBody.Part = withContext(Dispatchers.IO) {
        val contentType = type(uri)
        val extension = when (contentType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> throw IllegalArgumentException("Choose a JPEG, PNG or WebP photo.")
        }
        val bytes = resolver.openInputStream(uri)?.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                require(output.size() + count <= MAX_PHOTO_BYTES) { "Choose a photo up to 5 MB." }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        } ?: throw IllegalArgumentException("This photo is unavailable. Select it again.")
        require(bytes.isNotEmpty()) { "This photo is empty." }
        MultipartBody.Part.createFormData("file", "photo.$extension", bytes.toRequestBody(contentType.toMediaType()))
    }

    /** Przechowuje deklaracje powiązane z typem [ImageMultipart]. */
    private companion object {
        const val MAX_PHOTO_BYTES = 5 * 1024 * 1024
    }
}
