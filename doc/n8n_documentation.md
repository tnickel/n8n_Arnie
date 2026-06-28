# Arnie Booking System – n8n Workflows & Integration Dokumentation

Das **n8n-System** fungiert als das neuronale Zentrum für den Kundenkontakt. Es stellt den Telegram-Chatbot bereit und übersetzt Textnachrichten der Kunden mithilfe eines LLM (Large Language Model) in strukturierte Kalender-Aktionen.

---

## 🤖 Funktionsweise des KI-Agenten

Der Chatbot nutzt die **n8n Advanced AI** Nodes, um einen intelligenten, kontextbewussten Agenten zu realisieren.

### 1. Der Haupt-Workflow (`chatbot_with_memory_agent.json`)
*   **Telegram Trigger**: Lauscht auf eingehende Nachrichten von Telegram-Benutzern. Kann als Webhook (sofortige Reaktion) oder Polling (regelmäßiges Abfragen) konfiguriert werden.
*   **AI Agent (Langchain)**: Verarbeitet den Benutzer-Input. Er besitzt Zugriff auf ein Gedächtnis (Window Buffer Memory) und ein benutzerdefiniertes Werkzeug (Tool).
*   **System Message (Prompt)**:
    Der Agent ist instruiert, einem festen Buchungs-Ablauf zu folgen:
    1.  **Datum ermitteln**: Relative Angaben wie *„morgen“* oder *„nächsten Mittwoch“* selbstständig in das Format `YYYY-MM-DD` umrechnen.
    2.  **Verfügbarkeit prüfen**: Das Tool `google_calendar_tool` mit `action='list'` aufrufen.
    3.  **Zeiten vorschlagen**: Dem Nutzer die freien Stunden zwischen 09:00 und 17:00 Uhr nennen.
    4.  **Kontaktdaten sammeln**: Name des Nutzers erfragen.
    5.  **Termin buchen**: Das Tool `google_calendar_tool` mit `action='book'`, Datum, Uhrzeit und Namen aufrufen.
    6.  **Bestätigen**: Dem Nutzer den erfolgreichen Eintrag bestätigen.
*   **OpenAI Chat Model Node**: Verbindet den Agenten mit der **OpenRouter API** unter Verwendung des kosteneffizienten und schnellen Modells `openai/gpt-4o-mini` (oder Modellen wie `cohere/north-mini-code:free`).
*   **Window Buffer Memory**: Speichert den Chatverlauf separat für jeden Benutzer anhand der eindeutigen Telegram `chatId`.

---

## 📅 Das Google Calendar Subworkflow Tool (`google_calendar_subworkflow.json`)

Der KI-Agent kommuniziert nicht direkt mit dem Kalender, sondern ruft bei Bedarf das Unter-Workflow-Werkzeug auf. Dieses empfängt strukturierte JSON-Parameter:

```json
{
  "action": "list | book",
  "date": "YYYY-MM-DD",
  "time": "HH:MM (nur bei book)",
  "name": "Kundenname (nur bei book)"
}
```

### Routing & Nodes im Subworkflow:
1.  **Execute Workflow Trigger**: Nimmt die Parameter entgegen.
2.  **Parse Query**: Bereitet die Eingaben auf und normalisiert das Datums- und Uhrzeitformat.
3.  **Switch Action**: Verzweigt je nach Wert von `action`:
    *   **Pfad A: `list` (Verfügbarkeit prüfen)**:
        *   Ruft über die *Google Calendar Node* alle Events für das angegebene Datum ab.
        *   Berechnet die freien Lücken (Arbeitszeitfenster: 09:00 - 17:00 Uhr).
        *   Gibt dem KI-Agenten eine lesbare Auflistung zurück (z. B. *„Besetzt: 10:00 - 11:00. Frei: 09:00, 11:00 - 17:00.“*).
    *   **Pfad B: `book` (Termin eintragen)**:
        *   **Check Slot**: Prüft im Google Kalender, ob die angeforderte Stunde bereits durch einen anderen Termin belegt ist.
        *   **Conflict Evaluation**: Falls eine Überschneidung vorliegt, bricht der Workflow ab und meldet dem Bot einen Konflikt.
        *   **Create Calendar Event**: Falls der Slot frei ist, wird das Event in den Google Kalender eingetragen und an den Haupt-Workflow zurückgemeldet.

---

## 🖥️ Server-Betrieb & PM2 (Contabo-Hosting)

Auf dem Contabo-Server (`84.46.247.222`) wird n8n als Hintergrundprozess verwaltet, um eine permanente Erreichbarkeit zu garantieren.

*   **Installationspfad:** `/var/www/landingpage/n8n-server`
*   **System-User:** `landingapp`
*   **Prozessmanager:** **PM2**

### Nützliche Terminal-Befehle zur n8n-Verwaltung:

*   **Echtzeit-Logs anzeigen**:
    ```bash
    sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 pm2 logs n8n
    ```
*   **n8n Neustart (z. B. nach einer Änderung an `.env`)**:
    ```bash
    sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 pm2 restart n8n
    ```
*   **Status der Server-Instanzen einsehen**:
    ```bash
    sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 pm2 status
    ```
*   **PM2 Autostart-Konfiguration sichern**:
    ```bash
    sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 pm2 save --force
    ```
*   **Speicherort der Logdateien**:
    *   Standard-Output: `/home/landingapp/.pm2/logs/n8n-out.log`
    *   Fehler-Output: `/home/landingapp/.pm2/logs/n8n-error.log`
