# Testschlüssel für Sideload-Testversionen

`sideload-test.keystore` signiert die Testversionen, die der Workflow
`.github/workflows/release.yml` als GitHub-Release veröffentlicht
(Installation z. B. mit Obtainium).

Der Schlüssel ist absichtlich öffentlich und bietet keinen Schutz:

- Passwort (Keystore und Schlüssel): `teamathlon-test`
- Alias: `teamathlon-test`

Testversionen haben deshalb die eigene App-ID
`io.github.greenwonka85.teamathlon.test`. Sie lassen sich neben der späteren
echten App installieren und können nie als deren Update durchgehen.

Die Versionen für Google Play und F-Droid werden mit dem privaten
Release-Schlüssel signiert, der nicht im Repository liegt.
