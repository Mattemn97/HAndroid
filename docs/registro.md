# Registro dei lavori

Cosa è stato fatto, cosa si è scoperto e cosa resta aperto. Le voci più recenti stanno in alto. Ogni sessione di lavoro aggiunge una voce.

## 2026-12-14 · 0.7.2: bilancia Xiaomi a schermo spento, plancia Salute, voce per Assist

**Voce (spec 0011):** servizio Wyoming in Kotlin su 127.0.0.1:10300 con il riconoscimento vocale di Android. Sul 12T il pacchetto `it-IT` offline c'è e accetta l'audio da pipe, ma con `RECORD_AUDIO` negato restituisce risultati vuoti ("empty final recognition results"): il permesso ora si chiede all'apertura dell'app. Da verificare dopo il permesso. Sul 12T anche `packages/voce.yaml` (frasi su misura) e assistente "Casa" in italiano.

**Risultato:** Mi Body Composition Scale 2 in HA con xiaomi_ble; a schermo spento non arrivava perché il suo service data (`181B`) mancava dai filtri di spec 0005 B4. Aggiunti `181B` e `181D` (Mi Scale).

**Fatto**
- Sul 12T: `packages/salute.yaml` (pesate divise tra due persone sopra/sotto 75 kg; BMI, massa magra di Sun 2003 dall'impedenza, grasso, acqua, metabolismo Mifflin-St Jeor) e plancia `casa-salute`.

- Verificato: prima pesata a piedi nudi arrivata con la 0.7.2 (peso, impedenza 487 Ω e valori calcolati).
- `ProxyBle`: dopo una scansione fallita il callback restava registrato e ogni riavvio dava `1` (già avviata), anche a schermo acceso: ora si ferma sempre prima di ripartire.
- Gugu (Google Mini): `packages/gugu.yaml` sul telefono, script che fanno leggere a Gugu le risposte di Assist (`conversation.process` + `tts.speak`), e plancia "Gugu" con sei pulsanti. Verificato: il riepilogo casa si sente.
- Accesso da fuori: dominio `matteo-filippini.it` (Aruba, DNS su Cloudflare Free), tunnel "handroid" collegato, `casa.matteo-filippini.it` → `localhost:8123`, `external_url` impostato. Il token si mette con `metti-token-tunnel.ps1` (dagli appunti, via adb).
- Google Home: `packages/google.yaml` (progetto `casa-handroid`, esposizione esplicita, Breaker escluso) e integrazione cloud-to-cloud "Casa" in prova. Collegata dall'app Google Home il 15/12 (comandi al termostato provati). Token del tunnel ruotato e 2FA attivata in HA.

**Aperto**
- Bilancia dal bagno: a schermo acceso e in carica la scansione girava, ma la bilancia non compariva tra gli annunci ricevuti. Prima del riavvio di HA (19:47) la scansione di HAndroid risultava ferma senza errori nel log. Integrazioni BLE (ventilatore FanLamp) accantonate.
- MIUI (12T, HyperOS) sospende a schermo spento anche la scansione con filtri: `BtGatt.ScanManager: screen is off, force suspend scan`, a volte `MIUI PERMISSION DENIED`. I filtri di B4 non bastano su Xiaomi: le pesate arrivano solo a schermo acceso.

## 2026-11-21 · 0.7.1: interfaccia nuova

**Risultato:** schermata dell'app rifatta; installata sul 12T sopra la 0.7.0 senza disinstallare (stessa firma, build `usb`).

**Fatto**
- `Ui.kt`: schede arrotondate, scheda di stato in cima (pallino verde/giallo/grigio, Apri, Riavvia, Avvia/Ferma), avviso batteria come scheda gialla che compare solo se serve, righe toccabili con lo stato sotto il titolo. Solo viste di Android: niente librerie in più.
- Tema chiaro o scuro secondo il telefono (`res/values-night`), icona dell'app (casa con telefono, adattiva da Android 8).
- Le informazioni che prima erano un blocco di testo in fondo stanno ora sotto la riga a cui si riferiscono.

## 2026-11-21 · 0.7.0: telecamere cloud, build "usb", avviso batteria

**Risultato:** 0.7.0 installata sul 12T sopra un backup completo, configurazione rimessa com'era. Prima parte della 0.7: satellite vocale, fotocamera, altoparlante e build automatica restano da fare (docs/piano-versioni.md).

**Fatto**
- Telecamera Tuya del balcone: l'istantanea dava 500 perché FFmpeg non aveva TLS e il video Tuya è `rtsps://`. FFmpeg ricompilato con mbedTLS 3.6.4 statica (diventa LGPL 3, sempre senza GPL); sul 12T `ffmpeg -protocols` elenca `tls` e `https` e un fotogramma vero arriva dalla telecamera. `stream:` nella configurazione iniziale (av si installa dai wheel inclusi).
- Build `usb`: come release, stessa firma, ma debuggable. `rilascio.sh` la usa per l'APK del proprio telefono; su Play va `release`.
- Avviso all'apertura se manca l'esclusione dalla batteria: senza, Android blocca il riavvio del servizio (`ForegroundServiceStartNotAllowedException` dopo il codice 100 di HA) e il server resta spento.
- Plancia Termostato con fasce orarie (aiutante `schedule`, comfort/ridotta, automazioni) e mappa Windy incorporata. I dati di Windy non entrano in HA: la loro API è a pagamento e separata dall'abbonamento.

## 2026-11-21 · Ripristino del 12T: preparazione

**Risultato:** la 0.6.0 di rilascio è installata sul 12T, ma non permette `run-as`; il ripristino della configurazione aspetta la conferma dell'utente.

**Fatto**
- Trovato in Download il backup completo `HAndroid-backup-ha-config-2026-11-15.tar.gz`: dashboard Animali e Corrente, `packages/animali.yaml` ed `energia.yaml`, Xiaomi Home (mangiatoia, fontanella), proxy ESPHome.
- Regola nuova in AGENTS.md: sul telefono dell'utente va sempre la build di debug.

- Configurazione iniziale: mancava `automation: !include automations.yaml` (e script, scene), quindi le automazioni create dall'interfaccia non partivano. Aggiunte in `assets/configuration.yaml`; `HaService` crea i tre file se mancano. Sul 12T le righe sono state aggiunte a mano.
- Termostato Plikc Neve Pro W spostato da Plikc Smart a Tuya Smart (reset: tasto casa 5 s fino a COFI, poi SET fino al WiFi lampeggiante): in HA arriva come `climate.termostato` con preset auto/holiday/manual.

**Aperto**
- Termostato Plikc Neve Pro: è un dispositivo Tuya; strada consigliata l'app Smart Life + integrazione Tuya di HA (wheel già nell'indice), in alternativa tuya-local.
- Lampadina LEDVANCE Smart+: Tuya chiuso; quelle certificate vanno via Matter, che su HAndroid arriva con la 0.8.

