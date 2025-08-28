package com.rajdeep.flow.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing Firebase service instances.
 *
 * This module provides singleton instances of the core Firebase services. This ensures
 * that the same instance of FirebaseAuth, FirebaseFirestore, etc., is used throughout
 * the entire application, which is the recommended practice.
 *
 * @Module annotation tells Hilt that this is a module.
 * @InstallIn(SingletonComponent::class) specifies that these dependencies will live
 * as long as the application is alive.
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    /**
     * Provides a singleton instance of FirebaseAuth.
     * @return An instance of FirebaseAuth.
     */
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    /**
     * Provides a singleton instance of FirebaseFirestore.
     * @return An instance of FirebaseFirestore.
     */
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    /**
     * Provides a singleton instance of FirebaseStorage.
     * @return An instance of FirebaseStorage.
     */
    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }

    /**
     * Provides a singleton instance of FirebaseMessaging.
     * @return An instance of FirebaseMessaging.
     */
    @Provides
    @Singleton
    fun provideFirebaseMessaging(): FirebaseMessaging {
        return FirebaseMessaging.getInstance()
    }
}
