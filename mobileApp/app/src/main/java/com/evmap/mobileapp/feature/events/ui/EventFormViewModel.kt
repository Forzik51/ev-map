package com.evmap.mobileapp.feature.events.ui

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evmap.mobileapp.core.data.dto.*
import com.evmap.mobileapp.core.data.media.ImageMultipart
import com.evmap.mobileapp.feature.events.data.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONObject
import retrofit2.HttpException
import java.time.*
import java.util.UUID
import javax.inject.Inject

/**
 * Lokalne zdjęcie oczekujące na wysłanie z identyfikatorem ponowienia i ewentualnym błędem.
 *
 * @property uploadId identyfikator przesłania przydatny do rozpoznania ponowienia.
 */
data class PendingEventPhoto(val uri: Uri,val uploadId: String=UUID.randomUUID().toString(),val error: String?=null)
/**
 * Stan edycji wydarzenia z harmonogramem, lokalizacją, szkicem, kategoriami i kolejką zdjęć.
 *
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 * @property locationId identyfikator miejsca, jeśli podano.
 * @property categoryIds identyfikatory kategorii używane do filtrowania.
 * @property clientRequestId identyfikator żądania umożliwiający rozpoznanie ponowienia.
 */
data class EventFormState(
    val editing: Boolean,val loading: Boolean=true,val ready: Boolean=false,val saving: Boolean=false,
    val title: String="",val description: String="",val startsAt: Instant?=null,val endsAt: Instant?=null,
    val dateEnabled: Boolean=false,val timeEnabled: Boolean=false,val timeZone: String=ZoneId.systemDefault().id,
    val locationId: Long?=null,val locationName: String="",val categories: List<EventCategoryDto> = emptyList(),val categoryIds: Set<Long> = emptySet(),
    val tagsText: String="",val tagSuggestions: List<String> = emptyList(),val existingPhotos: List<EventPhotoDto> = emptyList(),val pendingPhotos: List<PendingEventPhoto> = emptyList(),val photosToDelete: Set<Long> = emptySet(),val photoOrder: List<String> = emptyList(),
    val locationQuery: String="",val locationResults: List<LocationDto> = emptyList(),val locationSearching: Boolean=false,val locationError: String?=null,
    val error: String?=null,val notice: String?=null,val fieldErrors: Map<String,String> = emptyMap(),val savedEventId: Long?=null,val finishedEventId: Long?=null,
    val creationUnconfirmed: Boolean=false,val clientRequestId: String=UUID.randomUUID().toString(),val submission: CreateEventRequest?=null,val draftRestored: Boolean=false,val preparingPhotos: Boolean=false,val discardedUploadIds: Set<String> = emptySet(),
)

