package com.example.lumora.di

import com.example.lumora.data.repository.BorderRepository
import com.example.lumora.data.repository.BorderRepositoryImpl
import com.example.lumora.data.repository.CustomPresetRepository
import com.example.lumora.data.repository.CustomPresetRepositoryImpl
import com.example.lumora.data.repository.EditProjectRepository
import com.example.lumora.data.repository.EditProjectRepositoryImpl
import com.example.lumora.data.repository.FilterRepository
import com.example.lumora.data.repository.FilterRepositoryImpl
import com.example.lumora.data.repository.UserPreferencesRepository
import com.example.lumora.data.repository.UserPreferencesRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFilterRepository(
        impl: FilterRepositoryImpl
    ): FilterRepository

    @Binds
    @Singleton
    abstract fun bindBorderRepository(
        impl: BorderRepositoryImpl
    ): BorderRepository

    @Binds
    @Singleton
    abstract fun bindEditProjectRepository(
        impl: EditProjectRepositoryImpl
    ): EditProjectRepository

    @Binds
    @Singleton
    abstract fun bindCustomPresetRepository(
        impl: CustomPresetRepositoryImpl
    ): CustomPresetRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
