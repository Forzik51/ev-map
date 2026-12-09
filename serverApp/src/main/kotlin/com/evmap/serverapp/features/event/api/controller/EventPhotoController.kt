package com.evmap.serverapp.features.event.api.controller

import com.evmap.serverapp.features.event.api.dto.ViewEventPhoto
import com.evmap.serverapp.features.event.application.EventPhotoNotFoundException
import com.evmap.serverapp.features.event.application.command.EventPhotoService
import com.evmap.serverapp.features.event.infra.write.EventPhotoRepository
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

/** Udostępnia operacje wydarzeń, ocen, komentarzy i zdjęć przez API HTTP. */
@RestController
@RequestMapping("/api/events/{eventId}/photos")
class EventPhotoController(
    private val eventPhotoRepository: EventPhotoRepository,
    private val eventPhotos: EventPhotoService,
) {
    /**
     * Zapisuje kolejność elementów w galerii wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    @PutMapping("/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun order(@PathVariable eventId: Long, @RequestBody ids: List<Long>) = eventPhotos.order(eventId,ids)

    /**
     * Tworzy nowy zapis wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     * @param uploadId identyfikator przesłania przydatny do rozpoznania ponowienia.
     */
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @PathVariable eventId: Long,
        @RequestPart("file") file: MultipartFile,
        @RequestParam(required = false) uploadId: UUID?,
    ): ViewEventPhoto = eventPhotos.create(eventId, file, uploadId)

    /**
     * Pobiera zestawienie wydarzeń i ich danych powiązanych dostępne w tym punkcie odczytu.
     *
     * @param eventId identyfikator wydarzenia.
     */
    @GetMapping
    fun getAll(@PathVariable eventId: Long): List<ViewEventPhoto> =
        eventPhotoRepository.findAllByEventId(eventId)

    /**
     * Odczytuje dane wskazanego zasobu wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    @GetMapping("/{photoId}")
    fun getById(
        @PathVariable eventId: Long,
        @PathVariable photoId: Long,
    ): ViewEventPhoto =
        eventPhotoRepository.findById(eventId, photoId)
            ?: throw EventPhotoNotFoundException(eventId, photoId)

    /**
     * Aktualizuje dane wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    @PutMapping("/{photoId}", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun update(
        @PathVariable eventId: Long,
        @PathVariable photoId: Long,
        @RequestPart("file") file: MultipartFile,
    ): ViewEventPhoto = eventPhotos.replace(eventId, photoId, file)

    /**
     * Usuwa wskazany zapis wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    @DeleteMapping("/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable eventId: Long,
        @PathVariable photoId: Long,
    ) = eventPhotos.delete(eventId, photoId)
}
