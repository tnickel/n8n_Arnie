# Arnie Booking Service – Spring Boot & Vaadin Framework Dokumentation

Der **Arnie Booking Service** ist das zentrale Admin- und Verwaltungsportal des Buchungssystems. Es bietet ein hochmodernes, ansprechendes Web-Interface zur Terminübersicht, Statistikauswertung und manuellen Modifikation von Buchungen (z. B. Verschieben und Stornieren).

---

## 🛠️ Technologie-Stack & Architektur

Das Backend basiert auf einem modernen Java-Stack mit nahtloser Integration von Client und Server über das Vaadin Flow Framework:

*   **Java Version:** 21 (LTS)
*   **Framework:** Spring Boot 3.3.0
*   **UI-Framework:** Vaadin Flow 24.3.12 (Komponentenbasiertes Web-Framework ohne manuelle REST-Endpunkte)
*   **Datenbank:** H2-Datenbank (Dateibasierte Persistenz unter `./data/bookingdb`)
*   **Schnittstellen:**
    *   **Google Calendar API v3** (für Live-Terminsynchronisation)
    *   **Telegram Bots API** (zum Senden von Bestätigungen und Verarbeiten von Chatbot-Eingaben)
    *   **OpenRouter API** (für KI-gestützte Unterhaltungen)

---

## 📂 Code-Architektur & Komponenten

Die Java-Klassen befinden sich im Paket `de.tnickel.arnie.booking`.

### 1. Datenmodell & Persistenz (`model` / `repository`)
*   **`Appointment.java` (JPA Entity)**:
    Repräsentiert eine Buchung in der H2-Datenbank.
    *   `id` (Long, auto-increment)
    *   `customerName` (String, Name des Kunden)
    *   `appointmentDate` (LocalDate, Datum des Termins)
    *   `appointmentTime` (LocalTime, Uhrzeit des Termins)
    *   `telegramChatId` (Long, ID des Telegram-Chats für Benachrichtigungen)
    *   `googleEventId` (String, ID des synchronisierten Google-Calendar Events)
    *   `status` (String, `CONFIRMED` oder `CANCELLED`)
    *   `createdAt` (LocalDateTime, Erstellungs-Zeitstempel)
*   **`AppointmentRepository.java`**:
    Spring Data Interface zur Datenbankinteraktion. Enthält Query-Methoden wie `findByAppointmentDate` und `findByCustomerNameContainingIgnoreCase`.

### 2. Services (`service`)
*   **`GoogleCalendarService.java`**:
    *   Initialisiert den Google API Client über OAuth2-Zugangsdaten (`clientId`, `clientSecret`, `refreshToken`).
    *   Bietet Methoden zum Abrufen von Belegungen (`getEventsForDateRange`), Erstellen von Terminen (`createEvent`) sowie Verschieben (`patchEvent`) und Löschen (`deleteEvent`).
    *   Führt Statusprüfungen durch, um die Google-Verbindungs-LED auf dem Dashboard zu steuern.
*   **`TelegramBotService.java`**:
    *   Implementiert das Telegram-Bot Protokoll (Long Polling).
    *   Sendet automatisierte Statusupdates (z. B. Bestätigungsnachrichten nach einer Terminbuchung oder Stornierungsbelege an die Telegram-Chat-ID des Nutzers).
*   **`OpenRouterService.java`**:
    *   Schnittstelle zur OpenRouter API zur Token-basierten Generierung von KI-Antworten.

### 3. Web UI Ansichten (`views`)
*   **`MainLayout.java`**:
    *   Definiert das Navigationsmenü, die Seitenleiste (Drawer) und den Header.
    *   **Custom CSS Injection**: Injiziert das gesamte Design-System (Metallic Look, transluzenter Glassmorphismus, neomorphe Karten-Schatten und Kontraste).
    *   Bietet den Schalter für das Farbschema (Hell/Dunkel).
*   **`DashboardView.java` (Einstiegsseite)**:
    *   Zeigt den Live-Verbindungsstatus (Google API & Telegram) über leuchtende grüne/rote LEDs an.
    *   Präsentiert Tagesstatistiken (Belegung, Stornoquote, Spitzenzeiten) als 3D-Aluminium-Karten mit Hover-Glow-Effekten.
    *   Listet die anstehenden Termine für den heutigen Tag in einer übersichtlichen Tabelle auf.
*   **`CalendarView.java` (Terminkalender)**:
    *   Kernansicht mit Tag-, Woche-, Monat- und Listenansicht.
    *   **Wochenraster (Grid)**: Zeigt Montag bis Freitag (09:00 bis 17:00 Uhr). Freie Termine werden als grün-umrahmte Metallplatten, belegte Termine als titanblaue, geprägte Metallblöcke dargestellt.
    *   **Verschiebe-Dialog (`RescheduleDialog`)**: Ermöglicht das Ändern von Terminen per Drag/Drop oder Auswahldialog. Prüft im Hintergrund live über den `GoogleCalendarService`, ob der neue Wunschtermin frei ist, bevor das Event verschoben wird.
    *   **Stornierungs-Dialog**: Löscht den Google-Kalendereintrag, setzt den DB-Status auf `CANCELLED` und benachrichtigt den Kunden automatisch per Telegram Bot.

---

## ⚙️ Konfiguration

Die Konfiguration ist in zwei Stufen unterteilt:

### 1. `application.properties` (Standard-Konfiguration)
Definiert Standardwerte und verweist auf Systemumgebungsvariablen oder die lokale Datei `credentials.properties`.
```properties
spring.config.import=optional:file:credentials.properties
telegram.bot.username=${TELEGRAM_BOT_USERNAME:ArnieBot}
google.calendar.client-id=${GOOGLE_CALENDAR_CLIENT_ID:}
...
```

### 2. `credentials.properties` (Lokale Geheimnisse)
Diese Datei wird **nicht** in Git eingecheckt. Sie liegt im Verzeichnis `arnie-booking-service/` und enthält die privaten API-Keys:
```properties
TELEGRAM_BOT_TOKEN=dein-telegram-bot-token
GOOGLE_CALENDAR_CLIENT_ID=dein-google-client-id
GOOGLE_CALENDAR_CLIENT_SECRET=dein-google-client-secret
GOOGLE_CALENDAR_REFRESH_TOKEN=dein-google-refresh-token
GOOGLE_CALENDAR_ID=dein-kalender-id@group.calendar.google.com
OPENROUTER_API_KEY=dein-openrouter-api-key
```

---

## 🚀 Starten der Anwendung

### Voraussetzungen
*   **Java SDK 21** oder höher.
*   **Apache Maven 3** (wird über den Spring Boot Wrapper mitgeliefert).

### Option A: Über die start.bat (Windows)
Führe die Datei [start.bat](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/start.bat) im Stammverzeichnis aus. Sie prüft automatisch, ob Java/Maven installiert sind und startet den Webserver auf Port `8080`.

### Option B: Über die Kommandozeile
Wechsle in das Projektverzeichnis und starte Spring Boot über Maven:
```powershell
cd arnie-booking-service
mvn spring-boot:run
```
Öffne anschließend **http://localhost:8080** im Browser.
