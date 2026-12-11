# Teamathlon

Open-Source-App für Triathlon-Challenges zwischen Teams an Hochschulen, in Firmen und privaten Gruppen. Jede Organisation betreibt ihren eigenen Server.

- **Drei Sportarten:** Schwimmen, Radfahren, Laufen. Niemand muss alle drei betreiben, jede Sportart zählt für sich.
- **Faire Wertung:** Punkte nach Distanz, normiert auf die Ironman-Distanz (100 Punkte je volle Teildistanz), ohne Obergrenze.
- **Schritte:** Eigene Schritte-Wertung mit eigener Rangliste, je Challenge zuschaltbar. Auch reine Schritte-Challenges sind möglich. Schritte zählen nicht zu den Triathlon-Punkten.
- **Keine manuelle Eingabe:** Aktivitäten kommen nur aus Health Connect, HealthKit oder Garmin.
- **Kein zentraler Dienst:** Die App verbindet sich mit dem Server der Organisation, ausgewählt per QR-Code. Die Daten bleiben dort.
- **Frei:** Keine proprietären Google-Bibliotheken, damit die App auch über F-Droid und als APK verteilt werden kann.

## Aufbau

| Modul | Inhalt |
| --- | --- |
| `shared/` | Gemeinsamer Kotlin-Code für Android und später iOS: Datenmodell, Punktewertung, Schritte-Wertung, Plausibilitätsprüfung, Ranglisten, QR-Code-Inhalte |
| `androidApp/` | Android-App mit Jetpack Compose |
| `server/` | Datenbankschema für Supabase, Einrichtungsskripte und [Anleitung für den Raspberry Pi](server/README.md) |

## Entwicklung

Voraussetzungen: Android Studio (aktuelle Version) mit JDK 17 oder neuer.

Das Projekt in Android Studio öffnen und die Konfiguration `androidApp` starten.

Auf der Kommandozeile:

```bash
# Tests des gemeinsamen Moduls (ohne Android SDK möglich)
./gradlew -Pteamathlon.ohneAndroid=true :shared:jvmTest

# Android-App bauen
./gradlew :androidApp:assembleDebug
```

Tests des Datenbankschemas: siehe [server/README.md](server/README.md#tests-des-datenbankschemas).

## Testversion mit Obtainium

Jede Version erscheint als Testversion unter
[Releases](https://github.com/GreenWonka85/Teamathlon/releases).
Mit [Obtainium](https://obtainium.imranr.dev) bleibt sie automatisch aktuell:
In Obtainium "App hinzufügen" wählen und als Quelle
`https://github.com/GreenWonka85/Teamathlon` eintragen.

Testversionen haben die App-ID `io.github.greenwonka85.teamathlon.test` und
sind mit einem öffentlichen Testschlüssel signiert (siehe `ci/README.md`).
Sie laufen neben der späteren Version aus Google Play oder F-Droid.

## Neue Version veröffentlichen

Das passiert automatisch: Nach jedem Merge auf `main` baut der Workflow
`.github/workflows/release.yml` das APK, signiert es mit dem Testschlüssel
und veröffentlicht es als neues GitHub-Release. Obtainium bietet es dann als
Update an. Reine Doku- oder Server-Änderungen (`*.md`, `server/`) lösen kein
Release aus. Über "Run workflow" im Reiter Actions lässt sich ein Release auch
von Hand starten.

Die Versionsnummer lautet `MAJOR.MINOR.PATCH`. `MAJOR.MINOR` steht in
`gradle.properties` (`teamathlon.versionBase`), `PATCH` ist die Anzahl der
Commits auf `main` und steigt mit jedem Merge. GitHub-Secrets sind nicht nötig.

Die Versionen für Google Play und F-Droid werden mit dem privaten
Release-Schlüssel signiert, der nie ins Repository gehört. Er darf sich nie
ändern, sonst lassen sich installierte Apps nicht mehr aktualisieren.

## Lizenz

Apache License 2.0, siehe [LICENSE](LICENSE).
