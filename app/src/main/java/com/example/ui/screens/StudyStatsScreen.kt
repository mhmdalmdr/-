package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ProgressChartSection
import com.example.model.StatsTimeFilter
import com.example.ui.components.CompletedSessionHistoryCard
import com.example.ui.components.PremiumActionButton
import com.example.ui.components.PremiumOutlinedActionButton
import com.example.ui.components.PremiumSurfaceCard
import com.example.ui.components.ProgressStatHeroPill
import com.example.ui.components.QuizMasteryTrendVicoChart
import com.example.ui.components.RecentQuizLogCard
import com.example.ui.components.SubjectQuizAccuracyRowCard
import com.example.ui.components.SubjectQuizMasteryVicoChart
import com.example.ui.components.SubjectStatBreakdownCard
import com.example.ui.components.SubjectStudyHoursVicoChart
import com.example.ui.components.SudXHeaderSurface
import com.example.ui.components.VicoChartSectionCard
import com.example.ui.components.WeeklyQuestionsSolvedVicoChart
import com.example.ui.components.WeeklyStudyMinutesVicoChart
import com.example.ui.theme.SudXChampagneGold
import com.example.ui.theme.SudXEmerald
import com.example.ui.theme.SudXGoldTint
import com.example.ui.theme.SudXMidnightNavy
import com.example.ui.theme.SudXRoyalNavy
import com.example.ui.theme.SudXSapphireSlate
import com.example.ui.theme.SudXSoftGold
import com.example.ui.theme.sudxEmeraldFg
import com.example.ui.theme.sudxGoldBorder
import com.example.ui.theme.sudxGoldFg
import com.example.ui.theme.sudxGoldTintBg
import com.example.ui.theme.sudxNavyFg
import com.example.util.ProgressAssessmentEngine
import com.example.util.StudentProgressChartAggregator
import com.example.util.StudyStatsAggregator
import com.example.viewmodel.TutorViewModel

