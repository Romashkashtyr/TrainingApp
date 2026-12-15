package com.example.trainings.data.repository

import android.util.Log
import com.example.core.ApiSettings
import com.example.core.models.Exercise
import com.example.core.models.FullExercise
import com.example.database.TrainingRoomDatabase
import com.example.trainings.data.mappers.TrainingMapper.toExercise
import com.example.trainings.data.mappers.TrainingMapper.toExerciseDbo
import com.example.trainings.data.mappers.TrainingMapper.toExerciseDboList
import com.example.trainings.data.mappers.TrainingMapper.toExerciseList
import com.example.trainings.data.mappers.TrainingMapper.toExerciseListFromDbo
import com.example.trainings.data.mappers.TrainingMapper.toFavoriteExerciseDbo
import com.example.trainings.data.mappers.TrainingMapper.toFullExercise
import com.example.trainings.data.response.NetworkService
import com.example.core.repository.TrainingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrainingsRepositoryImpl @Inject constructor(
    private val api: NetworkService,
    private val database: TrainingRoomDatabase,
) : TrainingsRepository {

    override suspend fun loadExercises(): List<Exercise> {
        Log.d("TrainingsDebug", "=== НАЧАЛО ЗАПРОСА К API ===")
        try {
            val response = api.getAllExercises()

            if (!response.isSuccessful) {
                Log.e("TrainingsDebug", "HTTP error: ${response.code()}")
                return getCachedExercises() ?: emptyList()
            }

            val body = response.body()
            if (body.isNullOrEmpty()) {
                Log.e("TrainingsDebug", "Пустой ответ от API")
                return getCachedExercises() ?: emptyList()
            }

            Log.d("TrainingsDebug", "Получено элементов: ${body.size}")

            val dboList = body.toExerciseDboList()
            val ids = database.trainingDao().insertExerciseCacheWithId(dboList)
            Log.d("TrainingsDebug", "Сохранено в Room, ids count = ${ids.size}")

            return body.toExerciseList()

        } catch (e: Exception) {
            Log.e("TrainingsDebug", "Ошибка: ${e.message}", e)
            return getCachedExercises() ?: emptyList()
        }
    }

    override suspend fun getCachedExercises(): List<Exercise>? {
        val cache = database.trainingDao().getCache() ?: return null
        return cache.toExerciseListFromDbo()
    }

    override fun getExerciseImageUrl(id: String): String {
        return "${ApiSettings.BASE_URL}exercises/$id/image?format=png"
    }

    override suspend fun addFavorite(exercise: FullExercise) {
        database.trainingDao().addFavorite(
            exercise.toFavoriteExerciseDbo()
        )
    }

    override suspend fun removeFavorite(id: String) {
        database.trainingDao().removeFavorite(id)
    }

    override suspend fun isFavorite(id: String): Boolean {
        return database.trainingDao().isFavorite(id)
    }

    override suspend fun updateFavorite(id: String, isFavorite: Boolean) {
        database.trainingDao().updateFavorite(id, isFavorite)
    }

    override suspend fun getFavoriteIds(): List<String> {
        return withContext(Dispatchers.IO) {
            database.trainingDao().getFavoritesByIds()
        }
    }

    override suspend fun getExerciseById(id: String): FullExercise {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Пытаемся взять из кеша (БД)
                val cached = database.trainingDao().getExerciseById(id)

                if (cached != null) {
                    val isFav = database.trainingDao().isFavorite(id)
                    return@withContext cached.toFullExercise(getExerciseImageUrl(id), isFav)
                }

                // 2. Если в кеше нет — идем в API (⚠️Дорогой ресурс⚠️)
                val response = api.getExerciseById(id)
                if (!response.isSuccessful) {
                    throw Exception("Ошибка загрузки упражнения: ${response.code()}")
                }

                val body = response.body() ?: throw Exception("Пустой ответ от API")

                // 3. Сохраняем в кеш, чтобы в следующий раз не идти в API
                val dbo = body.toExerciseDbo()
                database.trainingDao().insertExerciseCache(dbo)

                val isFav = database.trainingDao().isFavorite(id)
                return@withContext body.toFullExercise(getExerciseImageUrl(id), isFav)

            } catch (e: Exception) {
                Log.e("REPOSITORY_ERROR", "getExerciseById failed for id=$id", e)
                throw e
            }
        }
    }

    override fun observeFavoriteExercises(): Flow<List<FullExercise>> {
        return database.trainingDao().observeFavoriteExercises()
            .map { list ->
                list.map { dbo ->
                    dbo.toFullExercise(
                        imageUrl = getExerciseImageUrl(dbo.id),
                        isFavorite = true
                    )
                }
            }
    }
}