## 2026-11-19 · 0.6.0: backup fuori dal telefono, avviso, app più leggera, GitHub senza APK

**Risultato:** versione 0.6.0, rilasciata come solo codice: da qui su GitHub non c'è più l'APK pronto (piano in [roadmap.md](roadmap.md), "Modello"). Non ancora provata sul 12T.

**Fatto**
- **Backup automatici in una cartella** (spec 0010): ogni ora l'ultimo backup di HA va nella cartella scelta (Drive, rete, chiavetta), tenendo gli ultimi 7. **Ripristina un backup da file** porta un `.tar` tra i backup di HA.
- **Avviso se il server si ferma**: ping ogni 5 minuti a healthchecks.io (o simili) finché HA risponde.
- **App più leggera**: i `.py` nello zip sono vuoti quando c'è il loro `.pyc` (`unchecked-hash`); restano interi `handroid_boot.py` e `custom_components`. Sul telefono 304 MB invece di 403, `python.zip` 122 MB invece di 147.
- **Due versioni dell'app** (flavor `github` e `play`, `BuildConfig.PLAY`): i comandi Gradle diventano `assembleGithubDebug`, `testGithubDebugUnitTest`, `installGithubDebug`. Nella `play` non c'è "Cerca aggiornamenti"; nella `github` avvisa di un codice più nuovo da compilare.
- `rilascio.sh` crea tag e note senza APK; `installa-handroid.sh` installa l'APK compilato in locale.

