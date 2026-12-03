package com.example.model

import com.example.data.CurriculumData
import java.util.UUID

data class AskTeacherMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val subjectTitle: String? = null,
    val lessonTitle: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface AskTeacherGenerationState {
    data object Idle : AskTeacherGenerationState
    data object Loading : AskTeacherGenerationState
    data class Streaming(val partialResponse: String) : AskTeacherGenerationState
    data class Success(val message: String) : AskTeacherGenerationState
    data class Error(val errorMessage: String) : AskTeacherGenerationState
}

data class AskTeacherUiState(
    val selectedSubjectId: String? = CurriculumData.subjects.firstOrNull()?.id,
    val selectedLessonTitle: String? = CurriculumData.subjects.firstOrNull()?.units?.firstOrNull()?.title,
    val selectedUnitId: String? = CurriculumData.subjects.firstOrNull()?.units?.firstOrNull()?.id,
    val questionInput: String = "",
    val messages: List<AskTeacherMessage> = emptyList(),
    val generationState: AskTeacherGenerationState = AskTeacherGenerationState.Idle
) {
    val selectedSubject: Subject?
        get() = selectedSubjectId?.let { id -> CurriculumData.subjects.find { it.id == id } }

    val selectedUnit: CurriculumUnit?
        get() = selectedSubject?.units?.find { it.id == selectedUnitId || it.title == selectedLessonTitle }

    val availableLessons: List<Pair<String?, String>>
        get() {
            val subject = selectedSubject ?: return emptyList()
            val unitEntries = subject.units.map { it.id as String? to it.title }
            val existingTitles = unitEntries.map { it.second }.toSet()
            val chapterEntries = CurriculumData.textbooks
                .filter { it.subjectId == subject.id || it.subjectTitle == subject.title }
                .flatMap { it.chapters }
                .distinct()
                .filterNot { it in existingTitles }
                .map { null as String? to it }
            return unitEntries + chapterEntries
        }
}
