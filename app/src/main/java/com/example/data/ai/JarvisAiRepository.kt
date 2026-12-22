package com.example.data.ai

import com.example.data.local.ChatMessageEntity
import com.example.data.local.JarvisLanguage
import kotlinx.coroutines.delay

enum class AssistantMode(val label: String) {
    GENERAL("General"),
    TUTOR("Step-by-Step Tutor"),
    CODING("Coding Assistant")
}

data class AiReplyResult(
    val text: String,
    val isSamplePreview: Boolean = true,
    val detectedLanguage: JarvisLanguage
)

data class YoutubeCreatorPackage(
    val videoIdeas: List<String>,
    val titles: List<String>,
    val description: String,
    val hashtags: List<String>,
    val isSamplePreview: Boolean = true
)

data class FacebookCreatorPackage(
    val postText: String,
    val caption: String,
    val hashtags: List<String>,
    val pageTip: String,
    val isSamplePreview: Boolean = true
)

data class ImageLabPreviewResult(
    val promptSummary: String,
    val enhancedPrompt: String,
    val requiresFirebaseMessage: String
)

interface JarvisAiRepository {
    val isLiveGeminiEnabled: Boolean

    suspend fun generateChatReply(
        prompt: String,
        history: List<ChatMessageEntity>,
        language: JarvisLanguage,
        mode: AssistantMode,
        documentContext: String? = null
    ): AiReplyResult

    suspend fun generateYoutubePackage(
        topic: String,
        language: JarvisLanguage
    ): YoutubeCreatorPackage

    suspend fun generateFacebookPackage(
        topic: String,
        tone: String,
        language: JarvisLanguage
    ): FacebookCreatorPackage

    suspend fun generateCodeAssistance(
        programmingLanguage: String,
        prompt: String,
        replyLanguage: JarvisLanguage
    ): AiReplyResult

    suspend fun analyzeDocument(
        fileName: String,
        contentPreview: String,
        question: String,
        language: JarvisLanguage
    ): AiReplyResult

    suspend fun previewImageRequest(
        prompt: String,
        style: String
    ): ImageLabPreviewResult
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * All AI responses are clearly labeled as sample previews and avoid any direct API key usage.
 */
class PlaceholderJarvisAiRepository : JarvisAiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    private fun resolveLanguage(prompt: String, selected: JarvisLanguage): JarvisLanguage {
        val hasDevanagari = prompt.any { it in '\u0900'..'\u097F' }
        if (!hasDevanagari) return selected
        val marathiHints = listOf("आहे", "काय", "कसे", "मराठी", "मला", "तुम्ही", "करा", "सांगा", "नाही")
        return if (marathiHints.any { prompt.contains(it) }) JarvisLanguage.MARATHI else JarvisLanguage.HINDI
    }

    override suspend fun generateChatReply(
        prompt: String,
        history: List<ChatMessageEntity>,
        language: JarvisLanguage,
        mode: AssistantMode,
        documentContext: String?
    ): AiReplyResult {
        delay(450)
        val effectiveLang = resolveLanguage(prompt, language)
        val contextCount = history.size
        val lower = prompt.lowercase()

        val body = when {
            !documentContext.isNullOrBlank() -> formatDocPreview(prompt, documentContext, effectiveLang)
            mode == AssistantMode.CODING || lower.contains("code") || lower.contains("kotlin") || lower.contains("python") ->
                formatCodingPreview("Kotlin / Python", prompt, effectiveLang)
            mode == AssistantMode.TUTOR || lower.contains("explain") || lower.contains("solve") || lower.contains("how") ||
                lower.contains("समजा") || lower.contains("स्पष्ट") || lower.contains("कसे") ->
                formatStepByStepPreview(prompt, effectiveLang, contextCount)
            else -> formatGeneralPreview(prompt, effectiveLang, contextCount)
        }

        return AiReplyResult(
            text = body,
            isSamplePreview = true,
            detectedLanguage = effectiveLang
        )
    }

