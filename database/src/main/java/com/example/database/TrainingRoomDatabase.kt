package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.database.models.dao.MainDao
import com.example.database.converters.Converters
import com.example.database.models.dao.TrainingDAO
import com.example.database.models.dao.WaterDao
import com.example.database.models.dao.WorkoutDao
import com.example.database.models.main_modules.StepsDb
import com.example.database.models.main_modules.WorkoutHistoryDb
import com.example.database.models.main_modules.water.WaterDb
import com.example.database.models.main_modules.PlaylistDb
import com.example.database.models.training_modules.ExerciseDbo
import com.example.database.models.training_modules.FavoriteExerciseDbo
import com.example.database.models.training_modules.PrimaryMusclesDbo


@Database(
    entities = [
        ExerciseDbo::class,
        PrimaryMusclesDbo::class,
        FavoriteExerciseDbo::class,
        StepsDb::class,
        WaterDb::class,
        WorkoutHistoryDb::class,
        PlaylistDb::class
    ], version = 9,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TrainingRoomDatabase : RoomDatabase() {

    abstract fun trainingDao(): TrainingDAO

    abstract fun mainDao(): MainDao

    abstract fun waterDao(): WaterDao

    abstract fun workoutDao(): WorkoutDao


    companion object {

        private var instance: TrainingRoomDatabase? = null

        fun initializeDb(applicationContext: Context) {
            instance = Room.databaseBuilder(
                checkNotNull(applicationContext.applicationContext),
                TrainingRoomDatabase::class.java,
                "train"
            )
                .fallbackToDestructiveMigration()
                .build()
        }

        fun getInstanceDb(): TrainingRoomDatabase =
            instance ?: throw IllegalStateException("Unexpected database")
    }
}
