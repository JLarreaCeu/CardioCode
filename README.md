# CardioCode

Telemedicine prototype for the remote monitoring of patients with atrial fibrillation (AF). Java client-server application: the patient records ECG and EMG with a BITalino and reports symptoms, the hospital server stores everything, and the doctor reviews the recordings and adds notes.

This is an educational prototype for the Telemedicine course. It is not meant for clinical diagnosis or real patient management.

## What it does

**Patient app**
- Sign up (choosing a doctor) and log in.
- Record ECG (channel A2) and EMG (channel A1) with the BITalino at 1000 Hz. The recording stops after 30 s or when the patient presses Stop.
- Fill in the symptom form after every recording (mandatory, linked to that recording).
- See their own history.

**Doctor app**
- See their patients, their symptom reports and all their recordings.
- View the signal of each recording (scale in mV).
- Add notes to a report (with date and time) without changing the measurements.
- Edit the personal data of their patients.

**Hospital server**
- Serves several patients and doctors at the same time (one thread per client).
- Stores users, patients, reports and recordings in SQLite, and the samples of each recording in a text file.
- Admin console: see connected clients, register doctors and shut down the server (password protected).

## Requirements

| | |
|---|---|
| Java | JDK 21 or newer (we use Java 25) |
| Maven | 3.9 or newer (or the Maven included in IntelliJ) |
| Operating systems | Windows 10/11, macOS (Intel and Apple Silicon), Linux x64 |
| Libraries | JavaFX 21.0.2, sqlite-jdbc 3.46.1.3, BlueCove 2.1.1, JUnit 5 (Maven downloads them) |
| Hardware | BITalino paired by Bluetooth with the patient's computer |

**BITalino configuration**
- EMG sensor on channel **A1**, ECG sensor on channel **A2**.
- Sampling rate: 1000 Hz. Values are raw ADC (0 to 1023); the conversion to mV is done in `BitalinoRecorder`.
- Pair the BITalino with the computer first, then type its MAC address in the recording screen of the patient app.
- If the MAC field is left empty, the app runs in **test mode** and generates a simulated signal (useful to test without the device).
- We tested the BITalino connection on Windows. On macOS we could not get the Bluetooth connection to work, so on a Mac use test mode.

## Build

```bash
mvn clean package
```

This creates two runnable JARs in `target/` with their dependencies included:

| JAR | Application | Main class |
|---|---|---|
| `CardioCode-server.jar` | Hospital server | `server.HospitalServer` |
| `CardioCode-client.jar` | Patient and doctor app | `gui.GUI` |

The client JAR includes the JavaFX native libraries of the system where it is built. To build it for another system:

```bash
mvn clean package -Djavafx.platform=win           # Windows
mvn clean package -Djavafx.platform=mac           # macOS Intel
mvn clean package -Djavafx.platform=mac-aarch64   # macOS Apple Silicon
mvn clean package -Djavafx.platform=linux         # Linux
```

## Run

### 1. Server

```bash
java -jar target/CardioCode-server.jar
```

1. The first time, it asks you to create the **admin password** (at least 4 characters, typed twice). Only its hash (PBKDF2) is stored, in `db/admin.key`. The password is never in the code or in plain text.
2. Type `OPEN` and then `CONFIRM` to start the server.
3. If another CardioCode server is already running on the network, this one does not start.
4. The admin menu appears:
   - `1` Show connected clients
   - `2` Register doctor (asks for the admin password). The email is created automatically from the name and surname, for example `jorge.larrea@doctor.com`.
   - `3` Shut down server (asks for the admin password, shows how many clients are connected, then type `SHUTDOWN` and `CONFIRM`).

Doctor accounts can only be created from this menu. Nobody can sign up as a doctor from the app.

### 2. Client (patient or doctor)

```bash
java -jar target/CardioCode-client.jar
```

The same app is used by patients and doctors: after the login it opens the patient or the doctor screens depending on the account.

### From Maven, without building the JARs

```bash
mvn compile exec:java   # server
mvn javafx:run          # client
```

With Java 24 or newer you may see `WARNING: A restricted method ... has been called`. It is harmless. To hide it, add `--enable-native-access=ALL-UNNAMED` before `-jar`.

## Configuration

Everything can be changed without touching the code. The file `config.properties` is read from the folder where the app is launched:

```properties
#server.host=
server.port=6767
```

| Parameter | Default | Meaning |
|---|---|---|
| `server.host` | empty | IP of the server. If it is empty, the client finds the server on the local network by itself (UDP broadcast on port 6768). If nobody answers in 1.5 s, it uses `localhost`. |
| `server.port` | 6767 | TCP port of the server. |

Ports used: **6767/TCP** (commands and data) and **6768/UDP** (server discovery). If the client cannot find the server, check that the firewall allows these ports, or write the server IP in `server.host`.

Files created by the server in the folder where it is launched:

| Path | Content |
|---|---|
| `db/cardiocode.db` | SQLite database (users, patients, doctors, symptom reports, recordings) |
| `db/admin.key` | Hash of the admin password |
| `recordings/` | One file per recording: `P<patientId>_S<sessionId>_<Name>_<Surname>_<yyyy-MM-dd_HH-mm-ss>.txt`, with a metadata header (lines starting with `#`) and one line per sample: `time_s,EMG_adc,ECG_adc` |

The data stays there after restarting the server.

## First use

1. Start the server and register at least one doctor (option `2`).
2. Open the client and sign up as a patient, choosing that doctor.
3. Log in as the patient, record (with the BITalino or in test mode) and fill in the symptom form.
4. Log in as the doctor to see the patient, the report and the signal.

## Tests

```bash
mvn test
```

Tests are in `src/test/java`: server and sockets (`HospitalServerTest`, `SocketTest`, `ClientTest`), recording files (`RecordingFileWriterTest`), recording session (`RecordingSessionTest`) and BITalino (`BitalinoTest`).

## Project structure

```
src/main/java
  commonInfo/   classes shared by client and server (Commands, User, Patient, Doctor,
                SymptomReport, Recording, PatientHistory, SocketConnection, Config, ServerFinder)
  server/       HospitalServer, ClientHandler, AdminConsole, DiscoveryResponder,
                RecordingFileWriter, PasswordHasher, db/ (SQLite managers)
  patient/      PatientClient, BitalinoRecorder, RecordingSession
  doctor/       DoctorClient
  gui/          JavaFX screens (GUI, PatientGUI, DoctorGUI, PingThread)
  bitalino/     BITalino Java SDK
```

## Known limitations

- The connection is not encrypted (no TLS). Passwords travel in clear over the network, although the server only stores their hash.
- Client and server communicate with Java serialization, so both have to be Java and use the same `commonInfo` classes.
- The BITalino connection only worked for us on Windows.
