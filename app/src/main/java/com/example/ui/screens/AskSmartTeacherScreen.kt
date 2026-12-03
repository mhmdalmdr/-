package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CurriculumData
import com.example.model.AskTeacherGenerationState
import com.example.model.AskTeacherMessage
import com.example.ui.components.PremiumActionButton
import com.example.ui.components.PremiumSurfaceCard
import com.example.ui.components.SudXHeaderSurface
import com.example.ui.theme.SudXBronzeGold
import com.example.ui.theme.SudXChampagneGold
import com.example.ui.theme.SudXCrimson
import com.example.ui.theme.SudXEmerald
import com.example.ui.theme.SudXGoldTint
import com.example.ui.theme.SudXMidnightNavy
import com.example.ui.theme.SudXRoyalNavy
import com.example.ui.theme.SudXSoftGold
import com.example.ui.theme.sudxCrimsonFg
import com.example.ui.theme.sudxCrimsonSoftBg
import com.example.ui.theme.sudxEmeraldFg
import com.example.ui.theme.sudxEmeraldSoftBg
import com.example.ui.theme.sudxGoldBorder
import com.example.ui.theme.sudxGoldFg
import com.example.ui.theme.sudxGoldTintBg
import com.example.ui.theme.sudxNavyFg
import com.example.ui.theme.sudxNavySoftBg
import com.example.viewmodel.TutorViewModel

