# 📅 Arnie Booking System

Das **Arnie Booking System** ist eine schlüsselfertige, hochprofessionelle Buchungs- und Administrationslösung für kundenorientierte Betriebe (wie Zahnarztpraxen, Schornsteinfeger oder Holzlieferanten). Es wurde entwickelt, um traditionelle, zeitaufwendige Terminabsprachen zu revolutionieren, indem es Kunden ermöglicht, Termine direkt über einen intelligenten Telegram-Chatbot zu buchen und zu verwalten.

Das Projekt demonstriert zwei grundlegend unterschiedliche Entwicklungsansätze zur Lösung derselben Aufgabe:
1. **Projekt 1 (n8n-Workflow)**: Ein No-Code/Low-Code-Ansatz unter Verwendung der n8n-Workflow-Engine mit einem integrierten KI-Agenten.
2. **Projekt 2 (Java Spring Boot Server & Vaadin UI)**: Ein nativer Web-Server-Ansatz, der eine hocheffiziente Buchungslogik mit einem komfortablen Administrationsportal im Metallic-Look kombiniert.

---

## 🏗️ System-Architektur

Das System synchronisiert alle Daten in Echtzeit über die Google Calendar API. Dadurch können beide Ansätze parallel betrieben werden oder aufeinander aufbauen.

```
                  ┌────────────────────────────────────────┐
                  │          Endkunde (Telegram)           │
                  └───────────────────┬────────────────────┘
                                      │ (Chat-Interface)
                                      ▼
                  ┌────────────────────────────────────────┐
                  │      n8n AI Agent / Telegram Bot       │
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
                                      ▼ (Datenbank-Persistenz)
                  ┌────────────────────────────────────────┐
                  │      H2-Datenbank (bookingdb)          │
                  └────────────────────────────────────────┘
```

---

## 📂 Dokumentationsverzeichnis

Detaillierte Anleitungen für die einzelnen Systembereiche findest du in den folgenden Dokumenten im `doc/`-Ordner:

*   **[Spring Boot Backend & Vaadin-Framework](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/doc/springboot_framework.md)**:
    Erklärt die Java-Architektur, das JPA-Datenmodellschnittstelle, das H2-Datenbankschema, das Vaadin Web-Interface und die Konfiguration über `credentials.properties`.
*   **[n8n Chatbot & Kalender-Workflows](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/doc/n8n_documentation.md)**:
    Dokumentiert das Verhalten des KI-Agenten, die JSON-Workflow-Dateien und das Google Calendar Subworkflow Tool.
*   **[Contabo Server Hosting & PM2](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/doc/server_info.md)**:
    Enthält alle Befehle und Pfade zur Verwaltung der n8n-Instanz auf dem Live-Server.

---

## 🆚 n8n vs. Java Spring Boot (Vergleich der Ansätze)

Ein wesentlicher Erkenntnisgewinn dieses Demoprojekts liegt im direkten Vergleich des Entwicklungsaufwands, der Flexibilität und des Komforts der beiden Implementierungsmethoden:

| Kriterium | Projekt 1: n8n Workflow | Projekt 2: Java Spring Boot Server |
| :--- | :--- | :--- |
| **Entwicklungszeit** | ca. **3 Stunden** | ca. **15 Minuten** (Logik) + **30 Minuten** (UI) |
| **Technologie-Stack** | n8n Advanced AI, Langchain, JSON-Workflows | Java 21, Spring Boot, Vaadin Flow, JPA, H2 |
| **Administrations-Komfort** | Gering (Termine müssen direkt in Google Calendar eingesehen werden) | Hoch (Eigenes Dashboard, Wochen- und Monatsraster, Verschiebe-/Stornodialoge) |
| **Benachrichtigungen** | Eingeschränkt (nur im Rahmen des Chatbots) | Automatisch (z. B. sofortige Telegram-Nachricht bei Administrator-Stornierung) |
| **Ressourcenverbrauch** | Mittel (n8n-Server & Docker/PM2 Overhead) | Extrem gering (effiziente Java-VM) |
| **Erweiterbarkeit** | Komplex (große JSON-Workflow-Diagramme werden schnell unübersichtlich) | Unbegrenzt (saubere objektorientierte Code-Struktur, einfache Anbindung weiterer APIs) |

