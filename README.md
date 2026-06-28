# Telegram Chatbot mit OpenRouter & Cohere North Mini Code in n8n

Dieses Repository enthält zwei fertige n8n-Workflows, mit denen du einen Telegram-Chatbot über OpenRouter mit dem Modell `cohere/north-mini-code:free` verbinden kannst.

---

## Inhaltsverzeichnis
1. [Workflow-Varianten](#workflow-varianten)
2. [Vorbereitung (Credentials)](#vorbereitung-credentials)
   - [A. Telegram Bot erstellen](#a-telegram-bot-erstellen)
   - [B. OpenRouter API-Key erstellen](#b-openrouter-api-key-erstellen)
3. [Installation in n8n](#installation-in-n8n)
4. [Fehlerbehebung (Webhook vs. Polling)](#fehlerbehebung-webhook-vs-polling)

---

## Workflow-Varianten

Du findest hier zwei verschiedene Implementierungen:

1. **[Advanced AI Workflow mit Speicher](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/chatbot_with_memory_agent.json)** *(Empfohlen)*
   - Nutzt die n8n "Advanced AI" Nodes (AI Agent, OpenAI Chat Model, Window Buffer Memory).
   - **Vorteil**: Besitzt ein Gesprächsgedächtnis (Memory) pro Benutzer (Telegram Chat-ID). Der Bot erinnert sich an vorherige Nachrichten im Chatverlauf.
   
2. **[Einfacher HTTP Workflow ohne Speicher](file:///d:/AntiGravitySoftware/GitWorkspace/n8n_Arnie/chatbot_simple_http.json)**
   - Nutzt eine standardmäßige HTTP Request Node.
   - **Vorteil**: Läuft auf wirklich jeder n8n-Version und erfordert kein n8n Advanced AI Setup. Jede Nachricht wird als einzelne, neue Anfrage an OpenRouter gesendet.

---

## Vorbereitung (Credentials)

### A. Telegram Bot erstellen
1. Öffne Telegram und suche nach dem **[@BotFather](https://t.me/botfather)**.
2. Sende den Befehl `/newbot` und folge den Anweisungen, um deinem Bot einen Namen und einen Benutzernamen zu geben.
3. Am Ende erhältst du einen **HTTP API Token** (z. B. `123456789:ABCdefGhIJKlmNoPQRsTUVwxyZ`). Kopiere diesen.

### B. OpenRouter API-Key erstellen
1. Registriere dich oder logge dich ein auf [OpenRouter.ai](https://openrouter.ai/).
2. Gehe zu den Einstellungen und erstelle einen neuen API-Key.
3. Kopiere den Schlüssel (er beginnt meistens mit `sk-or-v1-...`).

---

## Installation in n8n

### Variante 1: Advanced AI mit Speicher (Empfohlen)
1. Lade die Datei `chatbot_with_memory_agent.json` herunter oder öffne sie.
2. Kopiere den gesamten JSON-Inhalt.
3. Erstelle in n8n einen neuen leeren Workflow und drücke `Strg + V` (oder `Cmd + V` auf Mac), um die Nodes einzufügen.
4. **Telegram Trigger einrichten**:
   - Klicke auf die Node `Telegram Trigger`.
   - Wähle bei *Credential for Telegram API* den Punkt *Create New Credential* und füge deinen Telegram Bot Token ein.
5. **OpenAI Chat Model einrichten (für OpenRouter)**:
   - Klicke auf die Node `OpenAI Chat Model`.
   - Wähle bei *Credential for OpenAI API* den Punkt *Create New Credential*.
   - Gib bei **API Key** deinen OpenRouter API-Key ein.
   - *Hinweis:* Die Basis-URL ist im Node bereits auf `https://openrouter.ai/api/v1` gesetzt, und das Modell ist auf `cohere/north-mini-code:free` konfiguriert.
6. **Telegram Send Node einrichten**:
   - Klicke auf die letzte Node namens `Telegram`.
   - Wähle dort dasselbe Telegram Bot API Credential aus, das du in Schritt 4 erstellt hast.
7. Speichere den Workflow und klicke oben rechts auf **Active**, um den Bot zu starten!

### Variante 2: Einfacher HTTP Workflow (Alternative)
1. Kopiere den Inhalt der Datei `chatbot_simple_http.json`.
2. Füge ihn in n8n ein.
3. **Telegram Trigger einrichten**: Erstelle oder wähle dein Telegram-API-Credential.
4. **HTTP Request einrichten**:
   - Klicke auf die Node `HTTP Request`.
   - Ersetze im Header unter `Authorization` den Text `Bearer YOUR_OPENROUTER_API_KEY` mit deinem echten OpenRouter-Key (z. B. `Bearer sk-or-v1-...`).
5. **Telegram Send Node einrichten**: Wähle dasselbe Telegram-Credential aus.
6. Speichere und aktiviere den Workflow.

---

## Fehlerbehebung (Webhook vs. Polling)

Standardmäßig lauscht der **Telegram Trigger** als Webhook. Dafür muss deine n8n-Instanz über das Internet erreichbar sein (z. B. über eine SSL-gesicherte Domain oder einen Tunnel wie Ngrok/Cloudflare).

Falls dein n8n lokal hinter einer Firewall läuft und Telegram den Webhook nicht erreichen kann:
1. Öffne die Node `Telegram Trigger`.
2. Klicke auf die Verbindungs-Einstellungen (bzw. Einstellungen des Triggers).
3. Stelle den Typ von **Webhook** auf **Polling** um.
4. Beim Polling fragt n8n Telegram in regelmäßigen Abständen nach neuen Nachrichten ab. Das funktioniert auch auf lokalen Systemen ohne öffentliche IP/Domain einwandfrei!
