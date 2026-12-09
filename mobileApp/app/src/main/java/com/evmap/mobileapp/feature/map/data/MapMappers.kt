package com.evmap.mobileapp.feature.map.data

import com.evmap.mobileapp.core.data.dto.MapEventDetailsDto
import com.evmap.mobileapp.core.data.dto.MapEventItemDto
import com.evmap.mobileapp.feature.feed.data.toAbsoluteMediaUrl
import core.ui.model.EventUi
import core.ui.model.MapPinUi

/** Przekształca pozycję mapy z API w znacznik prezentacji. */
fun MapEventItemDto.toMapPinUi(): MapPinUi =
    MapPinUi(
        id = eventId.toString(),
        lat = point.lat,
        lng = point.lng,
        eventTitle = eventName,
        geometry = regionGeoJson,
    )

/** Przygotowuje dane wydarzenia zwrócone przez API do prezentacji na ekranie. */
fun MapEventDetailsDto.toEventUi(): EventUi =
    EventUi(
        id = eventId.toString(),
        title = eventName,
        location = locationName.orEmpty(),
        startsAt = com.evmap.mobileapp.core.ui.formatEventSchedule(startsAt,dateMode,startsOn,endsOn,timeZone),
        imageUrl = imagePath.toAbsoluteMediaUrl(),
        rating = ratingAvg.takeIf { ratingsCount > 0 },
        reviewCount = null,
        ratingCount = ratingsCount,
        description = description,
    )
