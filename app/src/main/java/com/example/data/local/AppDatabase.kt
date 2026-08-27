package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.data.model.DeploymentTarget
import com.example.data.model.DiffStatus
import com.example.data.model.ProjectStatus
import com.example.data.model.StepPhase
import com.example.data.model.StepStatus
import com.example.data.model.TechFramework

class AppTypeConverters {
    @TypeConverter
    fun fromTechFramework(value: TechFramework?): String? = value?.name

    @TypeConverter
    fun toTechFramework(value: String?): TechFramework? = value?.let { TechFramework.valueOf(it) }

    @TypeConverter
    fun fromProjectStatus(value: ProjectStatus?): String? = value?.name

    @TypeConverter
    fun toProjectStatus(value: String?): ProjectStatus? = value?.let { ProjectStatus.valueOf(it) }

    @TypeConverter
    fun fromStepPhase(value: StepPhase?): String? = value?.name

    @TypeConverter
    fun toStepPhase(value: String?): StepPhase? = value?.let { StepPhase.valueOf(it) }

    @TypeConverter
    fun fromStepStatus(value: StepStatus?): String? = value?.name

    @TypeConverter
    fun toStepStatus(value: String?): StepStatus? = value?.let { StepStatus.valueOf(it) }

    @TypeConverter
    fun fromDiffStatus(value: DiffStatus?): String? = value?.name

    @TypeConverter
    fun toDiffStatus(value: String?): DiffStatus? = value?.let { DiffStatus.valueOf(it) }

    @TypeConverter
    fun fromDeploymentTarget(value: DeploymentTarget?): String? = value?.name

    @TypeConverter
    fun toDeploymentTarget(value: String?): DeploymentTarget? = value?.let { DeploymentTarget.valueOf(it) }
}

@Database(
    entities = [
        ProjectEntity::class,
        ProjectFileEntity::class,
        PlanStepEntity::class,
        ChatMessageEntity::class,
        DeploymentEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun projectFileDao(): ProjectFileDao
    abstract fun planStepDao(): PlanStepDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun deploymentDao(): DeploymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autobuilder_db"
                ).fallbackToDestructiveMigration(true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
