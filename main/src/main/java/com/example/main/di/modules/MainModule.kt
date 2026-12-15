package com.example.main.di.modules



import com.example.database.TrainingRoomDatabase
import com.example.main.data.repository.MainRepositoryImpl
import com.example.main.data.repository.StepsRepositoryImpl
import com.example.main.data.repository.WaterRepositoryImpl
import com.example.main.data.repository.WorkoutRepositoryImpl
import com.example.main.domain.repository.MainRepository
import com.example.main.domain.repository.StepsRepository
import com.example.main.domain.repository.WaterRepository
import com.example.main.domain.repository.WorkoutRepository
import com.example.main.ui.activity.MainPresenter
import com.example.main.ui.steps_fragment.StepsFragmentPresenter
import com.example.main.ui.water_fragment.WaterFragmentPresenter
import com.example.main.ui.workout_history_fragment.WorkoutHistoryFragmentPresenter
import com.example.main.ui.settings.SettingsPresenter
import com.example.main.ui.workout_running.WorkoutRunningPresenter
import com.example.core.providers.ExercisesProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Module
class MainModule(private val exercisesProvider: ExercisesProvider) {

    @Provides
    @Singleton
    fun provideMainRepository(impl: MainRepositoryImpl): MainRepository = impl

    @Provides
    @Singleton
    fun provideStepsRepository(impl: StepsRepositoryImpl): StepsRepository = impl

    @Provides
    @Singleton
    fun provideWaterRepository(impl: WaterRepositoryImpl): WaterRepository = impl

    @Provides
    @Singleton
    fun provideWorkoutRepository(impl: WorkoutRepositoryImpl): WorkoutRepository = impl

    @Provides
    @Singleton
    fun providePlaylistRepository(impl: com.example.database.repository.PlaylistRepositoryImpl): com.example.core.repository.PlaylistRepository = impl

    @Provides
    @Singleton
    fun provideTrainingRoomDatabase(): TrainingRoomDatabase {
        return TrainingRoomDatabase.getInstanceDb()
    }

    @Provides
    fun provideTrainingsRepository(): com.example.core.repository.TrainingsRepository {
        return exercisesProvider.getRepository()
    }

    @Provides
    fun provideExercisesProvider(): ExercisesProvider = exercisesProvider
}

@Singleton
class WaterFragmentFactory @Inject constructor(
    private val presenter: Provider<WaterFragmentPresenter>
) {
    fun createWaterFragmentPresenter(): WaterFragmentPresenter {
        return presenter.get()
    }
}


@Singleton
class StepsFragmentFactory @Inject constructor(
    private val presenter: Provider<StepsFragmentPresenter>
) {
    fun createPresenter(): StepsFragmentPresenter {
        return presenter.get()
    }
}

@Singleton
class WorkoutFragmentFactory @Inject constructor (
    private val presenter: Provider<WorkoutHistoryFragmentPresenter>
) {
    fun createPresenter(): WorkoutHistoryFragmentPresenter {
        return presenter.get()
    }
}

@Singleton
class MainPresenterFactory @Inject constructor(
    private val presenter: Provider<MainPresenter>
) {
    fun createMainPresenter(): MainPresenter {
        return presenter.get()
    }
}

@Singleton
class SettingsPresenterFactory @Inject constructor(
    private val presenter: Provider<SettingsPresenter>
) {
    fun createPresenter(): SettingsPresenter {
        return presenter.get()
    }
}

@Singleton
class WorkoutRunningPresenterFactory @Inject constructor(
    private val presenter: Provider<WorkoutRunningPresenter>
) {
    fun createPresenter(): WorkoutRunningPresenter {
        return presenter.get()
    }
}