### Erkenntnis aus der Entwicklung:
*   Die **n8n-Konstruktion** dauerte rund **3 Stunden**. Die optische Programmierung im Web-Interface erfordert viel Klickarbeit, das Debugging verschachtelter JSON-Datenströme ist mühsam und die Integration von Advanced-AI-Komponenten stößt bei komplexeren Kontrollflüssen an visuelle und funktionale Grenzen.
*   Die **Spring Boot-Lösung** stand dank KI-gestützter Programmierung nach nur **15 Minuten**. Die restlichen **30 Minuten** wurden für das visuelle Finetuning des Vaadin-Frontends verwendet (Metallic-Look, Glassmorphismus, LED-Verbindungsanzeigen). Trotz der Kürze der Zeit bietet diese Lösung eine native Datenbank-Persistenz, automatische Benachrichtigungskanäle bei Administrationsänderungen und eine wesentlich stabilere Fehlerbehandlung.

---

## ✨ Features des Admin-Portals (Spring Boot)

*   **Premium Metallic-Look UI**: Ein dunkler, gebürsteter Carbon-Stahl-Hintergrund, neomorphe Karten mit weichem Glühen und transluzente Glaselemente sorgen für ein absolut erstklassiges Nutzererlebnis.
*   **Live-Status-LEDs**: Echtzeit-Visualisierung der API-Verbindung zur Google Calendar API sowie der Telegram Bot API.
*   **Interaktives Belegungsraster**: Detailgetreue Wochenübersicht (Montag bis Freitag, 09:00 bis 17:00 Uhr). Freie Termine glänzen in gebürstetem Grün, belegte Termine erscheinen als titanblaue Blöcke mit Name des Kunden und Chat-ID.
*   **Drag-&-Drop / Reschedule-Dialog**: Bequemes Ändern von Terminen per Klick mit integrierter Live-Konfliktprüfung gegen den Google-Kalender.
*   **Automatische Kundenbenachrichtigung**: Storniert oder verschiebt der Administrator einen Termin im Web-Interface, sendet der integrierte TelegramBotService sofort eine personalisierte Benachrichtigung an den Kunden.

---

## 🔮 Zukunfts-Ausblick & Anwendungsmöglichkeiten

Dank der modernen Architektur und der flexiblen Datenbankschnittstellen lässt sich das Arnie Booking System im Handumdrehen für verschiedene Branchen anpassen und erweitern:

1.  **Zahnarztpraxis**:
    *   Patienten fragen den Bot nach freien Vorsorgeterminen.
    *   Automatische Synchronisation mit dem Praxis-Kalender.
    *   Erinnerungsfunktion 24 Stunden vor dem Termin über Telegram.
2.  **Holzlieferant (B2C & B2B)**:
    *   Kunden können über den Chatbot aktuelle Holzpreise abfragen und direkt Bestellungen aufgeben.
    *   Freie Lieferfenster werden abgefragt und als Termin gebucht.
    *   Der Holzlieferant sieht auf dem Web-Dashboard alle offenen Bestellungen, Adressen und Liefertermine.
    *   Automatische Generierung von PDF-Rechnungen und Übergabe an die Buchhaltung.
3.  **Schornsteinfeger**:
    *   Kunden vereinbaren Termine für die gesetzliche Feuerstättenschau.
    *   Datenbankanbindung speichert die Messwerte und sendet sie direkt an den Kunden.
4.  **Android App**:
    *   Es ist problemlos möglich, innerhalb weniger Minuten eine native Android-App zu generieren, die die Vaadin-Weboberfläche in einer performanten WebView kapselt und mobile Push-Benachrichtigungen für neue Buchungen integriert.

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
