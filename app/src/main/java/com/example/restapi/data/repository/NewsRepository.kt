package com.example.restapi.data.repository

import com.example.restapi.data.api.RetrofitClient

class NewsRepository {
    suspend fun getNews() =
        RetrofitClient.apiService.getTopHeadlines(
            apiKey = "YOUR API KEY"
        )
}