    private fun formatGeneralPreview(prompt: String, lang: JarvisLanguage, contextCount: Int): String {
        return when (lang) {
            JarvisLanguage.MARATHI -> """
                [नमुना AI प्रतिसाद — थेट Gemini साठी Firebase आवश्यक]
                नमस्कार, मी JARVIS आहे. तुम्ही विचारले: "$prompt"
                
                • संभाषण संदर्भ: तुमच्या मागील $contextCount संदेशांचा संदर्भ लक्षात ठेवला आहे.
                • सारांश: हा विषय सोप्या भाषेत समजून घेण्यासाठी मुख्य मुद्दे खालीलप्रमाणे आहेत — प्रथम मूलभूत संकल्पना स्पष्ट करा, नंतर प्रत्यक्ष उदाहरण पहा.
                • पुढची पायरी: थेट व सखोल उत्तरांसाठी Firebase AI Logic सुरू करा.
            """.trimIndent()

            JarvisLanguage.HINDI -> """
                [नमूना AI उत्तर — लाइव Gemini के लिए Firebase आवश्यक]
                नमस्ते, मैं JARVIS हूँ। आपने पूछा: "$prompt"
                
                • वार्तालाप संदर्भ: पिछले $contextCount संदेशों का संदर्भ सुरक्षित है।
                • मुख्य बिंदु: किसी भी विषय को आसानी से समझने के लिए पहले बुनियादी नियम समझें और फिर एक व्यावहारिक उदाहरण हल करें।
                • सुझाव: लाइव और कस्टम Gemini उत्तरों के लिए कृपया Firebase AI Logic सक्षम करें।
            """.trimIndent()

            JarvisLanguage.ENGLISH -> """
                [Sample AI Preview — Firebase Required for Live Gemini]
                I am JARVIS. Regarding your request: "$prompt"
                
                • Context Memory: Tracking $contextCount previous turns in your local session.
                • Key Insight: Break the question down into core principles first, verify constraints, and apply a concrete example.
                • Next Step: Connect Firebase AI Logic to unlock live Gemini reasoning for any custom question.
            """.trimIndent()
        }
    }

    private fun formatStepByStepPreview(prompt: String, lang: JarvisLanguage, contextCount: Int): String {
        return when (lang) {
            JarvisLanguage.MARATHI -> """
                [नमुना शैक्षणिक उत्तर — थेट Gemini साठी Firebase आवश्यक]
                विषय: "$prompt" (संदर्भ: $contextCount संदेश)
                
                पायरी १ — मुख्य संकल्पना: प्रश्नातील मूळ घटक आणि सूत्र ओळखा.
                पायरी २ — विश्लेषण: दिलेल्या माहितीची क्रमवार मांडणी करा आणि अनावश्यक भाग वेगळे करा.
                पायरी ३ — उदाहरण व निष्कर्ष: लहान उदाहरणाद्वारे उत्तर तपासा.
                
                टीप: तुमच्या विशिष्ट गणिताच्या किंवा शालेय प्रश्नांच्या थेट सोडवणुकीसाठी Firebase AI Logic सक्षम करा.
            """.trimIndent()

            JarvisLanguage.HINDI -> """
                [नमूना स्टेप-बाय-स्टेप उत्तर — लाइव Gemini के लिए Firebase आवश्यक]
                विषय: "$prompt" (पिछले संदेश: $contextCount)
                
                चरण 1 — मूल सिद्धांत: प्रश्न के मुख्य शब्दों और नियम को पहचानें।
                चरण 2 — तार्किक क्रम: दी गई जानकारी को छोटे भागों में बाँटकर हल करें।
                चरण 3 — सत्यापन: अंतिम उत्तर की जाँच एक सरल उदाहरण से करें।
                
                नोट: वास्तविक प्रश्नों के सटीक समाधान के लिए Firebase AI Logic जोड़ें।
            """.trimIndent()

            JarvisLanguage.ENGLISH -> """
                [Sample Step-by-Step Tutor — Firebase Required for Live Gemini]
                Topic: "$prompt" (Context turns: $contextCount)
                
                Step 1 — Identify Core Concept: Clarify what is given and what needs to be solved.
                Step 2 — Break Into Sub-Problems: Solve each smaller rule sequentially without skipping steps.
                Step 3 — Verify With an Example: Plug in a simple test case to confirm the result.
                
                Note: Enable Firebase AI Logic for live Gemini tutoring on any math, science, or study question.
            """.trimIndent()
        }
    }

