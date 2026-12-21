# PacMan — CMD

## About this project

A terminal-based Pac-Man game built in Java for OOP Lab 8 as a B.Sc. CE student at UET Lahore.

## How it works

`World` holds the core game state: a `Maze`, a `Pacman` object, and a `List<Ghost>` containing three `ChaserGhost` instances (Blinky, Pinky, and Inky), along with the score, 3 lives, and dot streak.

When `Main` starts, it checks `ConsoleInput.isNativeReady()`. If a real Windows terminal is attached, `ConsoleInput` links against Windows `msvcrt.dll` (`_kbhit` and `_getch` via `java.lang.foreign`) so keystrokes register immediately without pressing Enter. `Main` then plays `AsciiArt.playIntro()` and runs a 60 Hz loop:

1. It polls `ConsoleInput.pollKey()` for `W/A/S/D`, arrow keys, or `Q`/`Esc`.
2. On Pac-Man's movement timer, it checks `World.canPacmanMove(queuedDir)` for corner turns and calls `World.stepPacman(activeDir)`, which checks `Maze` walls, eats dots (`Maze.eatDot`), updates the score, and checks `Position` collisions.
3. On the ghost movement timer, it calls `World.stepGhosts(prevPacmanPos)` so each `ChaserGhost` picks a step toward its target and checks both same-tile and head-on swap collisions using `Position`.
4. It redraws the board in place at 60 Hz using `World.render(animTick)` and shows the `AsciiArt` ending banner when the run finishes.

If there is no TTY (such as inside an IDE output pane or piped input), `Main` skips native polling and switches to a `Scanner`-based `W/A/S/D + Enter` fallback loop.

## Inheritance & Composition

![Inheritance Diagram](assets/inheritance.png)
*`Walker` is the abstract base class for moving characters. `Pacman` and `Ghost` extend `Walker`, and `Ghost` is further extended by `RandomGhost` and `ChaserGhost`.*

![Composition Diagram](assets/composition.png)
*`World` composes `Maze`, `Pacman`, and `List<Ghost>`, while every `Walker` holds `Position` references for its current tile and spawn point.*

## Working Module Screenshots

![Gameplay Screenshot](assets/gameplay.png)
*Live terminal board showing the score, remaining lives, dot progress bar, maze walls, dots, Pac-Man, and the three chasing ghosts.*

![Game Over Screenshot](assets/gameover.png)
*Truecolor ASCII banner displayed at the end of a run.*

## How to run (IDEs & Terminal)

### VS Code

1. Open the `Pacman` folder in VS Code.
2. Press `Ctrl + Shift + B` to compile (`Compile PacMan` task), or press `F5` (**Run and Debug**) and choose:
   - **Run PacMan Game (Main)** (`W/A/S/D` or Arrow keys, `Q`/`Esc` to quit)
   - **Run Walker Demo**
   - **Run Game Tests**
3. Or compile and run directly in the VS Code integrated terminal with one line:
   
   ```powershell
   javac -d out src/pacman/*.java; java --enable-native-access=ALL-UNNAMED -cp out pacman.Main
   ```

### IntelliJ IDEA

1. Open the `Pacman` folder and mark `src` as **Sources Root**.
2. In your Run Configuration for `pacman.Main`, add `--enable-native-access=ALL-UNNAMED` to **VM options**.
3. Run `pacman.Main`, `pacman.WalkerDemo`, or `pacman.GameTests`.

### NetBeans / Eclipse

1. Set `src` as the source folder (package `pacman`).
2. Run `pacman.Main`. Because IDE output panes do not provide a TTY, the game automatically falls back to clean plain-text `W/A/S/D + Enter` mode.

### Terminal commands & how they work

Compile and run in one line (PowerShell):

```powershell
javac -d out src/pacman/*.java; java --enable-native-access=ALL-UNNAMED -cp out pacman.Main
```

Or run each step individually:

```powershell
javac -d out src/pacman/*.java
java --enable-native-access=ALL-UNNAMED -cp out pacman.Main
java -cp out pacman.WalkerDemo
java -cp out pacman.GameTests
```

- `javac -d out src/pacman/*.java` compiles all `.java` files in `src/pacman/` and places the `.class` files into `out/`.
- `-cp out` tells `java` to load compiled classes from the `out` directory.
- `--enable-native-access=ALL-UNNAMED` allows `ConsoleInput` in the unnamed module to call `msvcrt.dll` via Java's Foreign Function API without warnings.
- `pacman.WalkerDemo` runs the Milestone 1 walker and collision demo, and `pacman.GameTests` runs the automated test suite.

## Troubleshooting

- **`command 'java.debug.runJavaFile' not found`:** Reload VS Code (`Ctrl + Shift + P` -> `Developer: Reload Window`) after installing or updating Extension Pack for Java / Debugger for Java.
- **`Unresolved compilation problems: The method canPacmanMove(Direction) is undefined for the type World`:** Clear the stale Java language server cache (`Ctrl + Shift + P` -> `Java: Clean Java Language Server Workspace` -> `Restart and delete`).
- **Native access warning or `ConsoleInput` failing on older JDKs (< JDK 22):** `ConsoleInput` uses `java.lang.foreign` (built for JDK 25) and requires `--enable-native-access=ALL-UNNAMED`. If you compile on an older JDK like JDK 13, use the `Scanner` fallback or remove `ConsoleInput.java` and its call in `Main.java`.
- **Weird characters like `[92m` in an IDE output window:** That happens when raw ANSI color codes print in a non-TTY pane. `Main` checks `System.console()` and `WT_SESSION`/`TERM_PROGRAM` to turn off ANSI escapes automatically when running inside plain IDE consoles.
