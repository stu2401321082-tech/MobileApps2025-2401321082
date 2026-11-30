package bg.pu.mobileapps.tasks.di

import android.content.Context
import bg.pu.mobileapps.tasks.data.AppDatabase
import bg.pu.mobileapps.tasks.data.RoomTaskRepository
import bg.pu.mobileapps.tasks.data.TaskRepository


class AppContainer(context: Context) {

    private val database: AppDatabase = AppDatabase.create(context)

    val taskRepository: TaskRepository = RoomTaskRepository(database.taskDao())
}