    private fun formatDocPreview(prompt: String, docPreview: String, lang: JarvisLanguage): String {
        val snippet = docPreview.take(180).replace("\n", " ").trim()
        return when (lang) {
            JarvisLanguage.MARATHI -> """
                [नमुना दस्तऐवज सहाय्यक — थेट Gemini साठी Firebase आवश्यक]
                प्रश्न: "$prompt"
                दस्तऐवजाचा नमुना भाग: "$snippet..."
                
                प्रत्यक्ष फाइल वाचन यशस्वी झाले आहे. सखोल AI सारांश व प्रश्नोत्तरांसाठी Firebase AI Logic आवश्यक आहे.
            """.trimIndent()

            JarvisLanguage.HINDI -> """
                [नमूना दस्तावेज़ सहायक — लाइव Gemini के लिए Firebase आवश्यक]
                प्रश्न: "$prompt"
                फ़ाइल का अंश: "$snippet..."
                
                फ़ाइल को सुरक्षित रूप से पढ़ा गया है। लाइव Gemini सारांश के लिए Firebase AI Logic सक्षम करें।
            """.trimIndent()

            JarvisLanguage.ENGLISH -> """
                [Sample Document Assistant — Firebase Required for Live Gemini]
                Question: "$prompt"
                Extracted File Snippet: "$snippet..."
                
                Your file was read securely via Android's Storage Access Framework. Enable Firebase AI Logic for deep Gemini document Q&A.
            """.trimIndent()
        }
    }

    private fun formatCodingPreview(programmingLanguage: String, prompt: String, lang: JarvisLanguage): String {
        val header = when (lang) {
            JarvisLanguage.MARATHI -> "[नमुना कोडिंग सहाय्यक ($programmingLanguage) — थेट Gemini साठी Firebase आवश्यक]"
            JarvisLanguage.HINDI -> "[नमूना कोडिंग सहायक ($programmingLanguage) — लाइव Gemini के लिए Firebase आवश्यक]"
            JarvisLanguage.ENGLISH -> "[Sample Coding Assistant ($programmingLanguage) — Firebase Required for Live Gemini]"
        }
        return """
            $header
            Prompt: $prompt
            
            ```kotlin
            // Sample structured starter template
            fun solveTask(input: String): String {
                val normalized = input.trim()
                return "Processed: ${'$'}normalized"
            }
            ```
            Tip: Enable Firebase AI Logic to generate production code, bug fixes, and explanations from Gemini.
        """.trimIndent()
    }

    override suspend fun generateYoutubePackage(
        topic: String,
        language: JarvisLanguage
    ): YoutubeCreatorPackage {
        delay(400)
        val cleanTopic = topic.ifBlank { "Futuristic AI Productivity" }
        return when (language) {
            JarvisLanguage.MARATHI -> YoutubeCreatorPackage(
                videoIdeas = listOf(
                    "नमुना कल्पना १: $cleanTopic — नवशिक्यांसाठी संपूर्ण मार्गदर्शक",
                    "नमुना कल्पना २: $cleanTopic मधील ५ मोठ्या चुका ज्या टाळल्या पाहिजेत",
                    "नमुना कल्पना ३: $cleanTopic वापरून वेळ कसा वाचवायचा?"
                ),
                titles = listOf(
                    "$cleanTopic संपूर्ण माहिती मराठीत | सोप्या टिप्स!",
                    "$cleanTopic शिकायचे आहे? हा व्हिडिओ नक्की पहा!"
                ),
                description = "[नमुना AI वर्णन — थेट Gemini साठी Firebase आवश्यक]\nया व्हिडिओमध्ये आपण $cleanTopic बद्दल सविस्तर माहिती पाहणार आहोत. व्हिडिओ आवडल्यास Like आणि Subscribe करा.",
                hashtags = listOf("#MarathiTech", "#JarvisAI", "#YouTubeCreator", "#Learning"),
                isSamplePreview = true
            )

            JarvisLanguage.HINDI -> YoutubeCreatorPackage(
                videoIdeas = listOf(
                    "नमूना आइडिया 1: $cleanTopic — शुरुआती लोगों के लिए आसान गाइड",
                    "नमूना आइडिया 2: $cleanTopic में 5 आम गलतियाँ और समाधान",
                    "नमूना आइडिया 3: 10 मिनट में $cleanTopic सीखें"
                ),
                titles = listOf(
                    "$cleanTopic हिंदी में पूरी जानकारी | Step by Step",
                    "$cleanTopic के स्मार्ट ट्रिक्स जो आपको जरूर जानने चाहिए!"
                ),
                description = "[नमूना AI विवरण — लाइव Gemini के लिए Firebase आवश्यक]\nइस वीडियो में हम $cleanTopic को आसान भाषा में समझेंगे। चैनल को सब्सक्राइब करना न भूलें!",
                hashtags = listOf("#HindiTech", "#JarvisAI", "#YouTubeTips", "#Creator"),
                isSamplePreview = true
            )

            JarvisLanguage.ENGLISH -> YoutubeCreatorPackage(
                videoIdeas = listOf(
                    "Sample Idea 1: $cleanTopic — Beginner's Complete Walkthrough",
                    "Sample Idea 2: 5 Common Mistakes in $cleanTopic (And How to Fix Them)",
                    "Sample Idea 3: Real-World $cleanTopic Workflow in 10 Minutes"
                ),
                titles = listOf(
                    "$cleanTopic Explained Simply | Step-by-Step Guide",
                    "Master $cleanTopic Fast — Practical Tips for Beginners"
                ),
                description = "[Sample AI Description — Firebase Required for Live Gemini]\nIn this video, JARVIS breaks down $cleanTopic into clear, actionable steps for beginners and creators. Subscribe for more tutorials!",
                hashtags = listOf("#JarvisAI", "#TechGuide", "#YouTubeCreator", "#Productivity"),
                isSamplePreview = true
            )
        }
    }