/** Obsługuje walidację, lokalne szkice oraz zapis wydarzenia i jego zdjęć. */
@HiltViewModel
class EventFormViewModel @Inject constructor(savedStateHandle: SavedStateHandle,private val events: EventsRepository,private val locations: LocationRepository,private val photoUploader: ImageMultipart,private val drafts: EventDraftStore): ViewModel() {
    private val editingId=savedStateHandle.get<Long>("eventId")
    private val owner=drafts.owner()
    private val _state=MutableStateFlow(EventFormState(editing=editingId!=null))
    val state=_state.asStateFlow()
    private var loadJob: Job?=null
    private var tagsJob: Job?=null
    /** Obserwuje stan formularza i utrwala jego kolejne wersje w lokalnym szkicu. */
    @OptIn(FlowPreview::class)
    private fun observeDraft()=viewModelScope.launch {
        state.debounce(400).collect { snapshot ->
            if(snapshot.ready && snapshot.finishedEventId==null) runCatching { withContext(Dispatchers.IO) { drafts.write(owner,editingId,snapshot) } }.onFailure { _state.update { it.copy(error="Could not save the draft on this device") } }
        }
    }
    private var draftJob=observeDraft()
    init { load() }
    /** Pobiera dane potrzebne do edycji albo utworzenia wydarzenia i odtwarza dostępny szkic. */
    fun load() {
        if(loadJob?.isActive==true) return
        loadJob=viewModelScope.launch {
            _state.update { it.copy(loading=true,error=null) }
            try {
                val event=editingId?.let { events.getEvent(it).getOrThrow() }
                val categories=events.getCategories().getOrThrow()
                val photos=editingId?.let { events.getPhotos(it).getOrThrow() }.orEmpty()
                val zone=event?.timeZone ?: ZoneId.systemDefault().id
                val base=EventFormState(editing=editingId!=null,loading=false,ready=true,title=event?.name.orEmpty(),description=event?.description.orEmpty(),
                    startsAt=event?.startsOn?.let { LocalDate.parse(it).atStartOfDay(ZoneId.of(zone)).toInstant() } ?: event?.startsAt?.let(Instant::parse),
                    endsAt=if(event?.dateMode=="DATE") event.endsOn?.let { LocalDate.parse(it).atStartOfDay(ZoneId.of(zone)).toInstant() } else event?.endsAt?.let(Instant::parse),
                    dateEnabled=event!=null && event.dateMode!="UNSPECIFIED",timeEnabled=event?.dateMode=="DATETIME",timeZone=zone,
                    locationId=event?.locationId,locationName=event?.locationName.orEmpty(),categories=(categories+event?.categories.orEmpty()).distinctBy { it.id },categoryIds=event?.categories.orEmpty().map { it.id }.toSet(),existingPhotos=photos,photoOrder=photos.map { "s:${it.id}" },tagsText=event?.tags.orEmpty().joinToString(", "))
                _state.value=withContext(Dispatchers.IO) { runCatching { drafts.restore(owner,editingId,base) }.getOrDefault(base) }
            } catch(ex: CancellationException) { throw ex } catch(ex: Exception) { _state.update { it.copy(loading=false,error=ex.eventError()) } }
        }
    }
    /** Stosuje przekazaną zmianę roboczego stanu formularza, jeśli formularz nie jest zapisywany. */
    private fun edit(block: (EventFormState)->EventFormState) { _state.update { if(it.saving || it.savedEventId!=null || it.submission!=null) it else block(it).copy(error=null,fieldErrors=emptyMap()) } }
    /** Aktualizuje roboczy tytuł wydarzenia. */
    fun updateTitle(value: String)=edit { it.copy(title=value) }
    /** Aktualizuje opis przypisany do obsługiwanego formularza lub zasobu. */
    fun updateDescription(value: String)=edit { it.copy(description=value) }
    /** Aktualizuje wpisane tagi i związane z nimi podpowiedzi. */
    fun updateTags(value: String) {
        edit {it.copy(tagsText=value)}
        tagsJob?.cancel()
        tagsJob=viewModelScope.launch {
            delay(250)
            try { val selected=value.split(',').map {it.trim().lowercase()};val suggestions=locations.api.tags(value.substringAfterLast(',').trim()).map {it.name}.filterNot {it.lowercase() in selected};_state.update {it.copy(tagSuggestions=suggestions)} }
            catch(ex: CancellationException) {throw ex} catch(_: Exception) {_state.update {it.copy(tagSuggestions=emptyList())}}
        }
    }
    /** Dodaje wybrany tag do roboczej klasyfikacji wydarzenia. */
    fun chooseTag(name: String) { val parts=state.value.tagsText.split(',').dropLast(1).map(String::trim).filter(String::isNotEmpty);updateTags((parts+name).distinctBy {it.lowercase()}.joinToString(", ")+", ") }