**Provato**
- Test unitari: 46 su 46; build `github` e `play`.
- Con HA 2026.11.1 in un venv Linux, sorgenti svuotati come nello zip: stessi errori dell'avvio con sorgenti interi (40, tutti pacchetti assenti nel venv), nessuno in più.

**Ancora aperto**
- Prove sul 12T della 0.5.0 e della 0.6.0; il gate dei 7 giorni della 0.6.0 non è ancora passato.
- Copia su Drive in background: va provata, alcune app di archiviazione la interrompono (spec 0010, K1).

## 2026-11-18 · Pianificazione fino alla 1.0.0

- Nuova [roadmap.md](roadmap.md): 0.6.0 affidabile e al sicuro, 0.7.0 voce e hardware del telefono, 0.8.0 add-on nativi (Matter, go2rtc, Zigbee2MQTT), 0.9.0 pronto per il Play Store, 1.0.0 a pagamento su Play e gratis su GitHub. Ogni versione ha un gate sul telefono.
- Nome deciso: HAndroid (senza "Home Assistant" nel titolo né il suo logo). Modello deciso: abbonamento 2,99 €/mese su Play (HA non si ferma se scade), GitHub solo codice senza APK dalla 0.6.0. L'abbonamento paga il server degli aggiornamenti automatici (build a ogni release di HA, pubblicazione su Play). Rilasci 0.4.0 e 0.5.0 restano come archivio. Piano lavoro per lavoro in [piano-versioni.md](piano-versioni.md). Rischio principale: la policy di Play sul codice scaricato (pip e add-on).

## 2026-11-18 · 0.5.0: telecamere, Cloud, accesso remoto gratis, comandi dell'app

**Risultato:** versione 0.5.0. Riassunto per chi aggiorna (dettagli nelle due voci qui sotto):