    override suspend fun generateFacebookPackage(
        topic: String,
        tone: String,
        language: JarvisLanguage
    ): FacebookCreatorPackage {
        delay(400)
        val cleanTopic = topic.ifBlank { "Daily Tech & Motivation" }
        return when (language) {
            JarvisLanguage.MARATHI -> FacebookCreatorPackage(
                postText = "[नमुना Facebook पोस्ट — थेट Gemini साठी Firebase आवश्यक]\n$cleanTopic बद्दल आज काहीतरी नवीन शिकूया! ($tone शैली)\nतुमचे मत कमेंटमध्ये नक्की कळवा.",
                caption = "$cleanTopic सोप्या शब्दांत — आजची खास टीप!",
                hashtags = listOf("#MarathiPost", "#Motivation", "#DigitalCreator", "#JarvisAI"),
                pageTip = "प्रश्नाने पोस्ट शेवट केल्यास कमेंट्स आणि एंगेजमेंट वाढते.",
                isSamplePreview = true
            )

            JarvisLanguage.HINDI -> FacebookCreatorPackage(
                postText = "[नमूना Facebook पोस्ट — लाइव Gemini के लिए Firebase आवश्यक]\nआज बात करते हैं $cleanTopic के बारे में ($tone अंदाज में)।\nआपको यह आइडिया कैसा लगा? कमेंट में बताएं!",
                caption = "$cleanTopic: आज का उपयोगी विचार और टिप!",
                hashtags = listOf("#HindiPost", "#CreatorLife", "#SmartTips", "#JarvisAI"),
                pageTip = "साफ इमेज और छोटा प्रश्न जोड़ने से रीच बेहतर होती है।",
                isSamplePreview = true
            )

            JarvisLanguage.ENGLISH -> FacebookCreatorPackage(
                postText = "[Sample Facebook Post — Firebase Required for Live Gemini]\nExploring $cleanTopic today in a $tone voice.\nSmall daily steps create big results—what is your top takeaway?",
                caption = "Quick insight on $cleanTopic — save this for later!",
                hashtags = listOf("#Community", "#CreatorTips", "#DailyInsight", "#JarvisAI"),
                pageTip = "Post during peak evening hours and reply to the first 5 comments quickly.",
                isSamplePreview = true
            )
        }
    }

    override suspend fun generateCodeAssistance(
        programmingLanguage: String,
        prompt: String,
        replyLanguage: JarvisLanguage
    ): AiReplyResult {
        delay(350)
        return AiReplyResult(
            text = formatCodingPreview(programmingLanguage, prompt, replyLanguage),
            isSamplePreview = true,
            detectedLanguage = replyLanguage
        )
    }

    override suspend fun analyzeDocument(
        fileName: String,
        contentPreview: String,
        question: String,
        language: JarvisLanguage
    ): AiReplyResult {
        delay(350)
        return AiReplyResult(
            text = formatDocPreview("[$fileName] $question", contentPreview, language),
            isSamplePreview = true,
            detectedLanguage = language
        )
    }

    override suspend fun previewImageRequest(
        prompt: String,
        style: String
    ): ImageLabPreviewResult {
        delay(300)
        return ImageLabPreviewResult(
            promptSummary = prompt.ifBlank { "Futuristic holographic arc reactor" },
            enhancedPrompt = "Subject: ${prompt.ifBlank { "JARVIS Holographic Interface" }} | Style: $style | Lighting: Electric cyan & deep navy rim light",
            requiresFirebaseMessage = "AI image generation (Gemini Nano Banana 2.1) requires enabling Firebase AI Logic. No synthetic placeholder image is fabricated."
        )
    }
}
