package com.example.mealo.di

import com.example.mealo.network.MenuApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://faheemkodi.github.io/mock-menu-api/"

    @Provides
    @Singleton
    fun providerRetrofit(): Retrofit = Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(
        GsonConverterFactory.create()).build()

    @Provides
    @Singleton
    fun providerNarutoApiService(retrofit: Retrofit): MenuApi = retrofit.create(
        MenuApi::class.java)
}

