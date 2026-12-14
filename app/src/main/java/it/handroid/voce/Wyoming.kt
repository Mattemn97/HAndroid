package it.handroid.voce

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * Server Wyoming (il protocollo dei servizi vocali di HA) con un solo servizio: il
 * riconoscimento vocale del telefono (spec 0011). Ascolta solo su 127.0.0.1:10300;
 * HA lo usa con l'integrazione Wyoming come motore "voce in testo" di Assist.
 */
object Wyoming {
    const val TAG = "HAndroid-Voce"
    const val PORTA = 10300
    private var server: ServerSocket? = null

    fun avvia(ctx: Context) = runCatching {
        val s = ServerSocket().apply { reuseAddress = true; bind(InetSocketAddress(InetAddress.getLoopbackAddress(), PORTA)) }
        server = s
        val riconoscitore = Riconoscitore(ctx.applicationContext)
        thread(name = "wyoming") {
            while (!s.isClosed) {
                val c = runCatching { s.accept() }.getOrNull() ?: continue
                thread(name = "wyoming-conn") { servi(c, riconoscitore) }
            }
        }
        Log.i(TAG, "Servizio voce Wyoming su 127.0.0.1:$PORTA")
    }.onFailure { Log.e(TAG, "Servizio voce non avviato", it) }

    private fun servi(socket: Socket, r: Riconoscitore) = socket.use {
        val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
        val out = socket.getOutputStream()
        val audio = ByteArrayOutputStream()
        var lingua = "it"; var rate = 16000; var larghezza = 2; var canali = 1
        try {
            while (true) {
                val (tipo, dati, payload) = leggi(input) ?: break
                when (tipo) {
                    "describe" -> scrivi(out, "info", info())
                    "transcribe" -> dati.optString("language").takeIf { it.isNotEmpty() }?.let { lingua = it }
                    "audio-start" -> {
                        audio.reset()
                        rate = dati.optInt("rate", 16000); larghezza = dati.optInt("width", 2); canali = dati.optInt("channels", 1)
                    }
                    "audio-chunk" -> payload?.let { audio.write(it) }
                    "audio-stop" -> {
                        val testo = if (larghezza == 2) r.trascrivi(audio.toByteArray(), rate, canali, lingua) else ""
                        Log.i(TAG, "Trascritto (${audio.size()} byte): \"$testo\"")
                        scrivi(out, "transcript", JSONObject().put("text", testo).put("language", lingua))
                        audio.reset()
                    }
                }
            }
        } catch (e: Exception) {
            Log.i(TAG, "Connessione chiusa: ${e.message}")
        }
    }

    private fun info(): JSONObject {
        val autore = JSONObject().put("name", "Android").put("url", "https://developer.android.com/reference/android/speech/SpeechRecognizer")
        val modello = JSONObject().put("name", "android").put("description", "Riconoscimento vocale del telefono")
            .put("attribution", autore).put("installed", true).put("version", "1")
            .put("languages", JSONArray(listOf("it", "en", "de", "fr", "es")))
        val asr = JSONObject().put("name", "handroid").put("description", "Voce del telefono (HAndroid)")
            .put("attribution", autore).put("installed", true).put("version", "1")
            .put("models", JSONArray().put(modello))
        return JSONObject().put("asr", JSONArray().put(asr)).put("tts", JSONArray()).put("handle", JSONArray())
            .put("intent", JSONArray()).put("wake", JSONArray()).put("satellite", JSONObject.NULL)
    }

    /** Un evento: riga JSON d'intestazione, poi `data_length` byte di dati JSON e `payload_length` di payload. */
    internal fun leggi(input: InputStream): Triple<String, JSONObject, ByteArray?>? {
        val riga = ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b < 0) return null
            if (b == '\n'.code) break
            riga.write(b)
        }
        val h = JSONObject(riga.toString(Charsets.UTF_8))
        var dati = h.optJSONObject("data") ?: JSONObject()
        val lunghezzaDati = h.optInt("data_length", 0)
        if (lunghezzaDati > 0) {
            val extra = JSONObject(String(leggiTutto(input, lunghezzaDati), Charsets.UTF_8))
            extra.keys().forEach { dati.put(it, extra.get(it)) }
        }
        val lp = h.optInt("payload_length", 0)
        return Triple(h.getString("type"), dati, if (lp > 0) leggiTutto(input, lp) else null)
    }

    private fun leggiTutto(input: InputStream, n: Int): ByteArray {
        val b = ByteArray(n); var letti = 0
        while (letti < n) { val r = input.read(b, letti, n - letti); if (r < 0) error("fine inattesa"); letti += r }
        return b
    }

    internal fun scrivi(out: OutputStream, tipo: String, dati: JSONObject) {
        val d = dati.toString().toByteArray(Charsets.UTF_8)
        val h = JSONObject().put("type", tipo).put("version", "1.5.4").put("data_length", d.size).toString()
        synchronized(out) { out.write((h + "\n").toByteArray(Charsets.UTF_8)); out.write(d); out.flush() }
    }
}
