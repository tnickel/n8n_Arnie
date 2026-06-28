# 📅 Arnie Booking System

Das **Arnie Booking System** ist eine schlüsselfertige, hochprofessionelle Buchungs- und Administrationslösung. Es kombiniert ein elegantes Java Spring Boot Web-Portal (mit Vaadin-UI im Metallic-Look) für Administratoren mit einem intelligenten Telegram-Chatbot in n8n für Endkunden.

---

## 🏗️ System-Architektur

Das System besteht aus zwei Hauptelementen, die über Google Calendar synchronisiert werden:

```
                  ┌────────────────────────────────────────┐
                  │          Endkunde (Telegram)           │
                  └───────────────────┬────────────────────┘
                                      │ (Chat)
                                      ▼
                  ┌────────────────────────────────────────┐
                  │       n8n AI Agent Chatbot             │
                  └───────────────────┬────────────────────┘
                                      │
                                      ▼ (Live Sync)
┌────────────────────────────────────────────────────────────────────────┐
│                          Google Calendar API                           │
└─────────────────────────────────────┬──────────────────────────────────┘
                                      │
                                      ▼ (Live Sync & Conflict Checks)
                  ┌────────────────────────────────────────┐
                  │    Spring Boot Backend (Vaadin UI)     │
                  └───────────────────┬────────────────────┘
                                      │
                                      ▼ (Persistenz)
                  ┌────────────────────────────────────────┐
                  │      H2-Datenbank (bookingdb)          │
                  └────────────────────────────────────────┘
```

---

## 📂 Dokumentationsverzeichnis

Detaillierte Anleitungen für die einzelnen Systembereiche findest du in den folgenden Dokumenten:

*   **[Spring Boot Backend & Vaadin-Framework](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/doc/springboot_framework.md)**:
    Erklärt die Java-Architektur, das H2-Datenbankschema, das Vaadin Web-Interface und die Konfiguration über `credentials.properties`.
*   **[n8n Chatbot & Kalender-Workflows](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/doc/n8n_documentation.md)**:
    Dokumentiert das Verhalten des KI-Agenten, die JSON-Workflow-Dateien und das Google Calendar Subworkflow Tool.
*   **[Contabo Server Hosting & PM2](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/doc/server_info.md)**:
    Enthält alle Befehle und Pfade zur Verwaltung der n8n-Instanz auf dem Live-Server.

---

## ✨ Features des Admin-Portals

*   **Premium Designer UI**: Dunkler, gebürsteter Carbon-Stahl-Hintergrund, neomorphe Karten und transluzente Glaselemente.
*   **Live-Status-LEDs**: Echtzeit-Überwachung der Verbindungen zu Google und Telegram auf dem Dashboard.
*   **Wochen-Belegungsraster**: Machined-Metal Kacheln in Anodized Green (Frei) und Titan-Blau (Belegt) mit maximaler Lesbarkeit und kontrastreichen 2px-Rändern.
*   **Interaktives Verschieben & Stornieren**: Bequemes Ändern von Buchungen direkt aus der Wochenansicht mit integrierten Live-Konfliktprüfungen.
*   **Automatische Benachrichtigungen**: Automatisierte Benachrichtigung des Kunden über Telegram bei manuellen Änderungen durch den Administrator.

---

## ⚡ Schnellstart (Lokal)

### 1. Geheimschlüssel anlegen
Erstelle im Verzeichnis `arnie-booking-service/` die Datei `credentials.properties` (diese Datei wird von Git ignoriert) und fülle deine Schlüssel ein:
```properties
TELEGRAM_BOT_TOKEN=dein-telegram-bot-token
GOOGLE_CALENDAR_CLIENT_ID=dein-google-client-id
GOOGLE_CALENDAR_CLIENT_SECRET=dein-google-client-secret
GOOGLE_CALENDAR_REFRESH_TOKEN=dein-google-refresh-token
GOOGLE_CALENDAR_ID=dein-google-kalender-id
OPENROUTER_API_KEY=dein-openrouter-api-key
```

### 2. Anwendung starten
*   **Windows**: Doppelklicke auf die [start.bat](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/start.bat) im Stammverzeichnis. Sie validiert Java 21 und startet den Maven-Server.
*   **Andere Systeme**: Öffne ein Terminal im Stammverzeichnis und gib Folgendes ein:
    ```bash
    cd arnie-booking-service
    mvn spring-boot:run
    ```

### 3. Portal öffnen
Öffne **[http://localhost:8080](http://localhost:8080)** im Webbrowser.
*   Die Terminübersicht befindet sich unter: **[http://localhost:8080/calendar](http://localhost:8080/calendar)**
*   Das Admin-Dashboard befindet sich unter: **[http://localhost:8080/dashboard](http://localhost:8080/dashboard)**
