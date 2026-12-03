package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.DailyQuizStat
import com.example.model.DailyStudyStat
import com.example.model.RecentQuizTrendPoint
import com.example.model.SubjectProgressSummary
import com.example.model.SubjectStudyStat
import com.example.ui.theme.SudXChampagneGold
import com.example.ui.theme.SudXEmerald
import com.example.ui.theme.SudXEmeraldDark
import com.example.ui.theme.SudXRoyalNavy
import com.example.ui.theme.sudxEmeraldFg
import com.example.ui.theme.sudxIsDarkTheme
import com.example.ui.theme.sudxNavyFg
import com.example.util.StudyStatsAggregator
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import java.util.Locale

@Composable
fun SubjectStudyHoursVicoChart(
    subjectStats: List<SubjectStudyStat>,
    modifier: Modifier = Modifier
) {
    val displayed = remember(subjectStats) { subjectStats.take(7) }
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(displayed) {
        if (displayed.isNotEmpty()) {
            val hoursList = displayed.map { it.totalHours.toDouble().coerceAtLeast(0.05) }
            modelProducer.runTransaction {
                columnSeries {
                    series(hoursList)
                }
            }
        }
    }

    val bottomLabels = remember(displayed) {
        displayed.map { StudyStatsAggregator.shortSubjectLabel(it.subjectTitle) }
    }
    val bottomValueFormatter = remember(bottomLabels) {
        CartesianValueFormatter { _, value, _ ->
            bottomLabels.getOrElse(value.toInt()) { "" }
        }
    }
    val startValueFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            String.format(Locale.US, "%.1f س", value)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ProvideVicoTheme(
            rememberM3VicoTheme(
                columnCartesianLayerColors = listOf(SudXChampagneGold, SudXRoyalNavy)
            )
        ) {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberColumnCartesianLayer(
                        columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                            rememberLineComponent(
                                fill = fill(SudXChampagneGold),
                                thickness = 18.dp
                            )
                        )
                    ),
                    startAxis = VerticalAxis.rememberStart(
                        valueFormatter = startValueFormatter
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(
                        valueFormatter = bottomValueFormatter
                    )
                ),
                modelProducer = modelProducer,
                modifier = modifier
            )
        }
    }
}

@Composable
fun WeeklyStudyMinutesVicoChart(
    dailyStats: List<DailyStudyStat>,
    modifier: Modifier = Modifier
) {
    val hasActivity = remember(dailyStats) { dailyStats.any { it.totalMinutes > 0 } }
    if (!hasActivity) {
        ChartEmptyHint(
            message = "لم تُسجَّل جلسات مذاكرة خلال آخر 7 أيام. ابدأ جلسة بومودورو اليوم لتفعيل المنحنى!",
            modifier = modifier
        )
        return
    }

    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(dailyStats) {
        if (dailyStats.isNotEmpty()) {
            val minutesList = dailyStats.map { it.totalMinutes.toDouble() }
            modelProducer.runTransaction {
                lineSeries {
                    series(minutesList)
                }
            }
        }
    }

    val dayLabels = remember(dailyStats) { dailyStats.map { it.dayLabel } }
    val bottomValueFormatter = remember(dayLabels) {
        CartesianValueFormatter { _, value, _ ->
            dayLabels.getOrElse(value.toInt()) { "" }
        }
    }
    val startValueFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            "${value.toInt()} د"
        }
    }
    val lineColor = sudxEmeraldFg()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ProvideVicoTheme(
            rememberM3VicoTheme(
                lineCartesianLayerColors = listOf(lineColor, SudXChampagneGold)
            )
        ) {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(),
                    startAxis = VerticalAxis.rememberStart(
                        valueFormatter = startValueFormatter
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(
                        valueFormatter = bottomValueFormatter
                    )
                ),
                modelProducer = modelProducer,
                modifier = modifier
            )
        }
    }
}

