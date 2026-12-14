package it.handroid.voce

import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * Trasforma in testo un audio già registrato (PCM 16 bit) con il riconoscimento vocale
 * di Android, sul telefono quando c'è (Android 13+: audio passato da una pipe con
 * EXTRA_AUDIO_SOURCE, senza microfono). SpeechRecognizer vuole il thread principale.
 */
class Riconoscitore(private val ctx: Context) {
    private val main = Handler(Looper.getMainLooper())

    fun trascrivi(pcm: ByteArray, rate: Int, canali: Int, lingua: String): String {
        if (pcm.isEmpty()) return ""
        val fatto = CountDownLatch(1)
        var testo = ""
        val (lettura, scrittura) = ParcelFileDescriptor.createPipe()
        var sr: SpeechRecognizer? = null
        main.post {
            runCatching {
                val locale = SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)
                sr = (if (locale) SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx) else SpeechRecognizer.createSpeechRecognizer(ctx)).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onResults(r: Bundle) {
                            testo = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                            fatto.countDown()
                        }
                        override fun onError(e: Int) { Log.w(Wyoming.TAG, "Riconoscimento fallito: $e (sul telefono: $locale)"); fatto.countDown() }
                        override fun onReadyForSpeech(p: Bundle?) {}
                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(v: Float) {}
                        override fun onBufferReceived(b: ByteArray?) {}
                        override fun onEndOfSpeech() {}
                        override fun onPartialResults(p: Bundle?) {}
                        override fun onEvent(t: Int, p: Bundle?) {}
                    })
                }
                val tag = if (lingua.contains('-') || lingua.contains('_')) lingua.replace('_', '-') else "$lingua-${lingua.uppercase()}"
                sr!!.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                    putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, lettura)
                    putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, canali)
                    putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                    putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, rate)
                })
            }.onFailure { Log.w(Wyoming.TAG, "Riconoscitore non avviato", it); fatto.countDown() }
        }
        // L'audio va nella pipe, poi un secondo di silenzio perché il riconoscitore chiuda la frase.
        thread(name = "voce-pipe") {
            runCatching {
                ParcelFileDescriptor.AutoCloseOutputStream(scrittura).use { o ->
                    // a velocità reale (pezzi da 100 ms): più veloce il riconoscitore perde le parole
                    val pezzo = rate * 2 * canali / 10
                    val tutto = pcm + ByteArray(rate * 2 * canali)
                    for (i in tutto.indices step pezzo) { o.write(tutto, i, minOf(pezzo, tutto.size - i)); Thread.sleep(100) }
                }
            }
        }
        if (!fatto.await(20, TimeUnit.SECONDS)) Log.w(Wyoming.TAG, "Riconoscimento: tempo scaduto")
        main.post { runCatching { sr?.destroy() } }
        runCatching { lettura.close() }
        return testo
    }
}