- **Telecamere e stream:** FFmpeg 8.1 e av inclusi, con il comando `ffmpeg` per istantanee e integrazione ffmpeg.
- **Cloud di Nabu Casa:** grpcio incluso.
- **Da fuori casa senza costi:** Cloudflare Tunnel integrato (incolli il token nell'app, serve un dominio) oppure Tailscale con il pulsante dedicato. Guida: [accesso-remoto.md](accesso-remoto.md).
- **Comandi dell'app:** Riavvia; log da vedere e condividere senza PC; modalità di ripristino a mano; spazio occupato e pulizia della cache; ESPHome visibile in rete; azzeramento della configurazione con doppia conferma. Apri, Riavvia e Ferma anche nella notifica, più un riquadro nelle impostazioni rapide.
- **Plancia Telefono** con batteria, consumi, RAM, memoria e sensori; nuovi sensori di potenza, corrente, tensione, RAM e memoria.
- **Batteria:** scansione Bluetooth e salvataggi del database meno frequenti a schermo spento.
- APK 165 MB circa più cloudflared (circa 12 MB compressi).

Da provare sul 12T: consumo, telecamere, Cloud, tunnel, comandi nuovi.

## 2026-11-18 · Comandi dell'app e Cloudflare Tunnel

**Fatto**
- `MainActivity.kt` in sezioni: Home Assistant (con Riavvia), Da fuori casa, Problemi (log, modalità di ripristino), Manutenzione (spazio, cache), Avanzate (ESPHome in rete, azzeramento). Azioni nella notifica e riquadro `HaTile` nelle impostazioni rapide.
- `Tunnel.kt` (spec 0009): cloudflared compilato per Android (cgo, resolver di sistema) e avviato dal processo `:ha` con il token in `TUNNEL_TOKEN`. `handroid_boot.py` fa fidare HA del proxy su localhost solo con un token salvato.
- `Strumenti.kt`: log (logcat dell'app più coda di `home-assistant.log`), spazio, cache, azzeramento. `EspHomeLan`: l'opzione "lan" del server ESPHome passa da un file in `files/`.

**Provato**
- Test unitari: 44 su 44 (token di Cloudflare, coda dei log, formato delle dimensioni). Con HA 2026.11.1: formato dei proxy fidati uguale a quello dello schema http.
- Non provato: cloudflared non si può eseguire sul PC (binario Android arm64), né l'app sul telefono.

## 2026-11-18 · Batteria, telecamere, Cloud, accesso remoto, plancia Telefono

**Risultato:** codice e script pronti per la 0.5.0, non ancora provati sul 12T (telefono non collegato).

**Fatto**
- Batteria: a schermo spento la scansione BLE passa da LOW_LATENCY a BALANCED e i lotti a HA partono ogni secondo invece che ogni 100 ms (`ProxyBle.kt`). Il recorder salva ogni 30 s invece che ogni 5 (`handroid_boot.py` avvolge lo schema: cambiare il default del marker non basta, lo schema è già compilato).
- grpcio 1.83.1 compilato: `setup.py` tratta `android` come `linux`, senza `getservbyport_r` e con `-llog`. Sblocca il Cloud di Nabu Casa.
- FFmpeg 8.1.3 condivisa (`prepara-wsl.sh`, nomi senza versione con `--target-os=android`) in jniLibs, più `ffmpeg` come `libffmpeg.so` nel PATH di HA. av compilato contro di essa.
- Accesso remoto: pulsante **Usa da fuori casa** (scarica, apre o condivide Tailscale); l'indirizzo 100.x va in `url-remoto.txt` e diventa l'URL Internet di HA se è vuoto.
- Nuovi sensori: potenza, corrente, tensione della batteria, RAM e memoria libere. Plancia **Telefono** creata al primo avvio.
- APK più leggero: niente cartelle `tests` dei pacchetti, `.so` ripulite dai simboli (circa 24 MB in meno sul telefono, che compensano FFmpeg, grpcio e av: APK 165 MB, 403 MB una volta estratto).

**Provato**
- Test unitari: 39 su 39. Con HA 2026.11.1 in un venv Linux: commit_interval 30 di default (2 se scritto in configurazione), URL Internet impostato solo se vuoto, plancia caricata da HA e non duplicata.

**Ancora aperto**
- Prova sul 12T: consumo prima/dopo (`adb shell dumpsys batterystats`), import di grpcio e av, una telecamera RTSP, segno della corrente su MIUI.
- grpcio e av vanno pubblicati nell'indice online con `PUBBLICA=1 scripts/pubblica-indice.sh`.

## 2026-11-15 · 0.4.0: lampade FanLamp, integrazioni personalizzate, accesso remoto

**Risultato:** versione 0.4.0 con il trasmettitore BLE per ble_adv, le correzioni per le integrazioni personalizzate (Xiaomi Home funziona sul 12T) e il tutorial [accesso-remoto.md](accesso-remoto.md) per usare HA da fuori casa con Tailscale. Dettagli nella voce qui sotto.

## 2026-11-15 · Lampade FanLamp e integrazioni personalizzate

**Risultato:** il dispositivo ESPHome del telefono fa anche da trasmettitore per [ble_adv](https://github.com/NicoIIT/ha-ble-adv): le lampade FanLamp Pro si possono comandare dal Bluetooth del 12T, senza ESP32 (spec 0008). Xiaomi Home e ble_adv sono installate sul 12T con il nuovo `scripts/installa-integrazione.sh`.

**Fatto**
- `BleAdv.kt` e `TrasmettitoreBle.kt`: sensore `ble_adv_proxy_name`, azioni `setup_svc_v0`/`adv_svc_v1`, evento `esphome.ble_adv.raw_adv`. Il server ESPHome ora sa dichiarare azioni (messaggi 41/42) e mandare eventi a HA (35). Permesso `BLUETOOTH_ADVERTISE` chiesto dall'app.
- `pycryptodome` 4.4.0 compilato per Android e incluso nell'APK: ble_adv lo usa per l'AES di FanLamp. Nuova sintassi `pip:pacchetto` in `integrazioni-indice.txt` per i requisiti delle integrazioni personalizzate.
- `scripts/installa-integrazione.sh proprietario/repo`: come HACS, dal PC. Xiaomi Home non va nell'APK: la sua licenza vieta di usarla per sviluppare app.

**Provato sul 12T**
- Con aioesphomeapi sul telefono: sensore e azioni visti; `adv_svc_v1` trasmette (Android conferma l'annuncio avviato).
- pip installa i requisiti di Xiaomi Home e ble_adv; l'AES di pycryptodome dà il risultato atteso.
- Test unitari: 34 su 34.

**Corretto dopo la prima prova**
- HA non vedeva Xiaomi Home né ble_adv: la cartella `custom_components` inclusa nell'APK (in `site-packages`) nascondeva quella in `ha-config`. Nell'elenco restava solo "Xiaomi Home" di xiaomi_miio, che chiede la password. Ora `handroid_boot.py` copia l'integrazione handroid e toglie la copia dall'APK.
- Login di Xiaomi Home fallito su "token OAuth": Xiaomi Home crea un contesto SSL suo, e su Android OpenSSL non trova i certificati CA (`CERTIFICATE_VERIFY_FAILED` verso `de.ha.api.io.mi.com`). `handroid_boot.py` imposta `SSL_CERT_FILE` al file di certifi, in cima, prima di importare HA: aiohttp prepara il contesto SSL già all'import (al primo tentativo era dopo e non bastava). Verificato sul telefono con aiohttp.
- Un `handroid_boot.py` copiato a mano non vale finché non si cancella il suo `.pyc` (compilato `unchecked-hash`): annotato nella guida.

**Ancora aperto**
- Prova con la lampada FanLamp vera e abbinamento da ble_adv. Login Xiaomi in Xiaomi Home.
- pycryptodome non è ancora nell'indice online: va pubblicato con `PUBBLICA=1 scripts/pubblica-indice.sh` (è già nell'APK).
- Un annuncio con strutture diverse da UUID/service data/manufacturer data non si trasmette (Android non accetta byte grezzi).

## 2026-11-14 · 0.3.1: URL modificabili per l'accesso da remoto

**Risultato:** in Impostazioni → Sistema → Rete gli URL di HA erano bloccati ("configurazione salvata in configuration.yaml sotto la chiave homeassistant"). La causa era la sezione `homeassistant: name: HAndroid` del file iniziale: con quella HA rende di sola lettura tutta la configurazione generale. Tolta dal modello; `HaService` la toglie anche dai file esistenti. Sul 12T corretta a mano e verificata (HA riparte in 27 s).

**Da sapere:** il nome del sistema torna quello predefinito ("Home"): si cambia da Impostazioni → Sistema → Generale. Per l'accesso da fuori casa: Tailscale (guida, "Hardware del telefono"), finché il cloud di Nabu Casa non funziona.

## 2026-11-14 · M2, M3 e M4: hardware, add-on e rilascio pronti

**Risultato:** sul 12T HA scopre i dispositivi in rete (Chromecast, Xbox, il telefono stesso), vede sensori e torcia del telefono come dispositivo ESPHome, e gestisce il primo add-on (broker MQTT) collegato all'integrazione MQTT. L'APK di rilascio firmato si costruisce con `scripts/rilascio.sh`; non è ancora pubblicato.

**Fatto**
- M2: dispositivo ESPHome, proxy Bluetooth e ponte USB della sessione notturna (tag `archivio/notte-2026-11-12`), portati e collegati a `HaService`; permessi Bluetooth chiesti dall'app.
- `configuration.yaml` iniziale = `default_config` senza cloud, dhcp, stream e go2rtc: con `default_config` intero HA non caricava nemmeno zeroconf, Bluetooth e USB, ed è il motivo principale per cui "aggiungere dispositivi" non funzionava. Quello della M0 viene sostituito da solo.
- `handroid_boot.py`: un requisito mancante di una after_dependency non blocca più l'integrazione (mobile_app partiva solo con cloud).
- `dipendenze-android.py` applica `package_constraints.txt` di HA: prima i wheel avevano versioni diverse da quelle che HA installa (`cffi` 2.1.1 contro 2.0.0) e pip provava a compilare sul telefono. Compilati cffi 2.0.0, pydantic-core, psutil, miniaudio e altri; indice online a 180 pacchetti.
- M3: gestore add-on (processi `:addon1..3`, API su `:8099`), integrazione "Add-on HAndroid", repository ufficiale su https://mattemn97.github.io/HAndroid/addons, spec 0006 e `docs/addon/README.md` aggiornati al formato vero.
- M4: firma dei rilasci (chiave in `%USERPROFILE%\.handroid`), `scripts/rilascio.sh`, `scripts/installa-handroid.sh` (con `pm install`, che funziona su MIUI senza SIM), spec 0007, `docs/integrazioni-testate.md`.
- L'app riavvia HA quando la apri se l'avvio automatico è attivo: MIUI non sempre consegna `MY_PACKAGE_REPLACED`.
- `pubblica-indice.sh` fa commit normali su `gh-pages` (niente push forzati).

**Provato sul 12T**
- ESPHome: aggiunto da HA (anche trovato da zeroconf), 9 entità con valori veri, torcia accesa e spenta da HA, pulsante di riavvio (16 s).
- Add-on MQTT: installato e avviato dall'API, pubblicazione/iscrizione e retained dal PC, acceso e spento dall'interruttore in HA, integrazione MQTT di HA collegata con discovery funzionante.
- Riavvio dopo l'aggiornamento aprendo l'app: HA pronto in 51 s.
- Test unitari: 29 su 29 (protocollo ESPHome, Bluetooth, add-on, manutenzione).

**Ancora aperto**
- Proxy Bluetooth: serve il permesso "Dispositivi nelle vicinanze" (MIUI non lo fa dare da adb) e un sensore BLE per provarlo.
- Ponte USB: nessuna chiavetta Zigbee per la prova.
- Rilascio pubblicato: [v0.3.0-m3](https://github.com/Mattemn97/HAndroid/releases/tag/v0.3.0-m3), segnato come ultimo (prima lo era ancora il vecchio v0.1.2). L'APK firmato non aggiorna quello di debug installato: va fatto un backup e disinstallato.
- Rinviati (motivi in `android-rinviati.txt`): grpcio (cloud), av (telecamere), lxml, scipy, pandas, awscrt, isal, evdev, ijson, faust-cchardet.
- Utente di prova `handroid-test` creato in HA per le prove dal PC: da togliere (Impostazioni → Persone → Utenti).

## 2026-11-13 · M1: prove sul 12T e indice dei wheel online

**Risultato:** sul Xiaomi 12T HA riparte da solo dopo un `kill -9` (120 s) e dopo il riavvio del telefono (63 s). L'indice dei wheel Android è online su https://mattemn97.github.io/HAndroid/, con la pagina del progetto nello stesso tema di mattemn97.github.io, ed è nell'elenco dei progetti del sito.

**Scoperto e corretto**
- Un processo `:ha` ucciso di colpo restava fermo: il supervisor muore con lui e MIUI ignora `START_STICKY`. Ora il watchdog tiene una sveglia 2 minuti avanti, e il file `in-corso` conta queste morti come crash.
- `stato.txt` passava da "Home Assistant pronto" a "update pronto" (integrazioni caricate dopo l'avvio), e il watchdog non partiva. Dopo "pronto" lo stato non cambia più.
- Aggiungere OpenAI falliva: `pydantic-core` (Rust) non aveva un wheel Android e pip non può compilarlo sul telefono. `dipendenze-android.py ... tutte` calcola i pacchetti di tutte le integrazioni (`docs/dipendenze-tutte.md`: 59 nativi, 130 solo sorgente); si compilano in WSL e si pubblicano con `scripts/pubblica-indice.sh`.
- Un pacchetto nativo mancante ora appare come notifica in HA ("HAndroid: pacchetto mancante").
- `compila-wheel-android.sh` segnava come falliti i wheel puri creati da `pip wheel`; psutil si compila trattando Android come Linux.
- APK di 312 MB dopo un nuovo `python.zip`: resti della build incrementale, si risolve cancellando `app/build/intermediates/apk`.

**Ancora aperto**
- Da provare a mano sul telefono (MIUI senza SIM blocca `adb shell input`): "Ferma" nell'app e "Riavvia" in HA.
- Gate della M1: 7 giorni di fila senza interventi.
- scipy e pandas probabilmente non si compilano (servono BLAS/Fortran); ffmpeg per le telecamere manca.

## 2026-11-13 · M0: Home Assistant risponde sull'emulatore

**Risultato:** sull'emulatore Android 15 (x86_64 con traduzione arm64) HA 2026.11.1 parte dentro l'APK e serve la pagina di configurazione iniziale su `:8123` (HTTP 200, file dell'interfaccia compresi). Manca la prova sul Xiaomi 12T da un altro telefono, che è il gate vero della M0.

**Corretto per arrivarci**
- cryptography: la parte Rust non era collegata a libpython (`cannot locate symbol PyLong_Type`) → `RUSTFLAGS` in `compila-wheel-android.sh`.
- pynacl: libsodium compilata a parte; cibuildwheel riscrive `CFLAGS`/`LDFLAGS`, quindi header via `CPATH` e librerie statiche copiate nel sysroot dell'NDK.
- pillow: serve già all'avvio (auth → onboarding → person → image_upload). Compilato con PNG, JPEG spento.
- Python non vedeva site-packages: le variabili impostate da Kotlin con `Os.setenv` non arrivano a `getenv` nel codice C. Il percorso ora è un argomento JNI.
- HA rifiuta di partire fuori da venv/container: `validate_environment` saltata in `handroid_boot.py`.
- L'interfaccia mancava (404): con `--skip-pip` le librerie delle integrazioni non si installano. Nuovo `scripts/integrazioni-base.txt`; `dipendenze-android.py` legge i loro manifest.
- Avvio da adb per i test: `am start -n it.handroid/.MainActivity --ez avvia true`.

**Ancora aperto**
- Integrazioni che non partono: ffmpeg/tts (manca ha-ffmpeg e il binario ffmpeg), camera/stream (numpy), analytics (aiohasupervisor), hardware (psutil), cloud (grpcio, numpy).
- APK di debug da 348 MB: `python.zip` (219 MB) non è compresso dentro l'APK. Da ridurre (bytecode, togliere test e file inutili).
- JPEG in pillow (serve libjpeg per Android).

## 2026-11-13 · M0 avviata

**Fatto**
- Progetto Android (Kotlin + JNI): servizio in primo piano nel processo `:ha` che estrae Python e avvia Home Assistant. Specifica: [0001-fattibilita](specs/0001-fattibilita.md).
- Script: analisi delle dipendenze, preparazione di WSL, compilazione dei wheel Android, impacchettamento di Python + HA.
- Ambiente di sviluppo: JDK 17, Android SDK (platform 35, build-tools 35, NDK 27.3.13750724, CMake 3.22.1) su Windows; Ubuntu 24.04 in WSL con NDK, Python 3.14, cibuildwheel e Rust.
- L'APK compila (`assembleDebug`), per ora senza `python.zip`.
- Guida per sviluppatori ([guida-sviluppo.md](guida-sviluppo.md)) e bozza degli add-on ([addon/README.md](addon/README.md)).

**Scoperto**
- CPython 3.14.10 ufficiale per Android è su python.org e richiede l'NDK 27.3.13750724.
- Home Assistant 2026.11.1 ha 101 dipendenze: 78 si installano già, 22 vanno compilate (vedi [dipendenze-android.md](dipendenze-android.md)).
- I wheel Android già su PyPI non sempre valgono: lru-dict esiste solo per cp313.
- `PyConfig.use_system_logger` non esiste su Android: il redirect a logcat è automatico.

**Compilazione dei wheel (WSL)**
- Compilati: annotatedyaml, audioop-lts, bcrypt, bluetooth-data-tools, cffi, ciso8601, fnv-hash-fast, greenlet, habluetooth, lru-dict, orjson, regex, ulid-transform, zeroconf. pyyaml senza estensione C.
- cffi richiedeva libffi: si usa quella statica di BeeWare (`~/android-deps`, scaricata da `prepara-wsl.sh`).
- Rinviati (`scripts/android-rinviati.txt`): pillow, psutil, uv.
- Da rifare: cryptography, pynacl, pycares, grpcio. Il giro è stato interrotto da Claude Code per memoria scarsa (emulatore e compilazione insieme).
- Emulatore `handroid` (API 35 x86_64, con traduzione arm64) creato per provare l'APK senza telefono.

**Aperto**
- Prima prova sul Xiaomi 12T (gate della M0).
- uv a runtime: HA parte con `--skip-pip`.

## 2026-11-13 · Onboarding bloccato all'ultimo passo

- L'interfaccia restava in caricamento su "Aiutaci ad aiutarti": l'onboarding crea met, radio_browser e google_translate, e la lista dei servizi falliva perché tts non trovava `mutagen`.
- Aggiunte a `scripts/integrazioni-base.txt`: tts, assist_satellite, met, radio_browser, google_translate. Nuovi pacchetti nativi compilati: pymicro-vad, pyspeex-noise.
- `compila-wheel-android.sh` compila anche la sezione "Solo sorgente" della tabella.

## 2026-11-13 · Build più veloce e APK più leggero

- `prepara-python-android.sh` lavora sul disco di WSL (`~/.cache/handroid`) e salta tutto se nulla è cambiato.
- Lo zip tiene solo italiano e inglese e toglie frontend_es5, mappe e copie compresse.

## 2026-11-13 · Prima prova sul 12T

- L'APK si installa (copiandolo nel telefono: MIUI blocca l'installazione via USB senza SIM) e HA risponde dal PC sulla rete di casa.
- Onboarding ancora fermo su "Aiutaci ad aiutarti": il controllo dei servizi importa camera → stream → numpy. Aggiunto `stream:numpy` alle integrazioni di base (nuova sintassi `dominio:pacchetto`).
- HA non risolveva i nomi (Android non ha resolv.conf): DNS della rete passati ad aiodns da `handroid_boot.py`.
- La schermata dell'app mostra l'avanzamento dell'avvio e se l'interfaccia risponde.
- numpy 2.3.2 compilato per Android senza BLAS (`scripts/android-numpy.cross` per il formato dei long double). Aggiunti camera (pyturbojpeg, puro) e `hassio:aiohasupervisor` per analytics.
- `Os.setenv` non arriva a Python: HOME, TMPDIR, stato e DNS ora passano da `--config` e da file in `files/`.
- Sull'emulatore, da dati puliti, l'onboarding via API arriva in fondo (`get_services` e `analytics` rispondono) in circa 2 minuti dal primo avvio.

## 2026-11-13 · M0 chiusa

- Gate superato: sul Xiaomi 12T l'onboarding arriva in fondo e l'interfaccia si apre dal PC sulla rete di casa.
- Limite noto, primo lavoro della M1: le integrazioni con requisiti propri non si aggiungono (HA parte con `--skip-pip`).