@Composable
fun SubjectQuizMasteryVicoChart(
    subjectSummaries: List<SubjectProgressSummary>,
    modifier: Modifier = Modifier
) {
    val displayed = remember(subjectSummaries) {
        subjectSummaries.sortedByDescending { it.averageMasteryPercent }.take(7)
    }
    if (displayed.isEmpty()) {
        ChartEmptyHint(
            message = "حل اختباراً واحداً على الأقل لعرض نسبة إتقانك حسب المادة.",
            modifier = modifier
        )
        return
    }

    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(displayed) {
        val values = displayed.map { it.averageMasteryPercent.toDouble().coerceIn(4.0, 100.0) }
        modelProducer.runTransaction {
            columnSeries {
                series(values)
            }
        }
    }

    val bottomLabels = remember(displayed) {
        displayed.map { StudyStatsAggregator.shortSubjectLabel(it.subjectTitle) }
    }
    val bottomValueFormatter = remember(bottomLabels) {
        CartesianValueFormatter { _, value, _ ->
            bottomLabels.getOrElse(value.toInt()) { "" }
        }
    }
    val startValueFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            "${value.toInt()}%"
        }
    }
    val barColor = if (sudxIsDarkTheme()) SudXEmerald else SudXEmeraldDark

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ProvideVicoTheme(
            rememberM3VicoTheme(
                columnCartesianLayerColors = listOf(barColor, SudXChampagneGold)
            )
        ) {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberColumnCartesianLayer(
                        columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                            rememberLineComponent(
                                fill = fill(barColor),
                                thickness = 18.dp
                            )
                        )
                    ),
                    startAxis = VerticalAxis.rememberStart(
                        valueFormatter = startValueFormatter
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(
                        valueFormatter = bottomValueFormatter
                    )
                ),
                modelProducer = modelProducer,
                modifier = modifier
            )
        }
    }
}

@Composable
fun WeeklyQuestionsSolvedVicoChart(
    dailyQuizStats: List<DailyQuizStat>,
    modifier: Modifier = Modifier
) {
    val hasActivity = remember(dailyQuizStats) { dailyQuizStats.any { it.questionsSolved > 0 } }
    if (!hasActivity) {
        ChartEmptyHint(
            message = "لم تحل أسئلة في آخر 7 أيام — جرّب اختباراً قصيراً اليوم ليرتفع عمود إنجازك!",
            modifier = modifier
        )
        return
    }

    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(dailyQuizStats) {
        val values = dailyQuizStats.map { it.questionsSolved.toDouble() }
        modelProducer.runTransaction {
            columnSeries {
                series(values)
            }
        }
    }

    val dayLabels = remember(dailyQuizStats) { dailyQuizStats.map { it.dayLabel } }
    val bottomValueFormatter = remember(dayLabels) {
        CartesianValueFormatter { _, value, _ ->
            dayLabels.getOrElse(value.toInt()) { "" }
        }
    }
    val startValueFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            "${value.toInt()} س"
        }
    }
    val barColor = sudxNavyFg()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ProvideVicoTheme(
            rememberM3VicoTheme(
                columnCartesianLayerColors = listOf(barColor, SudXChampagneGold)
            )
        ) {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberColumnCartesianLayer(
                        columnProvider = ColumnCartesianLayer.ColumnProvider.series(
                            rememberLineComponent(
                                fill = fill(barColor),
                                thickness = 18.dp
                            )
                        )
                    ),
                    startAxis = VerticalAxis.rememberStart(
                        valueFormatter = startValueFormatter
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(
                        valueFormatter = bottomValueFormatter
                    )
                ),
                modelProducer = modelProducer,
                modifier = modifier
            )
        }
    }
}

@Composable
fun QuizMasteryTrendVicoChart(
    trendPoints: List<RecentQuizTrendPoint>,
    modifier: Modifier = Modifier
) {
    if (trendPoints.size < 2) {
        val firstHint = trendPoints.firstOrNull()?.let {
            "نتيجة اختبارك الأول في «${it.subjectShort}»: ${it.masteryPercent}% (${it.solvedCount}/${it.totalCount} سؤال). أكمل اختباراً إضافياً لرسم منحنى تطوّرك!"
        } ?: "أكمل اختبارين على الأقل لرسم منحنى تطوّر مستواك في حل الأسئلة."
        ChartEmptyHint(message = firstHint, modifier = modifier)
        return
    }

    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(trendPoints) {
        val values = trendPoints.map { it.masteryPercent.toDouble() }
        modelProducer.runTransaction {
            lineSeries {
                series(values)
            }
        }
    }

    val labels = remember(trendPoints) { trendPoints.map { it.label } }
    val bottomValueFormatter = remember(labels) {
        CartesianValueFormatter { _, value, _ ->
            labels.getOrElse(value.toInt()) { "" }
        }
    }
    val startValueFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            "${value.toInt()}%"
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        ProvideVicoTheme(
            rememberM3VicoTheme(
                lineCartesianLayerColors = listOf(SudXChampagneGold, SudXEmerald)
            )
        ) {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(),
                    startAxis = VerticalAxis.rememberStart(
                        valueFormatter = startValueFormatter
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(
                        valueFormatter = bottomValueFormatter
                    )
                ),
                modelProducer = modelProducer,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun ChartEmptyHint(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
