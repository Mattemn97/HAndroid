# 0011 · Voce in testo per Assist

**Requisito:** parlare con Assist senza cloud e senza costi. In HAndroid mancava un motore "voce in testo" (STT).

**Come:** un servizio Wyoming in Kotlin (`voce/Wyoming.kt`) su `127.0.0.1:10300`, collegato a HA con l'integrazione Wyoming. L'audio che HA riceve (app Companion, satelliti) passa al riconoscimento vocale di Android (`voce/Riconoscitore.kt`): sul telefono quando c'è (`createOnDeviceSpeechRecognizer`, Android 13+, audio da una pipe con `EXTRA_AUDIO_SOURCE`, a velocità reale).

**Dati:** l'audio resta sul telefono se il pacchetto della lingua è installato (sul 12T: `it-IT` offline di Android System Intelligence). Niente nel APK: il modello è quello di Google già nel telefono.

**Sicurezza:** solo loopback. Il riconoscimento vuole `RECORD_AUDIO` anche se l'audio non arriva dal microfono.

**Decisioni e conseguenze**
- Android invece di Vosk/Whisper: zero MB in più e qualità migliore; dipende dai servizi Google del telefono.
- Solo Android 13+ (API 33).
