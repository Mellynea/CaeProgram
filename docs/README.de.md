# CaeDuex

Neueste Version: [v1.4](https://github.com/Mellynea/CaeProgram/releases/tag/v1.4) ([Versionshinweise](releases/caeduex-v1.4.md)).

<p align="center"><a href="../README.md">English</a> | <a href="README.zh-CN.md">中文简体</a> | <a href="README.zh-TW.md">中文繁體</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.es.md">Español</a> | <a href="README.fr.md">Français</a> | <strong>Deutsch</strong></p>

## Neu in v1.4

Fügt 3D-Rückprojektion mit additiven volumetrischen Projektorlichtstrahlen hinzu, die hellen Bereichen und Farben auf der Leinwand direkt folgen. Schwebende Liedtexte erhalten **Zufälliger Sichtbereich (8 Blöcke)** für stets sichtbare, unverdeckte Positionierung. Der KI-Architekt plant nun frei für beliebige Motive, und alle Native-Speicher-Korrekturen aus `v1.3fix` sind enthalten.

## Kreativfunktionen

Die Gebäudevorschau zeigt echte 3D-Blöcke mit Namen und Mengen, maximale Abmessungen, einzelne horizontale Ebenen und einen Rundgang mit freiem Flug in der Ich-Perspektive. Der KI-Architekt erstellt und überarbeitet Gebäude mit deinem eigenen API-Schlüssel anhand von Text und Referenzbildern. Der Partikeldesigner erzeugt native Partikel und Bewegungspfade mit Vorschau und eigenem CPS1-Konfigurationscode. Alle KI-Arbeitsbereiche unterstützen Bilder. Sie werden nur an den ausgewählten Endpunkt gesendet; Zugangsdaten und Bilder gehören nicht zu geteilten Konfigurationen. AI Control ist auch auf Servern im Rahmen der Rechte des aktuellen Spielers nutzbar.

## KI-Steuerung und KI-Spieler

Verbinde einen kompatiblen Modell-Endpunkt und steuere begrenzte Aktionen in deiner Einzelspielerwelt über AI Control. In AI Players verwaltest du Charaktere, Persönlichkeiten, Modellverbindungen und unterstützte Spracheinstellungen getrennt. Verwende deine eigenen Anbieter-Zugangsdaten; Funktionen hängen von Dienst und Konto ab.

## Funktionen

**Bildschirme in der Welt:** platziere Fenster oder deinen Desktop in Minecraft. Passe mehrere Bildschirme in Position, Größe, Drehung, Helligkeit und Nachführung an. Native Auflösung und Bildrate sowie konfigurierbare Eingaben sind verfügbar. Aufnahme und Interaktion verwenden Windows-Helfer; die Kompatibilität hängt von Anwendung und Verfahren ab.

**Räumlicher Klang:** eine projizierte oder ausgewählte Anwendung wird zur Schallquelle. Das Modell nähert Absorption, Reflexion, Streuung, Abschirmung und Raumantwort anhand von Materialien und Umgebung an. Passe Reichweite, Nachhall, Lautstärke, Cache und Rechenbudget an und visualisiere Schallstrahlen. Zur Trennung des ursprünglichen Tons ist ein eingerichtetes virtuelles Audiogerät erforderlich; Einrichtung und Statuskontrolle stehen in der Oberfläche bereit.

**Partikel und Bauwerke:** nutze echte Partikelvorschauen und Linien, Kreise, Spiralen, Achter, Wellen oder eigene Bewegungspfade. Wähle Bauwerke aus, speichere und prüfe sie in der Vorschau und importiere sie an einem anderen Ort oder in einer anderen Welt. Auf Servern sind die passenden Rechte erforderlich.

**Konfigurationscodes:** teile Partikeleffekte und Bauwerke mit ihren Einstellungen. Position, Skalierung, Drehung und Animation bleiben erhalten. Inhalt und Prüfsumme werden vor dem Import geprüft. Profile speichern verschiedene Zusammenstellungen.

Dazu kommen Musik und schwebende Liedtexte, Liquid-Glass-Bedienfeld, frei belegbare Tasten und HUD, Trainingsroboter, Chatwerkzeuge, Tastenanzeige, Zoom, Uhrzeit, Schallrichtungsanzeige und Rückwege zum Todespunkt. Musikfunktionen und Klangqualität hängen von Dienst und Kontoberechtigungen ab.

## Installation und Entwicklung

Installiere Fabric, Forge oder NeoForge und lade die passende `caeduex-v1.4-<loader>-mc<version>.jar` unter [Releases](https://github.com/Mellynea/CaeProgram/releases) herunter. Lege sie in `mods` und installiere nur eine Mod-Version gleichzeitig. **Right Shift** öffnet das Bedienfeld; die Taste lässt sich ändern.

1.20.1, 1.20.4, 1.21.1, 1.21.4, 1.21.10 und 1.21.11 benötigen Java 21 oder neuer; 26.1, 26.1.1, 26.1.2, 26.2 und 26.3 benötigen Java 25 oder neuer. Beim ersten Start gilt die Systemsprache, ersatzweise Englisch. Einstellungen: `config/cheatprogram-open/`.

Kompatibilität, Leistung, Bedienung und kreative Werkzeuge werden weiter verbessert. Die genannten Versionen wurden gebaut; Oberfläche und Vorschauen für Bauwerke und Partikel in 1.21.4 wurden auch im Spiel geprüft. Rückmeldungen zu anderen Versionen sind willkommen.

[Bauanleitung](../README.md#build-from-source). Die aktualisierte Revision **v1.2** ist unter [PolyForm Noncommercial 1.0.0](../LICENSE) mit einsehbarem Quellcode für nichtkommerzielle Zwecke verfügbar. Nutzung, Änderungen und Weitergabe sind im Rahmen dieser Lizenz erlaubt; kommerzielle Nutzungsrechte werden nicht erteilt. Bereits unter MIT veröffentlichte Bestandteile einschließlich der ursprünglichen v1.1 behalten ihre bisherigen Rechte. Siehe [Geltungsbereich und erforderlichen Projekthinweis](../LICENSING.md) sowie [Drittanbieterhinweise](../THIRD_PARTY_NOTICES.md).

Wenn dich das Projekt interessiert, freue ich mich über einen **Star**. So erfahre ich, dass die Arbeit hilft, und du kannst die Entwicklung leichter verfolgen. Danke fürs Anschauen, Ausprobieren oder Teilen einer Idee.
