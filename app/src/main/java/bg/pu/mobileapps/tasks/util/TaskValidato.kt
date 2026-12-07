package bg.pu.mobileapps.tasks.util

enum class ValidationResult { VALID, EMPTY_TITLE, TITLE_TOO_LONG }

object TaskValidator {
    const val MAX_TITLE_LENGTH = 100

    fun validateTitle(title: String): ValidationResult = when {
        title.isBlank() -> ValidationResult.EMPTY_TITLE
        title.trim().length > MAX_TITLE_LENGTH -> ValidationResult.TITLE_TOO_LONG
        else -> ValidationResult.VALID
    }
}