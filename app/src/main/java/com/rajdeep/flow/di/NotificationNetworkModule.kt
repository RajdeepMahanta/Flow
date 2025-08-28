package com.rajdeep.flow.di

import com.rajdeep.flow.data.remote.api.NotificationApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationNetworkModule {

    @Provides
    @Named("notification_base_url")
    fun provideNotificationBaseUrl(): String {
        // For local development
        // Use 10.0.2.2 for Android emulator, or your computer's IP for physical device
        return "http://10.0.2.2:3000/"

        // For production, replace with your deployed backend URL:
        // return "https://your-backend-domain.com/"
    }

    @Provides
    @Singleton
    @Named("notification_okhttp")
    fun provideNotificationOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("notification_retrofit")
    fun provideNotificationRetrofit(
        @Named("notification_base_url") baseUrl: String,
        @Named("notification_okhttp") okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideNotificationApiService(
        @Named("notification_retrofit") retrofit: Retrofit
    ): NotificationApiService {
        return retrofit.create(NotificationApiService::class.java)
    }
}
