package com.evmap.mobileapp.feature.feed.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.evmap.mobileapp.feature.events.data.EventsRepository
import com.evmap.mobileapp.feature.feed.data.toFeedItemUi
import core.ui.model.FeedItemUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.evmap.mobileapp.core.data.dto.EventCategoryDto
import javax.inject.Inject

/** Udostępnia stronicowane dane strumienia wydarzeń dla ekranu głównego. */
@HiltViewModel
class FeedViewModel @Inject constructor(
    private val repo: EventsRepository,
) : ViewModel() {
    val feed: Flow<PagingData<FeedItemUi>> =
        repo.feed().map { paging -> paging.map { it.toFeedItemUi() } }.cachedIn(viewModelScope)
    private val _categories = MutableStateFlow<List<EventCategoryDto>>(emptyList())
    val categories = _categories.asStateFlow()

    init {
        viewModelScope.launch { repo.getCategories().onSuccess { _categories.value = it } }
    }

}
