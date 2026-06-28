# Server-Verbindung & n8n Logdateien (Contabo)

Dieses Dokument beschreibt den Zugriff auf den n8n-Server auf Contabo sowie die Speicherorte der Logdateien und nützliche Befehle zur Verwaltung.

---

## 1. Server-Zugangsdaten

- **IP-Adresse:** `84.46.247.222`
- **SSH-Benutzer:** `root`
- **SSH-Schlüssel (lokal):** `~/.ssh/contabo_key`
- **SSH-Verbindungsbefehl:**
  ```bash
  ssh -i ~/.ssh/contabo_key root@84.46.247.222
  ```

---

## 2. n8n Server-Verzeichnis & Konfiguration

- **Pfad auf dem Server:** `/var/www/landingpage/n8n-server`
- **Benutzer:** Die n8n-Anwendung läuft unter dem Systembenutzer `landingapp`.
- **Konfigurationsdatei (.env):** `/var/www/landingpage/n8n-server/.env`
  - Enthält Port, Hostname (`n8n.tnickel-ki.de`), Verschlüsselungs-Keys und die `WEBHOOK_URL`.

---

## 3. Logdateien (PM2)

Da n8n über den Process Manager **PM2** unter dem Benutzer `landingapp` läuft, liegen die Logdateien im Home-Verzeichnis des Benutzers:

- **Normale Logdatei (Standard Output):**
  `/home/landingapp/.pm2/logs/n8n-out.log`
- **Fehler-Logdatei (Standard Error):**
  `/home/landingapp/.pm2/logs/n8n-error.log`

---

## 4. Wichtige Befehle zur Verwaltung

Um Befehle für PM2 auszuführen, muss man sich als `root` einloggen und den Befehl als `landingapp` mit Angabe des PM2-Home-Verzeichnisses ausführen.

### A. Live-Logs anzeigen (Echtzeit)
```bash
sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 pm2 logs n8n --lines 100
```

### B. Status aller Prozesse anzeigen
```bash
sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 pm2 list
```

### C. n8n neu starten und Umgebungsvariablen (.env) neu laden
Wenn du Änderungen an der Datei `/var/www/landingpage/n8n-server/.env` vorgenommen hast, musst du PM2 anweisen, diese Variablen zu übernehmen:
```bash
sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 bash -lc 'cd /var/www/landingpage/n8n-server && set -a && . ./.env && set +a && pm2 restart n8n --update-env'
```

### D. PM2 Autostart-Status sichern
```bash
sudo -u landingapp HOME=/home/landingapp PM2_HOME=/home/landingapp/.pm2 pm2 save --force
```
