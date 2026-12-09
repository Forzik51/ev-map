package core.ui.model

/** Model prezentacji karty wydarzenia z danymi do wyświetlenia w interfejsie. */
@kotlinx.serialization.Serializable
data class EventUi(
    val id: String,
    val title: String,
    val location: String,
    val startsAt: String,
    val imageUrl: String? = null,
    val rating: Double? = null,
    val reviewCount: Int? = null,
    val description: String,
    val categories: List<String> = emptyList(),
    val ratingCount: Int = 0,
    val organiserId: String? = null,
)
