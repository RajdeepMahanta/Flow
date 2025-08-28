package com.rajdeep.flow.di

// import com.google.firebase.storage.FirebaseStorage // Removed import
// import com.rajdeep.flow.data.repository.StorageRepositoryImpl // No longer needed here
// import com.rajdeep.flow.domain.repository.StorageRepository // No longer needed here
import com.rajdeep.flow.utils.CryptoUtils
// import dagger.Binds // No longer needed here
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideCryptoUtils(): CryptoUtils {
        return CryptoUtils()
    }

    // @Provides // Removed method
    // @Singleton // Removed method
    // fun provideFirebaseStorage(): FirebaseStorage { // Removed method
    //     return FirebaseStorage.getInstance() // Removed method
    // } // Removed method

    // Add other application-wide dependencies here
}

// The RepositoryBindingsModule class that contained the duplicate binding has been removed.
