package com.example.model

enum class ProgressChartSection(val titleAr: String) {
    OVERVIEW("الكل"),
    STUDY("المذاكرة"),
    QUIZZES("حل الأسئلة")
}

data class DailyQuizStat(
    val dayLabel: String,
    val questionsSolved: Int,
    val totalQuestions: Int,
    val averageMasteryPercent: Int
)

data class RecentQuizTrendPoint(
    val label: String,
    val subjectShort: String,
    val masteryPercent: Int,
    val solvedCount: Int,
    val totalCount: Int
)

data class StudentMotivationalSummary(
    val badgeLabel: String,
    val headline: String,
    val encouragementMessage: String,
    val activeStreakDays: Int,
    val totalStudyMinutes: Int,
    val totalSolvedQuestions: Int,
    val totalAttemptedQuestions: Int,
    val overallMasteryPercent: Int
)
