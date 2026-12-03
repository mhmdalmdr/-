package com.example.model

const val GEMINI_LIVE_MODEL_NAME = "gemini-3.8-live"

enum class LiveVoiceStatus(val labelAr: String) {
    IDLE("جاهز لبدء المحادثة الصوتية"),
    CONNECTING("جاري الاتصال بالمعلم المباشر..."),
    LISTENING("محادثة صوتية نشطة • استمع وتحدث بحرية"),
    ERROR("تعذر الاتصال بالمحادثة الصوتية")
}

enum class LiveTutorVoice(
    val voiceId: String,
    val titleAr: String,
    val subtitleAr: String
) {
    AOEDE("Aoede", "صوت هادئ ومتزن", "مناسب للشرح المفصل والمراجعة"),
    PUCK("Puck", "صوت حيوي ومشجع", "مناسب للأسئلة السريعة والتفاعل"),
    FENRIR("Fenrir", "صوت عميق وواضح", "مناسب لمسائل الفيزياء والرياضيات"),
    KORE("Kore", "صوت واضح ومنظم", "مناسب للغة العربية والتاريخ")
}

data class LiveTranscriptEntry(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class LiveVoiceUiState(
    val status: LiveVoiceStatus = LiveVoiceStatus.IDLE,
    val selectedVoice: LiveTutorVoice = LiveTutorVoice.AOEDE,
    val selectedSubjectHint: String? = null,
    val transcripts: List<LiveTranscriptEntry> = emptyList(),
    val liveInputDraft: String = "",
    val liveOutputDraft: String = "",
    val elapsedSeconds: Int = 0,
    val errorMessage: String? = null
) {
    val isActive: Boolean
        get() = status == LiveVoiceStatus.CONNECTING || status == LiveVoiceStatus.LISTENING

    val formattedDuration: String
        get() {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            return String.format("%02d:%02d", mins, secs)
        }
}