@Composable
fun StudyStatsScreen(
    viewModel: TutorViewModel,
    onBack: () -> Unit,
    onOpenPomodoroForSubject: (String?) -> Unit,
    onOpenPractice: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val allSessions by viewModel.pomodoroSessions.collectAsStateWithLifecycle()
    val allQuizResults by viewModel.quizResults.collectAsStateWithLifecycle()
    val pomodoroState by viewModel.pomodoroState.collectAsStateWithLifecycle()

    var selectedFilter by remember { mutableStateOf(StatsTimeFilter.ALL) }
    var selectedSection by remember { mutableStateOf(ProgressChartSection.OVERVIEW) }

    val filteredSessions = remember(allSessions, selectedFilter) {
        StudyStatsAggregator.filterByTime(allSessions, selectedFilter)
    }
    val filteredQuizResults = remember(allQuizResults, selectedFilter) {
        StudentProgressChartAggregator.filterQuizzesByTime(allQuizResults, selectedFilter)
    }

    val subjectStats = remember(filteredSessions) {
        StudyStatsAggregator.aggregateBySubject(filteredSessions)
    }
    val dailyStudyStats = remember(allSessions) {
        StudyStatsAggregator.aggregateLast7Days(allSessions)
    }
    val quizSubjectSummaries = remember(filteredQuizResults) {
        ProgressAssessmentEngine.assessBySubject(filteredQuizResults)
    }
    val dailyQuizStats = remember(allQuizResults) {
        StudentProgressChartAggregator.aggregateDailyQuizProgress(allQuizResults)
    }
    val recentQuizTrend = remember(filteredQuizResults) {
        StudentProgressChartAggregator.aggregateRecentQuizTrend(filteredQuizResults)
    }
    val motivationalSummary = remember(allSessions, filteredSessions, allQuizResults, filteredQuizResults) {
        StudentProgressChartAggregator.buildMotivationalSummary(
            allSessions = allSessions,
            filteredSessions = filteredSessions,
            allQuizResults = allQuizResults,
            filteredQuizResults = filteredQuizResults
        )
    }

    val showStudySection = selectedSection == ProgressChartSection.OVERVIEW ||
        selectedSection == ProgressChartSection.STUDY
    val showQuizSection = selectedSection == ProgressChartSection.OVERVIEW ||
        selectedSection == ProgressChartSection.QUIZZES

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SudXHeaderSurface {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("stats_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "العودة",
                        tint = SudXGoldTint
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SudXChampagneGold.copy(alpha = 0.16f))
                        .border(1.dp, SudXChampagneGold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = SudXChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تقدمي في المذاكرة وحل الأسئلة",
                        style = MaterialTheme.typography.titleMedium,
                        color = SudXGoldTint,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "مخططات بيانية بسيطة ومحفزة عبر Vico",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0)
                    )
                }

                IconButton(
                    onClick = { onOpenPomodoroForSubject(null) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("stats_open_pomodoro_header_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "فتح مؤقت بومودورو",
                        tint = SudXChampagneGold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Section Switcher + Time Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgressChartSection.entries.forEach { section ->
                            val selected = selectedSection == section
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSection = section },
                                label = {
                                    Text(
                                        text = section.titleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SudXChampagneGold,
                                    selectedLabelColor = SudXMidnightNavy,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = SudXChampagneGold
                                ),
                                modifier = Modifier.testTag("stats_section_${section.name}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatsTimeFilter.entries.forEach { filter ->
                            val isSelected = selectedFilter == filter
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = filter },
                                label = {
                                    Text(
                                        text = filter.titleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SudXRoyalNavy,
                                    selectedLabelColor = SudXGoldTint,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = SudXChampagneGold
                                ),
                                modifier = Modifier.testTag("stats_filter_${filter.name}")
                            )
                        }
                    }
                }
            }

            // 2. Motivating Hero Achievement Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SudXMidnightNavy,
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                SudXChampagneGold.copy(alpha = 0.85f),
                                SudXSoftGold.copy(alpha = 0.30f),
                                SudXChampagneGold.copy(alpha = 0.65f)
                            )
                        )
                    ),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stats_hero_summary_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(SudXMidnightNavy, SudXRoyalNavy, SudXSapphireSlate)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SudXChampagneGold.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, SudXChampagneGold.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = SudXChampagneGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${motivationalSummary.badgeLabel} • ${selectedFilter.titleAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SudXChampagneGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.10f),
                                border = BorderStroke(0.8.dp, SudXEmerald.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (motivationalSummary.activeStreakDays > 0) {
                                            "سلسلة ${motivationalSummary.activeStreakDays} أيام"
                                        } else {
                                            "ابدأ سلسلتك اليوم"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SudXGoldTint,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = motivationalSummary.headline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SudXGoldTint
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = motivationalSummary.encouragementMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                            lineHeight = 19.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProgressStatHeroPill(
                                icon = Icons.Default.Timer,
                                label = "ساعات المذاكرة",
                                value = if (motivationalSummary.totalStudyMinutes > 0) {
                                    StudyStatsAggregator.formatDurationAr(motivationalSummary.totalStudyMinutes)
                                } else {
                                    "0 دقيقة"
                                },
                                tint = SudXChampagneGold,
                                modifier = Modifier.weight(1f)
                            )
                            ProgressStatHeroPill(
                                icon = Icons.Default.Quiz,
                                label = "الأسئلة المحلولة",
                                value = if (motivationalSummary.totalAttemptedQuestions > 0) {
                                    "${motivationalSummary.totalSolvedQuestions} / ${motivationalSummary.totalAttemptedQuestions}"
                                } else {
                                    "0 سؤال"
                                },
                                tint = SudXEmerald,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProgressStatHeroPill(
                                icon = Icons.Default.CheckCircle,
                                label = "جلسات التركيز",
                                value = "${filteredSessions.size} جلسة",
                                tint = SudXSoftGold,
                                modifier = Modifier.weight(1f)
                            )
                            ProgressStatHeroPill(
                                icon = Icons.Default.EmojiEvents,
                                label = "متوسط الإتقان",
                                value = if (filteredQuizResults.isNotEmpty()) {
                                    "${motivationalSummary.overallMasteryPercent}%"
                                } else {
                                    "لم يُقَس بعد"
                                },
                                tint = SudXEmerald,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Combined Empty State when BOTH study sessions and quiz results are empty
            if (filteredSessions.isEmpty() && filteredQuizResults.isEmpty()) {
                item {
                    CombinedProgressEmptyCard(
                        hasHistoricalSessions = pomodoroState.completedSessionsTotal > 0 && allSessions.isEmpty(),
                        filterTitle = selectedFilter.titleAr,
                        hasAnyDataAtAll = allSessions.isEmpty() && allQuizResults.isEmpty(),
                        onOpenPomodoro = { onOpenPomodoroForSubject(null) },
                        onOpenPractice = onOpenPractice
                    )
                }
            } else {
                // 4. Question-Solving Vico Charts Section
                if (showQuizSection) {
                    if (filteredQuizResults.isEmpty()) {
                        item {
                            CompactPromptCard(
                                icon = Icons.Default.Quiz,
                                title = "لا توجد أسئلة محلولة في «${selectedFilter.titleAr}» بعد",
                                message = "حل اختباراً قصيراً من بنوك الأسئلة أو اختبارات الدروس لتظهر رسوم إتقانك وتطوّرك تلقائياً.",
                                actionText = "ابدأ حل الأسئلة",
                                onAction = onOpenPractice,
                                modifier = Modifier.testTag("stats_quiz_empty_prompt")
                            )
                        }
                    } else {
                        item {
                            VicoChartSectionCard(
                                icon = Icons.Default.BarChart,
                                iconTint = sudxEmeraldFg(),
                                title = "إتقان حل الأسئلة حسب المادة",
                                subtitle = "نسبة الإجابات المتقنة في كل مادة (%)",
                                badgeText = "${motivationalSummary.overallMasteryPercent}% عام",
                                modifier = Modifier.testTag("stats_quiz_mastery_chart_card")
                            ) {
                                SubjectQuizMasteryVicoChart(
                                    subjectSummaries = quizSubjectSummaries,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                )
                            }
                        }

                        item {
                            VicoChartSectionCard(
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                iconTint = sudxGoldFg(),
                                title = "منحنى تطوّر مستواك في الاختبارات",
                                subtitle = "مقارنة نتائج آخر الاختبارات من الأقدم للأحدث",
                                badgeText = "${filteredQuizResults.size} اختبار",
                                modifier = Modifier.testTag("stats_quiz_trend_chart_card")
                            ) {
                                QuizMasteryTrendVicoChart(
                                    trendPoints = recentQuizTrend,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(205.dp)
                                )
                            }
                        }

                        item {
                            VicoChartSectionCard(
                                icon = Icons.Default.Quiz,
                                iconTint = sudxNavyFg(),
                                title = "الأسئلة المحلولة خلال آخر 7 أيام",
                                subtitle = "عدد الأسئلة التي أجبت عنها يومياً بنجاح",
                                modifier = Modifier.testTag("stats_weekly_questions_chart_card")
                            ) {
                                WeeklyQuestionsSolvedVicoChart(
                                    dailyQuizStats = dailyQuizStats,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(205.dp)
                                )
                            }
                        }

                        if (selectedSection == ProgressChartSection.QUIZZES) {
                            item {
                                Text(
                                    text = "تفصيل الأداء حسب المادة (${quizSubjectSummaries.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            items(quizSubjectSummaries, key = { "quiz_sub_${it.subjectTitle}" }) { summary ->
                                SubjectQuizAccuracyRowCard(
                                    summary = summary,
                                    onPracticeClick = onOpenPractice
                                )
                            }
                            item {
                                Text(
                                    text = "آخر الاختبارات المكتملة (${filteredQuizResults.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(filteredQuizResults.take(15), key = { "quiz_log_${it.id}" }) { record ->
                                RecentQuizLogCard(
                                    record = record,
                                    onDelete = { viewModel.deleteQuizResult(record.id) }
                                )
                            }
                        }
                    }
                }

                // 5. Study Hours Vico Charts Section
                if (showStudySection) {
                    if (filteredSessions.isEmpty()) {
                        item {
                            CompactPromptCard(
                                icon = Icons.Default.Timer,
                                title = "لا توجد جلسات مذاكرة في «${selectedFilter.titleAr}» بعد",
                                message = "ابدأ جلسة بومودورو واختر المادة لتتبع ساعات تركيزك بالرسوم البيانية.",
                                actionText = "ابدأ جلسة مذاكرة",
                                onAction = { onOpenPomodoroForSubject(null) },
                                modifier = Modifier.testTag("stats_study_empty_prompt")
                            )
                        }
                    } else {
                        item {
                            VicoChartSectionCard(
                                icon = Icons.Default.BarChart,
                                iconTint = sudxGoldFg(),
                                title = "ساعات المذاكرة لكل مادة",
                                subtitle = "مقارنة إجمالي الساعات المنجزة حسب المادة (بالساعات)",
                                badgeText = "${StudyStatsAggregator.formatHoursDecimal(motivationalSummary.totalStudyMinutes)} س",
                                modifier = Modifier.testTag("stats_subject_bar_chart_card")
                            ) {
                                SubjectStudyHoursVicoChart(
                                    subjectStats = subjectStats,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(225.dp)
                                )
                            }
                        }

                        item {
                            VicoChartSectionCard(
                                icon = Icons.AutoMirrored.Filled.ShowChart,
                                iconTint = sudxEmeraldFg(),
                                title = "منحنى التركيز خلال آخر 7 أيام",
                                subtitle = "توزيع دقائق المذاكرة اليومية على مدار الأسبوع",
                                modifier = Modifier.testTag("stats_weekly_line_chart_card")
                            ) {
                                WeeklyStudyMinutesVicoChart(
                                    dailyStats = dailyStudyStats,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(205.dp)
                                )
                            }
                        }

                        item {
                            Text(
                                text = "تفصيل الساعات حسب المادة (${subjectStats.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        itemsIndexed(subjectStats, key = { _, item -> "study_sub_${item.subjectTitle}" }) { index, stat ->
                            SubjectStatBreakdownCard(
                                rank = index + 1,
                                stat = stat,
                                onStudySubject = { onOpenPomodoroForSubject(stat.subjectTitle) }
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = sudxGoldFg(),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "سجل جلسات بومودورو المكتملة",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                Text(
                                    text = "${filteredSessions.size} جلسة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = sudxGoldFg(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        items(filteredSessions.take(20), key = { "study_log_${it.id}" }) { session ->
                            CompletedSessionHistoryCard(
                                session = session,
                                onDelete = { viewModel.deletePomodoroSessionLog(session.id) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun CombinedProgressEmptyCard(
    hasHistoricalSessions: Boolean,
    filterTitle: String,
    hasAnyDataAtAll: Boolean,
    onOpenPomodoro: () -> Unit,
    onOpenPractice: () -> Unit
) {
    PremiumSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_empty_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(sudxGoldTintBg())
                    .border(1.5.dp, sudxGoldBorder(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = sudxGoldFg(),
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (hasAnyDataAtAll) {
                    "لوحة تقدّمك جاهزة للانطلاق"
                } else {
                    "لا توجد بيانات مسجلة في فترة «$filterTitle»"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasHistoricalSessions) {
                    "أكمل جلسة بومودورو جديدة أو حل اختباراً في أي مادة ليتم رسم ساعات المذاكرة وإتقان الأسئلة تلقائياً."
                } else {
                    "ابدأ جلسة تركيز في بومودورو أو حل بضعة أسئلة تدريبية، وستظهر هنا رسومك البيانية وسلسلة إنجازك اليومية فوراً."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PremiumActionButton(
                    onClick = onOpenPomodoro,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stats_start_first_pomodoro_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = SudXChampagneGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "جلسة مذاكرة",
                        fontWeight = FontWeight.Bold
                    )
                }
                PremiumOutlinedActionButton(
                    onClick = onOpenPractice,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stats_start_practice_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        tint = sudxGoldFg(),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "حل الأسئلة",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactPromptCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    PremiumSurfaceCard(
        containerColor = sudxGoldTintBg().copy(alpha = 0.65f),
        borderColor = sudxGoldBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = sudxGoldFg(),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            PremiumActionButton(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = actionText, fontWeight = FontWeight.Bold)
            }
        }
    }
}
