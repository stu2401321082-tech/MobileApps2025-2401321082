package bg.pu.mobileapps.tasks.data

import kotlinx.coroutines.flow.Flow


interface TaskRepository {
    fun observeAll(): Flow<List<Task>>
    suspend fun getById(id: Long): Task?
    suspend fun insert(task: Task): Long
    suspend fun update(task: Task)
    suspend fun delete(task: Task)
}

class RoomTaskRepository(private val dao: TaskDao) : TaskRepository {
    override fun observeAll(): Flow<List<Task>> = dao.observeAll()
    override suspend fun getById(id: Long): Task? = dao.getById(id)
    override suspend fun insert(task: Task): Long = dao.insert(task)
    override suspend fun update(task: Task) = dao.update(task)
    override suspend fun delete(task: Task) = dao.delete(task)
}