    /** Przełącza obecność harmonogramu w formularzu wydarzenia. */
    fun setDateEnabled(value: Boolean)=edit { it.copy(dateEnabled=value) }
    /** Przełącza między terminem dziennym a terminem z godziną. */
    fun setTimeEnabled(value: Boolean)=edit { it.copy(timeEnabled=value) }
    /** Aktualizuje strefę czasową harmonogramu wydarzenia. */
    fun updateTimeZone(value: String)=edit { s->
        val previous=ZoneId.of(s.timeZone);val next=ZoneId.of(value)
        s.copy(timeZone=value,startsAt=s.startsAt?.atZone(previous)?.toLocalDateTime()?.atZone(next)?.toInstant(),endsAt=s.endsAt?.atZone(previous)?.toLocalDateTime()?.atZone(next)?.toInstant())
    }
    /** Zmienia datę rozpoczęcia w roboczym harmonogramie. */
    fun updateStartDate(value: LocalDate)=edit { it.copy(startsAt=onDate(it.startsAt,value,it.timeZone)) }
    /** Zmienia roboczą końcową datę harmonogramu wydarzenia. */
    fun updateEndDate(value: LocalDate)=edit { it.copy(endsAt=onDate(it.endsAt ?: it.startsAt,value,it.timeZone)) }
    /** Aktualizuje roboczą wartość formularza: godzinę. */
    fun updateTime(end: Boolean,hour: Int,minute: Int)=edit { s ->
        val current=if(end) s.endsAt ?: s.startsAt else s.startsAt
        val updated=(current ?: LocalDate.now().atStartOfDay(ZoneId.of(s.timeZone)).toInstant()).atZone(ZoneId.of(s.timeZone)).withHour(hour).withMinute(minute).withSecond(0).withNano(0).toInstant()
        if(end) s.copy(endsAt=updated) else s.copy(startsAt=updated)
    }
    /** Usuwa opcjonalny koniec harmonogramu z formularza. */
    fun clearEndDate()=edit { it.copy(endsAt=null) }
    /** Dodaje lub usuwa wskazaną kategorię w formularzu. */
    fun toggleCategory(id: Long)=edit { it.copy(categoryIds=if(id in it.categoryIds) it.categoryIds-id else it.categoryIds+id) }
    /** Aktualizuje tekst zapytania o miejsce w formularzu wydarzenia. */
    fun updateLocationQuery(value: String) { _state.update { it.copy(locationQuery=value) } }
    /**
     * Wysyła zapytanie o miejsca i aktualizuje wyniki w formularzu wydarzenia.
     *
     * @param query tekst wyszukiwania.
     */
    fun searchLocation(query: String=state.value.locationQuery) {
        if(state.value.locationSearching) return
        _state.update { it.copy(locationSearching=true,locationError=null) }
        viewModelScope.launch { try { val items=locations.api.search(query.trim());_state.update { it.copy(locationResults=items,locationSearching=false) } } catch(ex: CancellationException) { throw ex } catch(ex: Exception) { _state.update { it.copy(locationSearching=false,locationError=ex.eventError()) } } }
    }
    /** Potwierdza miejsce i zapisuje wybór w formularzu. */
    fun selectLocation(item: LocationDto,onSelected: ()->Unit = {}) {
        viewModelScope.launch { try { val selected=locations.select(item);edit { it.copy(locationId=selected.id,locationName=selected.name) };onSelected() } catch(ex: CancellationException) { throw ex } catch(ex: Exception) { _state.update { it.copy(error=ex.eventError()) } } }
    }
    /** Zapisuje nowe miejsce opisane geometrią i kategorią. */
    suspend fun createLocation(request: CreateLocationRequest): LocationDto = locations.api.create(request)
    /** Wysyła propozycję nowej kategorii do rozpatrzenia przez administratora. */
    fun proposeCategory(name: String) { viewModelScope.launch { try { locations.api.propose(mapOf("name" to name.trim()));_state.update { it.copy(error=null,notice="Suggestion sent to the administrator. For now, select Other and add a tag.") } } catch(ex: CancellationException) { throw ex } catch(ex: Exception) { _state.update { it.copy(error=ex.eventError()) } } } }
    /** Przygotowuje zaznaczone zdjęcia lokalnie i dołącza je do kolejki formularza. */
    fun addPhotos(uris: List<Uri>) {
        if(state.value.preparingPhotos || state.value.saving) return
        val count=state.value.existingPhotos.count { it.id !in state.value.photosToDelete }+state.value.pendingPhotos.size
        if(count+uris.size>10) { _state.update { it.copy(error="You can add up to 10 photos") };return }
        _state.update { it.copy(preparingPhotos=true) }
        viewModelScope.launch {
            try { for(uri in uris.distinct()) { val id=UUID.randomUUID().toString();val prepared=photoUploader.prepare(uri,owner,id);_state.update { it.copy(pendingPhotos=it.pendingPhotos+PendingEventPhoto(prepared,id),photoOrder=it.photoOrder+"p:$id") } } }
            catch(ex: CancellationException) { throw ex } catch(ex: Exception) { _state.update { it.copy(error=ex.eventError()) } }
            finally { _state.update { it.copy(preparingPhotos=false) } }
        }
    }
    /** Usuwa zdjęcie oczekujące z formularza i zwalnia przygotowany plik. */
    fun removePendingPhoto(id: String) { val photo=state.value.pendingPhotos.find { it.uploadId==id };_state.update { it.copy(pendingPhotos=it.pendingPhotos.filterNot { it.uploadId==id },photoOrder=it.photoOrder-"p:$id",discardedUploadIds=it.discardedUploadIds+id) };photo?.let { photoUploader.removePrepared(it.uri,owner) } }
    /** Oznacza zapisane zdjęcie do usunięcia przy zatwierdzeniu formularza. */
    fun removeExistingPhoto(id: Long) { _state.update { it.copy(photosToDelete=it.photosToDelete+id,photoOrder=it.photoOrder-"s:$id") } }
    /** Cofa oznaczenie istniejących zdjęć przeznaczonych do usunięcia. */
    fun undoPhotoRemovals() { _state.update { s->s.copy(photosToDelete=emptySet(),photoOrder=s.photoOrder+s.existingPhotos.filter { "s:${it.id}" !in s.photoOrder }.map { "s:${it.id}" }) } }
    /** Zmienia kolejność zdjęcia w roboczej galerii formularza. */
    fun movePhoto(key: String,first: Boolean=false,delta: Int=0) { _state.update { s ->if(s.saving) s else { val order=s.photoOrder.toMutableList();val from=order.indexOf(key);if(from<0) s else { order.removeAt(from);order.add(if(first) 0 else (from+delta).coerceIn(0,order.size),key);s.copy(photoOrder=order) } } } }
    /** Rozwiązuje wybraną lokalizację i zapisuje ją w roboczym formularzu. */
    suspend fun confirmLocation(item: LocationDto) { val selected=locations.select(item);edit {it.copy(locationId=selected.id,locationName=selected.name)} }
    /** Obsługuje opuszczenie formularza i zachowanie roboczego szkicu, jeżeli zapis jest potrzebny. */
    fun leave(onDone: ()->Unit) {
        if(state.value.saving || state.value.preparingPhotos) return
        viewModelScope.launch {
            try { if(state.value.ready) withContext(Dispatchers.IO) {drafts.write(owner,editingId,state.value)};onDone() }
            catch(ex: CancellationException) {throw ex} catch(ex: Exception) {_state.update {it.copy(error="Could not save the draft")}}
        }
    }
    /** Usuwa lokalny szkic formularza wydarzenia. */
    fun deleteDraft() { viewModelScope.launch { draftJob.cancelAndJoin();withContext(Dispatchers.IO) { drafts.clear(owner,editingId) };state.value.pendingPhotos.forEach { photoUploader.removePrepared(it.uri,owner) };_state.value=EventFormState(editing=editingId!=null);draftJob=observeDraft();load() } }
    /** Sprawdza kompletność formularza i zapisuje wydarzenie, po czym synchronizuje zdjęcia i ich kolejność. */
    fun save() {
        val snapshot=state.value
        if(!snapshot.ready || snapshot.saving || snapshot.preparingPhotos) return
        val errors=if(snapshot.savedEventId==null && snapshot.submission==null) validateEventForm(snapshot) else emptyMap()
        if(errors.isNotEmpty()) { _state.update { it.copy(fieldErrors=errors,error="Check the highlighted fields") };return }
        val request=snapshot.submission ?: if(snapshot.savedEventId==null) snapshot.toRequest() else null
        _state.update { it.copy(saving=true,error=null,submission=request) }
        viewModelScope.launch {
            try {
                // Persist the immutable request and key before the first network attempt.
                withContext(Dispatchers.IO) { drafts.write(owner,editingId,state.value) }
                val eventId=snapshot.savedEventId ?: if(editingId!=null) { events.updateEvent(editingId,request!!).getOrThrow();editingId } else events.createEvent(request!!).getOrThrow()
                _state.update { it.copy(savedEventId=eventId) }
                withContext(Dispatchers.IO) { drafts.write(owner,editingId,state.value) }
                val remote=events.getPhotos(eventId).getOrThrow()
                val uploaded=state.value.pendingPhotos.mapNotNull { pending -> remote.find { it.imagePath.contains("/${pending.uploadId}-") }?.let {pending to it} }
                _state.update { current ->
                    val replacements=uploaded.associate { "p:${it.first.uploadId}" to "s:${it.second.id}" }
                    val discarded=remote.filter { photo -> current.discardedUploadIds.any {photo.imagePath.contains("/$it-")} }.map {it.id}.toSet()
                    val retained=current.photoOrder.map {replacements[it] ?: it}.filter { key -> key.startsWith("p:") || remote.any {"s:${it.id}"==key} }
                    val extras=remote.filter {"s:${it.id}" !in retained && it.id !in current.photosToDelete && it.id !in discarded}.map {"s:${it.id}"}
                    current.copy(existingPhotos=remote,pendingPhotos=current.pendingPhotos.filterNot { pending->uploaded.any {it.first.uploadId==pending.uploadId} },photoOrder=retained+extras,photosToDelete=current.photosToDelete+discarded)
                }
                uploaded.forEach {photoUploader.removePrepared(it.first.uri,owner)}
                for(id in state.value.photosToDelete) { events.deletePhoto(eventId,id).getOrThrow();_state.update { it.copy(existingPhotos=it.existingPhotos.filterNot { it.id==id },photosToDelete=it.photosToDelete-id) } }
                for(photo in state.value.pendingPhotos) {
                    val uploaded=events.uploadPhoto(eventId,photo.uploadId,photoUploader.filePart(photo.uri)).getOrThrow()
                    _state.update { it.copy(existingPhotos=(it.existingPhotos+uploaded).distinctBy { it.id },pendingPhotos=it.pendingPhotos.filterNot { it.uploadId==photo.uploadId },photoOrder=it.photoOrder.map { key->if(key=="p:${photo.uploadId}") "s:${uploaded.id}" else key }) }
                    withContext(Dispatchers.IO) { drafts.write(owner,editingId,state.value) }
                    photoUploader.removePrepared(photo.uri,owner)
                }
                val ids=state.value.photoOrder.mapNotNull { it.removePrefix("s:").toLongOrNull() }
                events.orderPhotos(eventId,ids).getOrThrow()
                draftJob.cancelAndJoin();withContext(Dispatchers.IO) { drafts.clear(owner,editingId) }
                _state.update { it.copy(saving=false,finishedEventId=eventId) }
            } catch(ex: CancellationException) { throw ex } catch(ex: Exception) {
                val http=ex as? HttpException
                val fields=runCatching { JSONObject(http?.response()?.errorBody()?.string().orEmpty()).optJSONObject("fieldErrors") }.getOrNull()
                val errors=fields?.keys()?.asSequence()?.associateWith { fields.optString(it) }.orEmpty()
                _state.update { it.copy(saving=false,error=ex.eventError(),fieldErrors=errors,submission=if(http?.code()==400 && it.savedEventId==null) null else it.submission) }
            } finally { _state.update { it.copy(saving=false) } }
        }
    }
    /** Kończy zapis formularza po przetworzeniu zmian w zdjęciach. */
    fun finishWithSavedPhotos() { state.value.savedEventId?.let { id->_state.update { it.copy(finishedEventId=id) } } }
}

