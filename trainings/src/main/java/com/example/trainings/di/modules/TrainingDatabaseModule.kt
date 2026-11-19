package com.example.trainings.di.modules

import com.example.core.repository.PlaylistRepository
import com.example.database.TrainingRoomDatabase
import com.example.database.repository.PlaylistRepositoryImpl
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class TrainingDatabaseModule {

    @Provides
    @Singleton
    fun provideTrainingRoomDatabase(): TrainingRoomDatabase {
        return TrainingRoomDatabase.getInstanceDb()
    }

    @Provides
    @Singleton
    fun providePlaylistRepository(impl: PlaylistRepositoryImpl): PlaylistRepository {
        return impl
    }
}
