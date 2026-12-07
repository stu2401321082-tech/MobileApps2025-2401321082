package bg.pu.mobileapps.tasks.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import bg.pu.mobileapps.tasks.TasksApp
import bg.pu.mobileapps.tasks.data.Task
import bg.pu.mobileapps.tasks.data.TaskRepository
import bg.pu.mobileapps.tasks.util.ShareTextBuilder
import kotlinx.coroutines.launch

class TaskListViewModel(private val repository: TaskRepository) : ViewModel() {


    val tasks: LiveData<List<Task>> = repository.observeAll().asLiveData()

    fun toggleDone(task: Task) {
        viewModelScope.launch {
            repository.update(task.copy(isDone = !task.isDone))
        }
    }


    fun shareAllText(): String? {
        val current = tasks.value.orEmpty()
        return if (current.isEmpty()) null else ShareTextBuilder.buildList(current)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TasksApp
                TaskListViewModel(app.container.taskRepository)
            }
        }
    }
}