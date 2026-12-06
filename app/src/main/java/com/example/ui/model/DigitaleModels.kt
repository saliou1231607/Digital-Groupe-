package com.example.ui.model

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ProjectCategory(@StringRes val labelRes: Int) {
    ETUDES_CANADA(R.string.contact_cat_canada),
    ETUDES_FRANCE(R.string.contact_cat_france),
    WEB_MOBILE(R.string.contact_cat_web_mobile),
    LOGICIELS(R.string.contact_cat_software),
    CREATION_CV(R.string.contact_cat_cv)
}

enum class StudyDestination {
    CANADA,
    FRANCE
}

data class ContactUiState(
    val selectedCategory: ProjectCategory = ProjectCategory.ETUDES_CANADA,
    val fullName: String = "",
    val projectDetails: String = "",
    val selectedDestination: StudyDestination = StudyDestination.CANADA
) {
    fun buildFormattedMessage(categoryLabel: String): String {
        val builder = StringBuilder()
        builder.append("Bonjour Digitale Groupe,\n\n")
        if (fullName.isNotBlank()) {
            builder.append("Nom : ").append(fullName.trim()).append("\n")
        }
        builder.append("Projet : ").append(categoryLabel).append("\n")
        if (projectDetails.isNotBlank()) {
            builder.append("\nDétails de mon besoin :\n").append(projectDetails.trim())
        } else {
            builder.append("\nJe souhaite échanger avec vous concernant mon projet et connaître les prochaines étapes.")
        }
        return builder.toString()
    }
}

class MainViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    fun selectCategory(category: ProjectCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectDestination(destination: StudyDestination) {
        _uiState.update { it.copy(selectedDestination = destination) }
    }

    fun updateFullName(name: String) {
        _uiState.update { it.copy(fullName = name) }
    }

    fun updateProjectDetails(details: String) {
        _uiState.update { it.copy(projectDetails = details) }
    }

    fun prepareProjectInquiry(category: ProjectCategory, suggestedNote: String = "") {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                projectDetails = if (current.projectDetails.isBlank() && suggestedNote.isNotBlank()) {
                    suggestedNote
                } else {
                    current.projectDetails
                }
            )
        }
    }
}
