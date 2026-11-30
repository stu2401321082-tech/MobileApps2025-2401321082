package bg.pu.mobileapps.tasks.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import bg.pu.mobileapps.tasks.TasksApp
import bg.pu.mobileapps.tasks.data.Task
import bg.pu.mobileapps.tasks.data.TaskRepository

class TaskListViewModel(repository: TaskRepository) : ViewModel() {


    val tasks: LiveData<List<Task>> = repository.observeAll().asLiveData()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TasksApp
                TaskListViewModel(app.container.taskRepository)
            }
        }
    }
}