@Composable
fun AskSmartTeacherScreen(
    viewModel: TutorViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBack()
    }

    val state by viewModel.askTeacherState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    var isPickerExpanded by remember { mutableStateOf(true) }

    val isBusy = state.generationState is AskTeacherGenerationState.Loading ||
        state.generationState is AskTeacherGenerationState.Streaming

    LaunchedEffect(state.messages.size, state.generationState::class) {
        val hasStatus = state.generationState is AskTeacherGenerationState.Loading ||
            state.generationState is AskTeacherGenerationState.Streaming ||
            state.generationState is AskTeacherGenerationState.Error
        val targetCount = state.messages.size + if (hasStatus) 1 else 0
        if (targetCount > 0) {
            listState.animateScrollToItem(targetCount - 1)
        }
    }

    val submitQuestion = {
        val trimmed = state.questionInput.trim()
        if (trimmed.isNotEmpty() && !isBusy) {
            focusManager.clearFocus()
            viewModel.askCurriculumTeacherQuestion()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .testTag("ask_smart_teacher_screen")
    ) {
        // 1. Luxury SudX Top Header
        SudXHeaderSurface {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ask_teacher_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = SudXGoldTint
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(SudXSoftGold, SudXChampagneGold, SudXBronzeGold)
                            )
                        )
                        .border(1.dp, SudXGoldTint.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "اسأل المعلم الذكي",
                        tint = SudXMidnightNavy,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "اسأل المعلم الذكي",
                        style = MaterialTheme.typography.titleMedium,
                        color = SudXGoldTint,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "منهج الشهادة السودانية فقط • شرح مبسط",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (state.messages.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearAskTeacherConversation() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ask_teacher_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "محادثة جديدة",
                            tint = SudXChampagneGold
                        )
                    }
                }
            }
        }

        // 2. Subject & Lesson Selector Card (Collapsible)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ask_teacher_selector_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = sudxGoldFg(),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val summaryLabel = state.selectedSubject?.let { sub ->
                            val lessonPart = state.selectedLessonTitle?.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                            "${sub.title}$lessonPart"
                        } ?: "كل المواد • سؤال حر من المنهج"
                        Text(
                            text = summaryLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { isPickerExpanded = !isPickerExpanded },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ask_teacher_toggle_selector")
                    ) {
                        Icon(
                            imageVector = if (isPickerExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isPickerExpanded) "طي اختيار المادة والدرس" else "توسيع اختيار المادة والدرس",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(visible = isPickerExpanded) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Subject picker
                        Text(
                            text = "1. اختر المادة الدراسية:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item(key = "all_subjects") {
                                val isSelected = state.selectedSubjectId == null
                                FilterChip(
                                    selected = isSelected,
                                    enabled = !isBusy,
                                    onClick = { viewModel.selectAskTeacherSubject(null) },
                                    label = {
                                        Text(
                                            text = "سؤال عام",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SudXMidnightNavy,
                                        selectedLabelColor = SudXGoldTint
                                    ),
                                    modifier = Modifier.testTag("ask_teacher_subject_all")
                                )
                            }

                            items(CurriculumData.subjects, key = { it.id }) { subject ->
                                val isSelected = state.selectedSubjectId == subject.id
                                FilterChip(
                                    selected = isSelected,
                                    enabled = !isBusy,
                                    onClick = { viewModel.selectAskTeacherSubject(subject.id) },
                                    label = {
                                        Text(
                                            text = subject.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SudXMidnightNavy,
                                        selectedLabelColor = SudXGoldTint,
                                        containerColor = sudxNavySoftBg(),
                                        labelColor = sudxNavyFg()
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = if (isSelected) SudXChampagneGold else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier.testTag("ask_teacher_subject_${subject.id}")
                                )
                            }
                        }

                        // Lesson picker (shown when a subject is selected)
                        val lessons = state.availableLessons
                        if (state.selectedSubject != null && lessons.isNotEmpty()) {
                            Text(
                                text = "2. اختر الدرس من المنهج:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item(key = "general_in_subject") {
                                    val isGeneral = state.selectedLessonTitle.isNullOrBlank()
                                    FilterChip(
                                        selected = isGeneral,
                                        enabled = !isBusy,
                                        onClick = { viewModel.selectAskTeacherLesson(null, null) },
                                        label = {
                                            Text(
                                                text = "سؤال عام في المادة",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SudXRoyalNavy,
                                            selectedLabelColor = SudXChampagneGold
                                        ),
                                        modifier = Modifier.testTag("ask_teacher_lesson_general")
                                    )
                                }

                                itemsIndexed(lessons, key = { idx, pair -> "${idx}_${pair.second}" }) { idx, (unitId, title) ->
                                    val isSelected = state.selectedLessonTitle == title
                                    FilterChip(
                                        selected = isSelected,
                                        enabled = !isBusy,
                                        onClick = { viewModel.selectAskTeacherLesson(unitId, title) },
                                        label = {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SudXRoyalNavy,
                                            selectedLabelColor = SudXGoldTint,
                                            containerColor = sudxGoldTintBg(),
                                            labelColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = if (isSelected) SudXChampagneGold else sudxGoldBorder()
                                        ),
                                        modifier = Modifier.testTag("ask_teacher_lesson_$idx")
                                    )
                                }
                            }
                        }

                        // Explain selected lesson button
                        if (state.selectedSubject != null) {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.explainSelectedCurriculumLesson()
                                },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SudXRoyalNavy,
                                    contentColor = SudXGoldTint
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("ask_teacher_explain_lesson_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = SudXChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (!state.selectedLessonTitle.isNullOrBlank()) {
                                        "اشرح هذا الدرس بلغة بسيطة"
                                    } else {
                                        "اشرح أساسيات ${state.selectedSubject?.title.orEmpty()}"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Messages & Explanations Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
                    .testTag("ask_teacher_messages_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp)
            ) {
                if (state.messages.isEmpty() && !isBusy) {
                    item(key = "welcome_card") {
                        CurriculumGroundRulesCard(
                            onPickStarterQuestion = { starter ->
                                if (!isBusy) {
                                    viewModel.askCurriculumTeacherQuestion(starter)
                                }
                            }
                        )
                    }
                } else {
                    items(state.messages, key = { it.id }) { msg ->
                        AskTeacherMessageCard(
                            message = msg,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(msg.text))
                                Toast.makeText(context, "تم نسخ الإجابة", Toast.LENGTH_SHORT).show()
                            },
                            onSaveToNotes = {
                                val title = msg.lessonTitle?.takeIf { it.isNotBlank() }
                                    ?: "شرح المعلم الذكي"
                                viewModel.saveStudyNote(
                                    title = title,
                                    content = msg.text,
                                    subjectTitle = msg.subjectTitle ?: "الشهادة السودانية",
                                    isPinned = true
                                )
                                Toast.makeText(context, "تم الحفظ في ملاحظاتي التعليمية", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    // Follow-up chips after latest teacher message
                    if (!isBusy && state.messages.lastOrNull()?.isUser == false) {
                        item(key = "follow_ups") {
                            val followUps = listOf(
                                "بسّط الشرح أكثر" to "بسّط لي هذه النقطة أكثر بأسلوب أسهل وأمثلة قريبة من الفهم.",
                                "مثال من الامتحان" to "أعطني مثالاً تطبيقياً محلولاً من نمط امتحان الشهادة السودانية على هذا الدرس.",
                                "لخّص في 3 نقاط" to "لخّص لي هذا الدرس في 3 نقاط واضحة للحفظ والمراجعة."
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(followUps) { (label, prompt) ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { viewModel.askCurriculumTeacherQuestion(prompt) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Lightbulb,
                                                contentDescription = null,
                                                tint = sudxGoldFg(),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = sudxGoldTintBg(),
                                            labelColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = false,
                                            borderColor = sudxGoldBorder()
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Loading / Streaming / Error states
                when (val genState = state.generationState) {
                    is AskTeacherGenerationState.Loading -> {
                        item(key = "loading_item") {
                            PremiumSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ask_teacher_loading_card"),
                                containerColor = sudxNavySoftBg(),
                                cornerRadius = 18.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.5.dp,
                                        color = SudXRoyalNavy
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "يراجع المعلم الذكي منهج الشهادة السودانية ويُعد الشرح...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = sudxNavyFg()
                                    )
                                }
                            }
                        }
                    }
                    is AskTeacherGenerationState.Streaming -> {
                        item(key = "streaming_item") {
                            PremiumSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ask_teacher_streaming_card"),
                                containerColor = MaterialTheme.colorScheme.surface,
                                borderColor = SudXChampagneGold.copy(alpha = 0.7f),
                                cornerRadius = 18.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.SmartToy,
                                            contentDescription = null,
                                            tint = sudxGoldFg(),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "المعلم الذكي يشرح الآن...",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = sudxGoldFg()
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = genState.partialResponse,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 24.sp
                                    )
                                }
                            }
                        }
                    }
                    is AskTeacherGenerationState.Error -> {
                        item(key = "error_item") {
                            PremiumSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ask_teacher_error_card"),
                                containerColor = sudxCrimsonSoftBg(),
                                borderColor = SudXCrimson.copy(alpha = 0.45f),
                                cornerRadius = 16.dp
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = sudxCrimsonFg(),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = genState.errorMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = sudxCrimsonFg(),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { viewModel.retryLastAskTeacherPrompt() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SudXRoyalNavy,
                                            contentColor = SudXGoldTint
                                        ),
                                        modifier = Modifier.testTag("ask_teacher_retry_button")
                                    ) {
                                        Text("إعادة المحاولة")
                                    }
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }

        // 4. Question Input Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ask_teacher_input_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.questionInput,
                    onValueChange = { viewModel.updateAskTeacherInput(it) },
                    placeholder = {
                        Text(
                            text = "اكتب سؤالك من منهج الشهادة السودانية...",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    enabled = !isBusy,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitQuestion() }),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SudXChampagneGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ask_teacher_question_input")
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = submitQuestion,
                    enabled = state.questionInput.trim().isNotEmpty() && !isBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.questionInput.trim().isNotEmpty() && !isBusy) {
                                SudXRoyalNavy
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .minimumInteractiveComponentSize()
                        .testTag("ask_teacher_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال السؤال للمعلم",
                        tint = if (state.questionInput.trim().isNotEmpty() && !isBusy) {
                            SudXChampagneGold
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CurriculumGroundRulesCard(
    onPickStarterQuestion: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PremiumSurfaceCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = sudxEmeraldSoftBg(),
            borderColor = SudXEmerald.copy(alpha = 0.45f),
            cornerRadius = 20.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = sudxEmeraldFg(),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "معلمك الخاص بمنهج الشهادة السودانية",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• اختر المادة والدرس من الأعلى ثم اضغط «اشرح هذا الدرس بلغة بسيطة».\n• أو اكتب أي سؤال في المنهج أسفل الشاشة.\n• يلتزم المعلم بمنهج الشهادة السودانية فقط، وإذا كان السؤال خارج المنهج أو غير مؤكد سيقول بصدق: «لا أعرف» ولن يخترع.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 23.sp
                )
            }
        }

        Text(
            text = "أسئلة مقترحة للبداية:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val starters = listOf(
            "اشرح لي أسباب الثورة المهدية الأربعة والسبب المباشر بلغة بسيطة.",
            "كيف أحسب العجلة المركزية والقوة الجاذبة المركزية في الفيزياء؟",
            "ما هي قواعد المستثنى بـ (إلا) وكيف أميز بين التام والناقص؟"
        )
        starters.forEachIndexed { index, prompt ->
            Surface(
                onClick = { onPickStarterQuestion(prompt) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, sudxGoldBorder()),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ask_teacher_starter_$index")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = sudxGoldFg(),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AskTeacherMessageCard(
    message: AskTeacherMessage,
    onCopy: () -> Unit,
    onSaveToNotes: () -> Unit
) {
    if (message.isUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp, 4.dp, 18.dp, 18.dp),
                color = SudXRoyalNavy,
                border = BorderStroke(1.dp, SudXChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(0.88f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (!message.subjectTitle.isNullOrBlank()) {
                        val badgeText = listOfNotNull(message.subjectTitle, message.lessonTitle)
                            .joinToString(" • ")
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = SudXChampagneGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    } else {
        PremiumSurfaceCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ask_teacher_bot_card_${message.id}"),
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = SudXChampagneGold.copy(alpha = 0.55f),
            cornerRadius = 18.dp
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = sudxEmeraldFg(),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "المعلم الذكي • منهج الشهادة السودانية",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = sudxGoldFg()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 25.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onCopy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ask_teacher_copy_${message.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("نسخ")
                    }

                    TextButton(
                        onClick = onSaveToNotes,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ask_teacher_save_note_${message.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حفظ في ملاحظاتي")
                    }
                }
            }
        }
    }
}
