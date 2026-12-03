package com.example.util

import com.example.model.DailyQuizStat
import com.example.model.PomodoroSessionLog
import com.example.model.QuizResultRecord
import com.example.model.RecentQuizTrendPoint
import com.example.model.StatsTimeFilter
import com.example.model.StudentMotivationalSummary
import java.util.Calendar
import kotlin.math.roundToInt

object StudentProgressChartAggregator {

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun filterQuizzesByTime(
        results: List<QuizResultRecord>,
        filter: StatsTimeFilter,
        nowMillis: Long = System.currentTimeMillis()
    ): List<QuizResultRecord> {
        if (filter == StatsTimeFilter.ALL) return results
        val startOfToday = startOfDayMillis(nowMillis)
        val cutoff = when (filter) {
            StatsTimeFilter.TODAY -> startOfToday
            StatsTimeFilter.LAST_7_DAYS -> startOfToday - (6L * DAY_MS)
            StatsTimeFilter.ALL -> 0L
        }
        return results.filter { it.completedAt >= cutoff }
    }

    fun aggregateDailyQuizProgress(
        results: List<QuizResultRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DailyQuizStat> {
        val output = mutableListOf<DailyQuizStat>()
        val cal = Calendar.getInstance()

        for (daysAgo in 6 downTo 0) {
            cal.timeInMillis = nowMillis
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val dayStart = cal.timeInMillis
            val dayEnd = dayStart + DAY_MS

            val dayResults = results.filter { it.completedAt in dayStart until dayEnd }
            val solved = dayResults.sumOf { it.solvedCount }
            val totalQ = dayResults.sumOf { it.totalQuestions }
            val avgMastery = if (dayResults.isEmpty()) {
                0
            } else {
                ProgressAssessmentEngine.assessOverallMastery(dayResults)
            }

            output.add(
                DailyQuizStat(
                    dayLabel = arabicShortDayName(cal.get(Calendar.DAY_OF_WEEK)),
                    questionsSolved = solved,
                    totalQuestions = totalQ,
                    averageMasteryPercent = avgMastery
                )
            )
        }
        return output
    }

    fun aggregateRecentQuizTrend(
        results: List<QuizResultRecord>,
        maxPoints: Int = 8
    ): List<RecentQuizTrendPoint> {
        if (results.isEmpty()) return emptyList()
        val recentChronological = results
            .sortedBy { it.completedAt }
            .takeLast(maxPoints.coerceAtLeast(1))

        return recentChronological.mapIndexed { index, record ->
            val shortSub = StudyStatsAggregator.shortSubjectLabel(record.subjectTitle)
            RecentQuizTrendPoint(
                label = "#${index + 1} $shortSub",
                subjectShort = shortSub,
                masteryPercent = record.masteryPercent,
                solvedCount = record.solvedCount,
                totalCount = record.totalQuestions
            )
        }
    }

    fun calculateConsecutiveStreakDays(
        sessions: List<PomodoroSessionLog>,
        results: List<QuizResultRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        val activeDayStarts = buildSet {
            sessions.forEach { add(startOfDayMillis(it.completedAt)) }
            results.forEach { add(startOfDayMillis(it.completedAt)) }
        }
        if (activeDayStarts.isEmpty()) return 0

        val todayStart = startOfDayMillis(nowMillis)
        val yesterdayStart = todayStart - DAY_MS
        var cursor = when {
            activeDayStarts.contains(todayStart) -> todayStart
            activeDayStarts.contains(yesterdayStart) -> yesterdayStart
            else -> return 0
        }

        var streak = 0
        while (activeDayStarts.contains(cursor)) {
            streak++
            cursor -= DAY_MS
        }
        return streak
    }

    fun buildMotivationalSummary(
        allSessions: List<PomodoroSessionLog>,
        filteredSessions: List<PomodoroSessionLog>,
        allQuizResults: List<QuizResultRecord>,
        filteredQuizResults: List<QuizResultRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): StudentMotivationalSummary {
        val totalMinutes = filteredSessions.sumOf { it.durationMinutes }
        val totalSolved = filteredQuizResults.sumOf { it.solvedCount }
        val totalQuestions = filteredQuizResults.sumOf { it.totalQuestions }
        val mastery = ProgressAssessmentEngine.assessOverallMastery(filteredQuizResults)
        val streak = calculateConsecutiveStreakDays(allSessions, allQuizResults, nowMillis)

        val (badge, headline, encouragement) = when {
            totalMinutes == 0 && totalQuestions == 0 -> Triple(
                "جاهز للانطلاق",
                "ابدأ أول خطوة نحو التفوق في الشهادة السودانية",
                "أكمل جلسة مذاكرة أو أجب عن اختبار قصير لتبدأ رسومك البيانية بالتحرك نحو القمة!"
            )
            streak >= 5 && mastery >= 80 -> Triple(
                "نجم المثابرة",
                "انضباط استثنائي وإتقان متميز!",
                "سلسلة نشاطك وصلت إلى $streak أيام بنسبة إتقان $mastery% — أنت على مسار الأوائل."
            )
            mastery >= 80 && totalSolved >= 10 -> Triple(
                "أداء متفوق",
                "مستوى إتقانك رائع في حل الأسئلة ($mastery%)",
                "استمر في التحديات والمراجعة المتباعدة للحفاظ على جاهزيتك الكاملة للامتحان."
            )
            totalMinutes >= 90 || totalSolved >= 10 -> Triple(
                "تقدم متصاعد",
                "مجهود مميز في المذاكرة والتطبيق",
                "أنجزت ${StudyStatsAggregator.formatDurationAr(totalMinutes)} وحللت $totalSolved سؤالاً بنجاح. خطوة إضافية يومياً تصنع الفارق!"
            )
            else -> Triple(
                "بداية موفقة",
                "كل دقيقة مذاكرة وسؤال محلول يقرّبك من هدفك",
                "واصل بناء عادتك اليومية؛ جلسة تركيز واحدة و5 أسئلة يومياً ترفع ثقتك بسرعة."
            )
        }

        return StudentMotivationalSummary(
            badgeLabel = badge,
            headline = headline,
            encouragementMessage = encouragement,
            activeStreakDays = streak,
            totalStudyMinutes = totalMinutes,
            totalSolvedQuestions = totalSolved,
            totalAttemptedQuestions = totalQuestions,
            overallMasteryPercent = mastery
        )
    }

    fun calculateSolveAccuracyPercent(solved: Int, total: Int): Int {
        if (total <= 0) return 0
        return ((solved.toDouble() / total.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
    }

    private fun startOfDayMillis(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun arabicShortDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            Calendar.SATURDAY -> "السبت"
            Calendar.SUNDAY -> "الأحد"
            Calendar.MONDAY -> "الاثنين"
            Calendar.TUESDAY -> "الثلاثاء"
            Calendar.WEDNESDAY -> "الأربعاء"
            Calendar.THURSDAY -> "الخميس"
            Calendar.FRIDAY -> "الجمعة"
            else -> ""
        }
    }
}
