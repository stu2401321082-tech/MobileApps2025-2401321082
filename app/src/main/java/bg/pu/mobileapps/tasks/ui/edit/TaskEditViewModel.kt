package bg.pu.mobileapps.tasks.ui.edit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import bg.pu.mobileapps.tasks.TasksApp
import bg.pu.mobileapps.tasks.data.Priority
import bg.pu.mobileapps.tasks.data.Task
import bg.pu.mobileapps.tasks.data.TaskRepository
import kotlinx.coroutines.launch

class TaskEditViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _task = MutableLiveData<Task?>()

    val task: LiveData<Task?> = _task

    private val _titleError = MutableLiveData(false)
    val titleError: LiveData<Boolean> = _titleError

    private val _finished = MutableLiveData(false)

    val finished: LiveData<Boolean> = _finished

    var formInitialized = false

    private var loadRequested = false

    fun load(taskId: Long) {
        if (loadRequested) return
        loadRequested = true
        if (taskId <= 0) return
        viewModelScope.launch {
            _task.value = repository.getById(taskId)
        }
    }

    fun save(title: String, description: String, priority: Priority) {
        if (title.isBlank()) {
            _titleError.value = true
            return
        }
        _titleError.value = false

        viewModelScope.launch {
            val existing = _task.value
            if (existing == null) {
                repository.insert(
                    Task(title = title.trim(), description = description.trim(), priority = priority)
                )
            } else {
                repository.update(
                    existing.copy(
                        title = title.trim(),
                        description = description.trim(),
                        priority = priority
                    )
                )
            }
            _finished.value = true
        }
    }

    fun delete() {
        val existing = _task.value ?: return
        viewModelScope.launch {
            repository.delete(existing)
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