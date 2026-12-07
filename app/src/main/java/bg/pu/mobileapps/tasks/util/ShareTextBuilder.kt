package bg.pu.mobileapps.tasks.util

import bg.pu.mobileapps.tasks.data.Priority
import bg.pu.mobileapps.tasks.data.Task


object ShareTextBuilder {

    fun priorityLabel(priority: Priority): String = when (priority) {
        Priority.LOW -> "нисък"
        Priority.MEDIUM -> "среден"
        Priority.HIGH -> "висок"
    }

    fun build(task: Task): String = buildString {
        append(if (task.isDone) "[x] " else "[ ] ")
        append(task.title.trim())
        append(" (приоритет: ")
        append(priorityLabel(task.priority))
        append(")")
        if (task.description.isNotBlank()) {
            append("\n")
            append(task.description.trim())
        }
    }

    fun buildList(tasks: List<Task>): String = tasks.joinToString(separator = "\n\n") { build(it) }
}