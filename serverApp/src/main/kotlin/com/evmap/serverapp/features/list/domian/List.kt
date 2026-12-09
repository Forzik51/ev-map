package com.evmap.serverapp.features.list.domian

/**
 * Domenowa prywatna lista grupująca wydarzenia należąca do użytkownika.
 *
 * @property userId identyfikator konta użytkownika.
 */
data class UserList(
    val id: Long? = null,
    val name: String,
    val userId: Long,
)

/** Normalizuje nazwę listy i odrzuca wartość niespełniającą reguł. */
internal fun validatedListName(name: String): String = name.trim().also {
    require(it.length in 1..20) { "Enter a list name from 1 to 20 characters" }
}
