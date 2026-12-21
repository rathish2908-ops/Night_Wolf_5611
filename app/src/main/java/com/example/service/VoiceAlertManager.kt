package com.example.service

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.AlertType
import com.example.model.VoiceLanguage
import java.util.Locale

class VoiceAlertManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    var isMuted = false
    var currentLanguage: VoiceLanguage = VoiceLanguage.ENGLISH
        set(value) {
            field = value
            updateTtsLanguage()
        }

    // Cooldown tracking in milliseconds
    private var lastOverspeedAlertTime = 0L
    private var lastTurnAlertTime = 0L
    private var lastSuddenMovementAlertTime = 0L

    val overspeedCooldownMs = 8_000L
    val turnCooldownMs = 10_000L
    val suddenMovementCooldownMs = 6_000L

    var onSpeakingStateChanged: ((Boolean) -> Unit)? = null
    var isTamilSupported: Boolean = false
        private set

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            checkTamilSupport()
            updateTtsLanguage()
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    onSpeakingStateChanged?.invoke(true)
                }

                override fun onDone(utteranceId: String?) {
                    onSpeakingStateChanged?.invoke(false)
                }

                override fun onError(utteranceId: String?) {
                    onSpeakingStateChanged?.invoke(false)
                }
            })
            Log.d("VoiceAlertManager", "TTS Initialized successfully.")
        } else {
            Log.e("VoiceAlertManager", "TTS Initialization failed with code $status")
        }
    }

    private fun checkTamilSupport() {
        val tamilLocale = Locale.forLanguageTag("ta-IN")
        val available = tts?.isLanguageAvailable(tamilLocale)
        isTamilSupported = available == TextToSpeech.LANG_AVAILABLE ||
                available == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                available == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
    }

    private fun updateTtsLanguage() {
        if (!isInitialized) return
        when (currentLanguage) {
            VoiceLanguage.ENGLISH -> {
                tts?.language = Locale.US
            }
            VoiceLanguage.TAMIL -> {
                val tamilLocale = Locale.forLanguageTag("ta-IN")
                val result = tts?.setLanguage(tamilLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w("VoiceAlertManager", "Tamil language not installed on device TTS, falling back to English")
                    tts?.language = Locale.US
                }
            }
        }
    }

    /**
     * Plays the appropriate voice alert if cooldown has elapsed and audio is not muted.
     * Returns true if alert was actually voiced, false if on cooldown or muted.
     */
    fun triggerAlert(type: AlertType, forceTest: Boolean = false): Boolean {
        if (isMuted && !forceTest && type != AlertType.EMERGENCY_BROADCAST) {
            Log.d("VoiceAlertManager", "Alert suppressed because audio is muted.")
            return false
        }

        val currentTime = System.currentTimeMillis()

        if (!forceTest) {
            when (type) {
                AlertType.OVERSPEED -> {
                    if (currentTime - lastOverspeedAlertTime < overspeedCooldownMs) return false
                    lastOverspeedAlertTime = currentTime
                }
                AlertType.UPCOMING_TURN -> {
                    if (currentTime - lastTurnAlertTime < turnCooldownMs) return false
                    lastTurnAlertTime = currentTime
                }
                AlertType.SUDDEN_MOVEMENT -> {
                    if (currentTime - lastSuddenMovementAlertTime < suddenMovementCooldownMs) return false
                    lastSuddenMovementAlertTime = currentTime
                }
                AlertType.EMERGENCY_BROADCAST -> {
                    // Emergency broadcast is immediately prioritized
                }
            }
        }

        val textToSpeak = getAlertMessage(type, currentLanguage)
        speak(textToSpeak, isUrgent = (type == AlertType.SUDDEN_MOVEMENT || type == AlertType.EMERGENCY_BROADCAST))
        return true
    }

    fun triggerEmergencyBroadcast(customMessage: String? = null): Boolean {
        val textToSpeak = customMessage ?: getAlertMessage(AlertType.EMERGENCY_BROADCAST, currentLanguage)
        speak(textToSpeak, isUrgent = true)
        return true
    }

    fun getAlertMessage(type: AlertType, language: VoiceLanguage): String {
        return when (language) {
            VoiceLanguage.ENGLISH -> when (type) {
                AlertType.OVERSPEED -> "Reduce your speed. Drive safely."
                AlertType.UPCOMING_TURN -> "Go slow, turning point ahead."
                AlertType.SUDDEN_MOVEMENT -> "Warning! Drive carefully."
                AlertType.EMERGENCY_BROADCAST -> "Emergency assistance needed. Driver location broadcast active."
            }
            VoiceLanguage.TAMIL -> when (type) {
                AlertType.OVERSPEED -> "வேகத்தைக் குறைக்கவும். பாதுகாப்பாக ஓட்டவும்."
                AlertType.UPCOMING_TURN -> "மெதுவாக செல்லவும், முன்னால் திருப்பம் உள்ளது."
                AlertType.SUDDEN_MOVEMENT -> "எச்சரிக்கை! கவனமாக ஓட்டவும்."
                AlertType.EMERGENCY_BROADCAST -> "அவசர உதவி தேவை. இருப்பிட அறிவிப்பு இயக்கப்பட்டது."
            }
        }
    }

    private fun speak(message: String, isUrgent: Boolean) {
        if (!isInitialized) return
        val queueMode = if (isUrgent) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val utteranceId = "alert_${System.currentTimeMillis()}"
        tts?.speak(message, queueMode, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
