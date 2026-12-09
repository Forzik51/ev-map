package com.evmap.mobileapp.feature.profile.data

import com.evmap.mobileapp.core.data.dto.UserDto
import com.evmap.mobileapp.core.data.dto.PublicUserDto
import com.evmap.mobileapp.core.data.dto.UserShortDto
import com.evmap.mobileapp.feature.feed.data.toAbsoluteMediaUrl
import core.ui.model.ProfileUserUi
import core.ui.model.UserFollowUi

/** Mapuje profil z API na model prezentacji użytkownika. */
fun UserDto.toProfileUserUi(): ProfileUserUi =
    PublicUserDto(id, name, surname, username, pageDescription, path, followersCount, followingCount).toProfileUserUi()

/** Mapuje profil z API na model prezentacji użytkownika. */
fun PublicUserDto.toProfileUserUi(): ProfileUserUi =
    ProfileUserUi(
        id = id.toString(),
        username = username,
        avatarUrl = path.toAbsoluteMediaUrl(),
        title = listOfNotNull(name, surname).joinToString(" ").ifBlank { username },
        bio = pageDescription,
        followers = followersCount,
        following = followingCount,
    )

/** Przygotowuje wiersz relacji obserwowania z danych konta. */
fun UserShortDto.toUserFollowUi(isFollowing: Boolean): UserFollowUi =
    UserFollowUi(
        user = ProfileUserUi(
            id = id.toString(),
            username = username,
            avatarUrl = path.toAbsoluteMediaUrl(),
            bio = pageDescription,
        ),
        isFollowing = isFollowing,
    )
