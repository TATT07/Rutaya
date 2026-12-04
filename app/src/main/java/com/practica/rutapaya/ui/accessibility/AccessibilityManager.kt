package com.practica.rutapaya.ui.accessibility

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.practica.rutapaya.model.BusRoute
import java.util.Locale

enum class ColorAccessibilityMode(val displayName: String, val description: String) {
    STANDARD("Estándar", "Colores originales modernos"),
    HIGH_CONTRAST("Alto Contraste", "Fondo negro profundo con amarillo y blanco de máxima visibilidad"),
    COLORBLIND_SAFE("Daltonismo (Azul y Ámbar)", "Optimizado para daltonismo rojo-verde (deuteranopía y protanopía)")
}

enum class FontScaleMode(val displayName: String, val scale: Float) {
    NORMAL("Normal (100%)", 1.0f),
    LARGE("Grande (125%)", 1.25f),
    EXTRA_LARGE("Extra Grande (150%)", 1.50f)
}

class RutaPayaVoiceAssistant(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("es", "CO"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback a español estándar latinoamericano / internacional
                tts?.setLanguage(Locale("es", "US"))
                if (tts?.language == null) {
                    tts?.setLanguage(Locale("es", "ES"))
                }
            }
            // Velocidad suave y pausada para evitar que las palabras se corten o suenen apresuradas
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(1.0f)
            isInitialized = true
        } else {
            Log.e("RutaPayaTTS", "Error inicializando TextToSpeech: $status")
        }
    }

    fun speak(text: String) {
        if (isInitialized) {
            // Limpieza de caracteres que hacen que el motor TTS se trabe o entrecorte
            val cleanText = text
                .replace("•", ", ")
                .replace("/", " o ")
                .replace("-", " ")
                .replace("Av.", "Avenida ")
                .replace("Cl.", "Calle ")
                .replace("Cra.", "Carrera ")
                .trim()
            val utteranceId = "RutaPaya_${System.currentTimeMillis()}"
            // Usar QUEUE_FLUSH directamente sin tts?.stop() para que el buffer de audio no se corte bruscamente
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun speakRouteDetails(route: BusRoute) {
        val signboards = route.windowSignBoard.joinToString(", ")
        val streets = route.streetsUsed.take(3).joinToString(", ")
        val text = buildString {
            append("Ruta ${route.number}. ")
            append("Empresa: ${route.companyName}. ")
            append("Tipo de vehículo: ${route.busType}. ")
            append("Letrero: $signboards. ")
            append("Recorrido desde ${route.originTerminal}, hasta ${route.destinationTerminal}. ")
            append("Vías principales: $streets. ")
            append("Frecuencia: ${route.frequency}.")
        }
        speak(text)
    }

    fun speakNextStop(stopName: String, streetName: String, minutesRemaining: Int = 3) {
        val text = "Atención. Próxima parada: $stopName, en $streetName. Llegada estimada en $minutesRemaining minutos."
        speak(text)
    }

    fun speakStopAlarm(stopName: String) {
        val text = "¡Atención! Te estás acercando a tu parada de destino: $stopName. Prepárate para timbrar y descender de la buseta."
        speak(text)
    }

    fun speakVoiceSearch(query: String, matchCount: Int, routeNames: String) {
        val text = if (matchCount > 0) {
            "Búsqueda para $query. Encontré $matchCount rutas disponibles: $routeNames."
        } else {
            "No encontré rutas directas para $query. Intenta con otra calle o sitio de Cúcuta."
        }
        speak(text)
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
    }
}
