package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SmartToy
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GEMINI_LIVE_MODEL_NAME
import com.example.model.LiveTranscriptEntry
import com.example.model.LiveTutorVoice
import com.example.model.LiveVoiceStatus
import com.example.ui.components.PremiumSurfaceCard
import com.example.ui.components.SudXHeaderSurface
import com.example.ui.theme.SudXChampagneGold
import com.example.ui.theme.SudXCrimson
import com.example.ui.theme.SudXCrimsonSoft
import com.example.ui.theme.SudXEmerald
import com.example.ui.theme.SudXGoldTint
import com.example.ui.theme.SudXMidnightNavy
import com.example.ui.theme.SudXRoyalNavy
import com.example.ui.theme.SudXSapphireSlate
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
fun LiveVoiceConversationScreen(
    viewModel: TutorViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liveState by viewModel.liveVoiceState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedExplicitly by remember { mutableStateOf(false) }
    var quickTextPrompt by remember { mutableStateOf("") }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            permissionDeniedExplicitly = false
            viewModel.startLiveVoiceSession()
        } else {
            permissionDeniedExplicitly = true
        }
    }

    BackHandler {
        if (liveState.isActive) {
            viewModel.stopLiveVoiceSession(saveSummaryToChat = true)
        }
        onBack()
    }

    LaunchedEffect(liveState.transcripts.size, liveState.liveInputDraft, liveState.liveOutputDraft) {
        val total = liveState.transcripts.size +
            (if (liveState.liveInputDraft.isNotBlank()) 1 else 0) +
            (if (liveState.liveOutputDraft.isNotBlank()) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "live_voice_pulse")
    val orbPulse by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (liveState.status == LiveVoiceStatus.LISTENING) 1.18f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    val subjectHints = remember {
        listOf("الرياضيات", "الفيزياء", "الكيمياء", "التاريخ", "اللغة العربية", "اللغة الإنجليزية")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .testTag("live_voice_screen")
    ) {
        SudXHeaderSurface {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (liveState.isActive) {
                            viewModel.stopLiveVoiceSession(saveSummaryToChat = true)
                        }
                        onBack()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("live_voice_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "العودة",
                        tint = SudXGoldTint
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SudXChampagneGold.copy(alpha = 0.16f))
                        .border(1.dp, SudXChampagneGold.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = SudXChampagneGold,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "المحادثة الصوتية المباشرة",
                        style = MaterialTheme.typography.titleMedium,
                        color = SudXGoldTint,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "تفاعل صوتي فوري مع المعلم الذكي • $GEMINI_LIVE_MODEL_NAME",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE2E8F0)
                    )
                }

                if (liveState.status == LiveVoiceStatus.LISTENING) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SudXEmerald.copy(alpha = 0.24f))
                            .border(1.dp, SudXEmerald.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = liveState.formattedDuration,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD1FAE5),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Voice Status & Pulsing Orb Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SudXMidnightNavy,
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = if (liveState.status == LiveVoiceStatus.LISTENING) {
                            SudXEmerald.copy(alpha = 0.85f)
                        } else {
                            SudXChampagneGold.copy(alpha = 0.7f)
                        }
                    ),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(SudXMidnightNavy, SudXRoyalNavy, SudXSapphireSlate)
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Pulsing Orb
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(104.dp)
                                .testTag("live_voice_orb")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .graphicsLayer {
                                        val s = if (liveState.isActive) orbPulse else 1f
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        if (liveState.status == LiveVoiceStatus.LISTENING) {
                                            SudXEmerald.copy(alpha = 0.22f)
                                        } else {
                                            SudXChampagneGold.copy(alpha = 0.16f)
                                        }
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (liveState.status == LiveVoiceStatus.LISTENING) {
                                            SudXEmerald
                                        } else {
                                            SudXChampagneGold
                                        }
                                    )
                                    .clickable(enabled = !liveState.isActive) {
                                        if (hasAudioPermission) {
                                            viewModel.startLiveVoiceSession()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                when (liveState.status) {
                                    LiveVoiceStatus.CONNECTING -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 3.dp,
                                            color = SudXMidnightNavy
                                        )
                                    }
                                    LiveVoiceStatus.LISTENING -> {
                                        Icon(
                                            imageVector = Icons.Default.GraphicEq,
                                            contentDescription = "جلسة صوتية نشطة",
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            imageVector = Icons.Default.Mic,
                                            contentDescription = "بدء المحادثة الصوتية",
                                            tint = SudXMidnightNavy,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = liveState.status.labelAr,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SudXGoldTint,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (liveState.status == LiveVoiceStatus.LISTENING) {
                                "يمكنك مقاطعة المعلم وطرح سؤالك في أي لحظة بصوتك الطبيعي"
                            } else {
                                "اختر نبرة الصوت والمادة الدراسية ثم اضغط على بدء المحادثة الصوتية"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        if (liveState.isActive) {
                            Button(
                                onClick = { viewModel.stopLiveVoiceSession(saveSummaryToChat = true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SudXCrimson,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("live_voice_stop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CallEnd,
                                    contentDescription = "إنهاء المحادثة",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "إنهاء المحادثة الصوتية وحفظ الملخص",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (hasAudioPermission) {
                                        viewModel.startLiveVoiceSession()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SudXGoldTint,
                                    contentColor = SudXMidnightNavy
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("live_voice_start_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = "بدء المحادثة الصوتية",
                                    tint = SudXMidnightNavy,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (hasAudioPermission) {
                                        "بدء المحادثة الصوتية المباشرة"
                                    } else {
                                        "منح إذن الميكروفون وبدء المحادثة"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SudXMidnightNavy
                                )
                            }
                        }
                    }
                }

                // Microphone permission denied notice
                if (!hasAudioPermission && permissionDeniedExplicitly) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = sudxCrimsonSoftBg(),
                        border = BorderStroke(1.dp, sudxCrimsonFg().copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("live_voice_permission_notice")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = sudxCrimsonFg(),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "يتطلب التحدث الفوري مع المعلم إذن الميكروفون. اضغط لمنح الإذن والمحاولة مجدداً.",
                                style = MaterialTheme.typography.bodySmall,
                                color = sudxCrimsonFg(),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                            ) {
                                Text("منح الإذن", fontWeight = FontWeight.Bold, color = sudxCrimsonFg())
                            }
                        }
                    }
                }

                // Error Banner
                if (!liveState.errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SudXCrimsonSoft,
                        border = BorderStroke(1.dp, SudXCrimson.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("live_voice_error_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = SudXCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = liveState.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = SudXCrimson,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.dismissLiveVoiceError() }) {
                                Text("حسناً", fontWeight = FontWeight.Bold, color = SudXCrimson)
                            }
                        }
                    }
                }

                // Voice & Subject Selectors (editable when idle)
                AnimatedVisibility(visible = !liveState.isActive) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "نبرة صوت المعلم",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(LiveTutorVoice.entries) { voice ->
                                val selected = liveState.selectedVoice == voice
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.selectLiveVoice(voice) },
                                    label = {
                                        Text(
                                            text = "${voice.titleAr} (${voice.voiceId})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SudXRoyalNavy,
                                        selectedLabelColor = SudXGoldTint,
                                        containerColor = sudxGoldTintBg()
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = if (selected) SudXChampagneGold else sudxGoldBorder()
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("live_voice_option_${voice.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = "المادة الدراسية (اختياري)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                val allSelected = liveState.selectedSubjectHint == null
                                FilterChip(
                                    selected = allSelected,
                                    onClick = { viewModel.selectLiveVoiceSubjectHint(null) },
                                    label = { Text("عام • كل المواد", style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SudXMidnightNavy,
                                        selectedLabelColor = SudXGoldTint,
                                        containerColor = sudxNavySoftBg(),
                                        labelColor = sudxNavyFg()
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                            items(subjectHints) { subj ->
                                val selected = liveState.selectedSubjectHint == subj
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.selectLiveVoiceSubjectHint(subj) },
                                    label = { Text(subj, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SudXMidnightNavy,
                                        selectedLabelColor = SudXGoldTint,
                                        containerColor = sudxNavySoftBg(),
                                        labelColor = sudxNavyFg()
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }
                }

                // Real-time Transcripts Feed
                PremiumSurfaceCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "النص الفوري للمحادثة",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (liveState.status == LiveVoiceStatus.LISTENING) "مباشر الآن" else "Gemini 3.8 Live",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (liveState.status == LiveVoiceStatus.LISTENING) sudxEmeraldFg() else sudxGoldFg(),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (liveState.transcripts.isEmpty() &&
                            liveState.liveInputDraft.isBlank() &&
                            liveState.liveOutputDraft.isBlank()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = sudxGoldFg(),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "سيظهر هنا النص الفوري لكلامك وإجابات المعلم الذكي أثناء الجلسة الصوتية.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("live_voice_transcript_list"),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(liveState.transcripts, key = { it.id }) { entry ->
                                    LiveTranscriptBubble(entry = entry)
                                }
                                if (liveState.liveInputDraft.isNotBlank()) {
                                    item(key = "draft_user") {
                                        LiveTranscriptBubble(
                                            entry = LiveTranscriptEntry(
                                                id = "draft_user",
                                                isUser = true,
                                                text = liveState.liveInputDraft
                                            )
                                        )
                                    }
                                }
                                if (liveState.liveOutputDraft.isNotBlank()) {
                                    item(key = "draft_model") {
                                        LiveTranscriptBubble(
                                            entry = LiveTranscriptEntry(
                                                id = "draft_model",
                                                isUser = false,
                                                text = liveState.liveOutputDraft
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick text injection bar during an active voice session
                if (liveState.status == LiveVoiceStatus.LISTENING) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = quickTextPrompt,
                            onValueChange = { quickTextPrompt = it },
                            placeholder = {
                                Text(
                                    text = "أرسل مصطلحاً أو سؤالاً مكتوباً أثناء التحدث...",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (quickTextPrompt.isNotBlank()) {
                                        viewModel.sendLiveVoiceTextPrompt(quickTextPrompt)
                                        quickTextPrompt = ""
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SudXChampagneGold,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_voice_quick_prompt_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (quickTextPrompt.isNotBlank()) {
                                    viewModel.sendLiveVoiceTextPrompt(quickTextPrompt)
                                    quickTextPrompt = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SudXRoyalNavy)
                                .testTag("live_voice_send_prompt_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال نص للجلسة",
                                tint = SudXChampagneGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTranscriptBubble(entry: LiveTranscriptEntry) {
    val bg = if (entry.isUser) sudxNavySoftBg() else sudxGoldTintBg()
    val borderColor = if (entry.isUser) sudxNavyFg().copy(alpha = 0.25f) else sudxGoldBorder()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (entry.isUser) Icons.Default.Mic else Icons.Default.SmartToy,
                contentDescription = null,
                tint = if (entry.isUser) sudxNavyFg() else sudxGoldFg(),
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (entry.isUser) "أنت" else "المعلم الذكي",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (entry.isUser) sudxNavyFg() else sudxGoldFg()
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
