# Typing Meteor Defense

![Java](https://img.shields.io/badge/Java-8%2B-orange?style=flat-square)
![GUI](https://img.shields.io/badge/UI-Java%20Swing-blue?style=flat-square)
![Dependencies](https://img.shields.io/badge/Dependencies-None-brightgreen?style=flat-square)

An action-arcade **typing defense game** built in pure **Java (JDK 8+)** and **Java Swing**. Defend your city skyline from waves of falling meteors by typing the words attached to them before they breach your energy shields.

---

## Gameplay Highlights

- **Smart Target Locking & Collision-Free Words:** Typing a letter locks your turret onto the lowest matching meteor. The word bank prioritizes unique active words and unique starting letters so targets stay unambiguous.
- **3 Difficulty Modes (`EASY`, `MEDIUM`, `HARD`):** Meteor velocity, spawn pacing, concurrent meteor caps, and vocabulary complexity all scale with both your selected difficulty and your current wave.
- **836-Word 4-Tier Vocabulary:** Curated word pools (`EASY`, `MEDIUM`, `HARD`, `EXPERT`) spanning space, technology, science, and action themes.
- **Live Typing Analytics & Combos:** Real-time **WPM**, **Accuracy %**, **Combo Multiplier (up to `x5`)**, floating score popups, rotating laser turret, explosion particles, and impact screen shake.
- **Persistent Per-Difficulty Records:** Automatically saves your best score, highest wave, and peak WPM separately for Easy, Medium, and Hard in `typing_defense_records.properties`.

---

## Difficulty Modes

| Difficulty | Velocity & Pacing | Vocabulary Scaling | Score Multiplier |
| :--- | :--- | :--- | :---: |
| **EASY** | Relaxed base speed (`0.65` + `0.11`/wave), up to 10 meteors | Starts with 3-5 letter words, scaling gradually by wave | `1.0x` |
| **MEDIUM** | Faster descent (`0.85` + `0.14`/wave), up to 12 meteors | Introduces 6-12+ letter words earlier | `1.25x` |
| **HARD** | High speed (`1.08` + `0.17`/wave), up to 14 meteors | Complex 6-16+ letter vocabulary right from Wave 1 | `1.5x` |

---

## Meteor Types

| Meteor | Color | Behavior |
| :--- | :--- | :--- |
| **Standard Meteor** | Red | Regular threat; deals `1` shield damage on impact |
| **Fast Comet** | Gold | Shorter words, `1.45x` fall speed, `+30` bonus base points |
| **Cryo Meteor** | Cyan | Destroying it activates a **3.5-second Cryo Slow** field (`0.35x` speed for all meteors) |
| **Boss Meteor** | Purple | Spawns every 3 waves with long/expert words, `+150` bonus base points, deals `2` shield damage |

---

## Controls

### Main Menu
| Input | Action |
| :--- | :--- |
| `1` / `2` / `3`, `Left` / `Right`, or **Click** | Select Difficulty (`EASY`, `MEDIUM`, `HARD`) |
| `Enter`, `Space`, or **Click** | Launch Game |

### In-Game
| Input | Action |
| :--- | :--- |
| `A` - `Z` | Lock onto a meteor and fire laser shots letter-by-letter |
| `Backspace` | Unlock and reset current target |
| `Esc` | Pause / Resume |

### Pause & Game Over
| Input | Action |
| :--- | :--- |
| `Esc` / `Enter` *(Paused)* | Resume game |
| `R` *(or click **Restart**)* | Restart run on current difficulty |
| `M` *(or `Esc` on Game Over, or click **Main Menu**)* | Return to Main Menu |

---

## Project Structure

```text
.
|-- src/
|   `-- typingdefense/
|       |-- Main.java              # Application entry point and JFrame setup
|       |-- GamePanel.java         # 60 FPS Timer loop, input handling, HUD, and 2D rendering
|       |-- Difficulty.java        # Difficulty presets (speed, spawn rates, score multipliers)
|       |-- WordBank.java          # 836-word 4-tier vocabulary & wave/difficulty word picker
|       |-- Meteor.java            # Meteor geometry, movement, type behavior, and word progress
|       |-- Effects.java           # Laser beams, particles, floating text, and parallax starfield
|       `-- HighScoreManager.java  # Reads and persists per-difficulty records to disk
|-- .gitignore
`-- README.md
```

---

## Getting Started

### Prerequisites
- **Java Development Kit (JDK) 8 or higher** (`javac` and `java` available on `PATH`)
- No third-party libraries or build tools required

### Clone, Compile & Run

**Windows (PowerShell):**
```powershell
git clone https://github.com/riddheshkeni777-beep/Metor_word_game.git
cd Metor_word_game
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out src\typingdefense\*.java
java -cp out typingdefense.Main
```

**macOS / Linux:**
```bash
git clone https://github.com/riddheshkeni777-beep/Metor_word_game.git
cd Metor_word_game
mkdir -p out
javac -d out src/typingdefense/*.java
java -cp out typingdefense.Main
```
