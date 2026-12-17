# Independent Quest+

Einfaches Questsystem für Fabric (Minecraft 26.3) mit Editor im Spiel. Die Mod muss auf dem **Server und bei allen Spielern** installiert sein. Fabric API wird benötigt.

## Bedienung
- **J** öffnet das Questbuch (Taste in den Steuerungs-Einstellungen änderbar).
- Links die Quests: `[x]` erledigt, `[ ]` offen, `[#]` gesperrt (Voraussetzung fehlt). Rechts die Details.
- **Items abgeben**: nimmt passende Items aus dem Inventar und zählt sie auf den Fortschritt.
- **Abhaken**: für Quests ohne Aufgabe.
- Mobs-Quests zählen automatisch, wenn du das Ziel besiegst.
- Bei Abschluss gibt es die Belohnung. Passt sie nicht ins Inventar, wird sie fallengelassen.

## Editor (nur OPs)
Im Questbuch erscheinen **Neue Quest**, **Bearbeiten** und **Löschen** (zweimal klicken). Felder:

| Feld | Bedeutung |
|---|---|
| ID | eindeutig, nur `a-z`, `0-9`, `_`, `-` |
| Typ | `item` (abgeben), `kill` (besiegen), `checkbox` (abhaken) |
| Ziel | Item- oder Mob-ID, z. B. `minecraft:oak_log` oder `minecraft:zombie` |
| Anzahl | wie viele |
| Belohnung | Item-ID und Anzahl (leer = keine) |
| Voraussetzungen | Quest-IDs, durch Komma getrennt |

## Fortschritt
Der Fortschritt gehört dem **Scoreboard-Team** (Fraktion) des Spielers. Spieler ohne Team haben ihren eigenen Fortschritt. Alle Teammitglieder sehen denselben Stand.

## Befehle (nur OPs)
| Befehl | Wirkung |
|---|---|
| `/iqp reload` | Dateien neu laden |
| `/iqp resetprogress` | Fortschritt aller Teams zurücksetzen |

## Dateien
`config/independent_quest_plus/quests.json` (Quests, kann von Hand bearbeitet werden, danach `/iqp reload`) und `progress.json` (Fortschritt). Beim ersten Start entstehen drei Beispiel-Quests.

## Bauen
`./gradlew build` (Windows: `gradlew.bat build`) oder über GitHub Actions. Die Jar liegt in `build/libs`.
