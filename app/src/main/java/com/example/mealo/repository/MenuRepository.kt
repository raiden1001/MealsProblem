package com.example.mealo.repository

import com.example.mealo.network.MenuApi
import com.example.mealo.network.model.Category
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenuRepository @Inject constructor(
    private val menuApi: MenuApi
) {
    suspend fun getMenu(): Result<List<Category>> {
        return try {
            val response = menuApi.getMenu()
            Result.success(response.categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

