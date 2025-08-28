package com.rajdeep.flow.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

/**
 * Hilt module for providing ViewModel-specific dependencies.
 *
 * Dependencies provided here will be scoped to the lifecycle of a ViewModel.
 * ViewModels annotated with @HiltViewModel are automatically available for injection
 * and usually don't need to be explicitly bound here unless you are using
 * assisted injection with a factory or binding an interface to a concrete ViewModel class.
 */
@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {

    // Add any ViewModel-specific bindings here.
    // For example, if a ViewModel needs a specific repository or use case
    // that should be scoped to the ViewModel's lifecycle, or if you are
    // binding an interface that a ViewModel depends on.

    // Example of providing a dependency specifically for ViewModels:
    // @Provides
    // @ViewModelScoped // Ensures the dependency lives as long as the ViewModel
    // fun provideExampleViewModelRepository(): ExampleViewModelRepository {
    //     return ExampleViewModelRepositoryImpl()
    // }

    // Example of binding a ViewModel interface to its implementation (less common with @HiltViewModel):
    // @Binds
    // abstract fun bindExampleViewModel(impl: ExampleViewModelImpl): ExampleViewModel
}
