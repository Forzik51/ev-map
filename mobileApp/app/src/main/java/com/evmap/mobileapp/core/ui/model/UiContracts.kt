package core.ui.model

/** Sposób prezentacji kolekcji jako listy lub siatki. */
enum class ViewMode {
    /** Przedstawia elementy jako pionową listę. */
    LIST,
    /** Przedstawia elementy w układzie siatki. */
    GRID
}

/** Element strumienia przeznaczony do wyświetlenia karty wydarzenia. */
data class FeedItemUi(
    val id: String,
    val event: EventUi,
    val timestamp: Long? = null,
    val isPromoted: Boolean = false
)

/** Dane szczegółów wydarzenia przygotowane na potrzeby warstwy prezentacji. */
data class EventDetailsUi(
    val event: EventUi,
    val gallery: List<String> = emptyList(),
    val fullDescription: String? = null,
    val location: String? = null,
    val date: String? = null,
    val categories: List<String> = emptyList(),
    val viewCount: Int? = null,
    val likeCount: Int? = null,
    val organizerName: String? = null,
    val organizerId: String? = null
)

/** Prezentacja prywatnej listy z nazwą i liczbą zapisanych wydarzeń. */
data class SavedGroupUi(
    val id: String,
    val name: String,
    val count: Int = 0,
    val imageUrl: String? = null
)

/**
 * Stan prezentacji zawartości prywatnej listy wydarzeń i jej trybu widoku.
 *
 * @property groupId identyfikator listy.
 */
data class GroupItemsUi(
    val groupId: String,
    val title: String,
    val items: List<EventUi>,
    val viewMode: ViewMode = ViewMode.LIST
)