/** Zbiera błędy wymaganych pól i harmonogramu przed wysłaniem formularza. */
internal fun validateEventForm(s: EventFormState): Map<String,String> = buildMap {
    if(s.title.trim().length !in 1..100) put("name","Enter a title of up to 100 characters")
    if(s.description.trim().length !in 1..2000) put("description","Enter a description of up to 2,000 characters")
    if(s.locationId==null) put("locationId","Choose an event location")
    if(s.categoryIds.size !in 1..3) put("categoryIds","Select 1 to 3 categories")
    val zone=runCatching { ZoneId.of(s.timeZone) }.getOrNull()
    if(zone==null) put("timeZone","Choose a valid time zone")
    if(s.dateEnabled && s.startsAt==null) put("startsAt","Choose a start date")
    if(s.dateEnabled && s.startsAt!=null && s.endsAt!=null && (if(s.timeEnabled || zone==null) s.endsAt.isBefore(s.startsAt) else s.endsAt.atZone(zone).toLocalDate().isBefore(s.startsAt.atZone(zone).toLocalDate()))) put("endsAt","The end cannot be before the start")
    val tags=s.tagsText.split(',').map(String::trim).filter(String::isNotEmpty)
    if(tags.size>5 || tags.any { it.length>30 }) put("tags","Up to 5 tags, up to 30 characters each")
}
/** Buduje żądanie zapisu z aktualnych danych formularza wydarzenia. */
internal fun EventFormState.toRequest(): CreateEventRequest {
    val errors=validateEventForm(this);require(errors.isEmpty()) { errors.values.first() }
    val zone=ZoneId.of(timeZone)
    return CreateEventRequest(title.trim(),description.trim(),startsAt.takeIf { dateEnabled && timeEnabled }?.toString(),endsAt.takeIf { dateEnabled && timeEnabled }?.toString(),requireNotNull(locationId),categoryIds.toList().sorted(),
        dateMode=if(!dateEnabled) "UNSPECIFIED" else if(timeEnabled) "DATETIME" else "DATE",startsOn=startsAt.takeIf { dateEnabled && !timeEnabled }?.atZone(zone)?.toLocalDate()?.toString(),endsOn=endsAt.takeIf { dateEnabled && !timeEnabled }?.atZone(zone)?.toLocalDate()?.toString(),timeZone=timeZone,tags=tagsText.split(',').map(String::trim).filter(String::isNotEmpty).distinctBy { it.lowercase() },clientRequestId=clientRequestId)
}
/** Łączy datę kalendarzową z godziną w harmonogramie wydarzenia. */
private fun onDate(previous: Instant?,date: LocalDate,zoneName: String): Instant {
    val zone=runCatching { ZoneId.of(zoneName) }.getOrDefault(ZoneId.systemDefault())
    return previous?.atZone(zone)?.with(date)?.toInstant() ?: date.atStartOfDay(zone).toInstant()
}
