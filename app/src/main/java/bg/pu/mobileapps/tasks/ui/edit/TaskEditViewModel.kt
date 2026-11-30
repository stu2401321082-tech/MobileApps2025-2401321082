package bg.pu.mobileapps.tasks.ui.edit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import bg.pu.mobileapps.tasks.TasksApp
import bg.pu.mobileapps.tasks.data.Task
import bg.pu.mobileapps.tasks.data.TaskRepository
import kotlinx.coroutines.launch

class TaskEditViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _titleError = MutableLiveData(false)
    val titleError: LiveData<Boolean> = _titleError

    private val _finished = MutableLiveData(false)


    val finished: LiveData<Boolean> = _finished

    fun save(title: String, description: String) {
        if (title.isBlank()) {
            _titleError.value = true
            return
        }
        _titleError.value = false

        viewModelScope.launch {
            repository.insert(Task(title = title.trim(), description = description.trim()))
            _finished.value = true
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TasksApp
                TaskEditViewModel(app.container.taskRepository)
            }
        }
    }
}