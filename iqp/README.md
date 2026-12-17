# Independent Quest+ 1.0

Ein einfaches Questsystem für Fabric, orientiert an FTB Quests, mit Editor im Spiel.

## Voraussetzungen
- Minecraft **26.3**
- Fabric Loader **0.20.1** oder neuer
- Fabric API
- Java 25

Die Mod muss auf dem **Server und bei allen Spielern** installiert sein.

## Installation
1. Die Jar in den `mods`-Ordner des Servers und der Clients legen (z. B. über das Modpack).
2. Server starten. Beim ersten Start entstehen drei Beispiel-Quests.

## Bedienung
- **J** öffnet das Questbuch. Die Taste lässt sich in den Steuerungs-Einstellungen ändern.
- Links stehen die Quests: `[x]` erledigt, `[ ]` offen, `[#]` gesperrt. Rechts stehen die Details.
- **Items abgeben** nimmt passende Items aus dem Inventar und zählt sie auf den Fortschritt.
- **Abhaken** schließt Quests ohne Aufgabe ab.
- Mob-Quests zählen automatisch, wenn das Ziel besiegt wird.
- Bei Abschluss gibt es die Belohnung. Passt sie nicht ins Inventar, wird sie fallengelassen.

## Quest-Typen
| Typ | Aufgabe |
|---|---|
| `item` | Items abgeben |
| `kill` | Mobs besiegen |
| `checkbox` | manuell abhaken |

Eine Quest ist gesperrt, bis alle ihre Voraussetzungen abgeschlossen sind.

## Editor (nur OPs)
Im Questbuch erscheinen **Neue Quest**, **Bearbeiten** und **Löschen** (zweimal klicken zum Bestätigen). Änderungen gehen sofort an alle Spieler.

| Feld | Bedeutung |
|---|---|
| ID | eindeutig, nur `a-z`, `0-9`, `_` und `-` (max. 32 Zeichen) |
| Titel | Name in der Liste |
| Beschreibung | Text in den Details |
| Typ | `item`, `kill` oder `checkbox` (Klick wechselt) |
| Ziel | Item- oder Mob-ID, z. B. `minecraft:oak_log` oder `minecraft:zombie` |
| Anzahl | wie viele |
| Belohnung | Item-ID und Anzahl (leer = keine Belohnung) |
| Voraussetzungen | Quest-IDs, durch Komma getrennt |

## Fortschritt und Fraktionen
Der Fortschritt gehört dem **Scoreboard-Team** des Spielers. Alle Teammitglieder sehen denselben Stand. Spieler ohne Team haben ihren eigenen Fortschritt. Wer ein Team wechselt, sieht den Stand des neuen Teams.

## Befehle (nur OPs)
| Befehl | Wirkung |
|---|---|
| `/iqp reload` | Quest-Dateien neu laden |
| `/iqp resetprogress` | Fortschritt aller Teams zurücksetzen |

## Dateien
Im Ordner `config/independent_quest_plus/`:
- `quests.json`: alle Quests. Kann von Hand bearbeitet werden, danach `/iqp reload`.
- `progress.json`: Fortschritt je Team oder Spieler.

Beispiel für eine Quest in `quests.json`:

```json
{
  "id": "zombies",
  "title": "Zombiejäger",
  "description": "Besiege 5 Zombies.",
  "type": "kill",
  "target": "minecraft:zombie",
  "amount": 5,
  "rewardItem": "minecraft:iron_ingot",
  "rewardCount": 4,
  "requires": ["holz"]
}
```

## Fehlerhilfe
- **Quest wird nicht gespeichert:** Der Chat nennt den Grund, z. B. unbekannte Item-ID oder ungültige Quest-ID.
- **Server startet nicht:** Eine von Hand bearbeitete JSON-Datei ist fehlerhaft. Die Meldung im Log nennt die Datei.
- **Questbuch öffnet sich nicht:** Die Mod fehlt beim Client, oder die Taste J ist anders belegt.

## Noch nicht enthalten
Kapitel und Baumansicht, Item-Symbole in der Oberfläche, eine Meldung für das Quest-Race.

## Bauen
`./gradlew build` (Windows: `gradlew.bat build`) oder über GitHub Actions. Die Jar liegt in `build/libs`.
