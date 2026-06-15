package com.example.restapi.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restapi.data.model.Article
import com.example.restapi.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NewsViewModel : ViewModel() {
    private val repository = NewsRepository()

    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    var selectedArticle by mutableStateOf<Article?>(null)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    init {
        loadNews()
    }

    fun loadNews(fromRefresh: Boolean = false) {
        viewModelScope.launch {
            if (fromRefresh) isRefreshing = true else _uiState.value = NewsUiState.Loading
            try {
                val response = repository.getNews()
                if (response.status != "ok") throw Exception("API Error: ${response.status}")
                _uiState.value = NewsUiState.Success(response.articles ?: emptyList())
            } catch (e: Exception) {
                _uiState.value = NewsUiState.Error(e.message ?: "Unknown Error")
            } finally {
                isRefreshing = false
            }
        }
    }

    fun selectArticle(article: Article) {
        selectedArticle = article
    }
}
