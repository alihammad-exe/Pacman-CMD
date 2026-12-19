# PacMan — CMD

## About this project

A terminal-based Pac-Man game built in Java for OOP Lab 8 as a B.Sc. Computer Engineering student at UET Lahore.

## How it works

`World` ties the game state together: it holds a `Maze`, a `Pacman` object, and a `List<Ghost>` with three `ChaserGhost` instances (Blinky, Pinky, and Inky), while tracking the score, 3 lives, and dot streak.

`Main` drives the 60 Hz game loop on a single terminal board. It uses `ConsoleInput` to poll `W/A/S/D` or arrow keys without waiting for Enter, and `AsciiArt` to render the intro and end-game banners. If the program runs inside an IDE console without native terminal support, `Main` falls back to line-based `W/A/S/D + Enter` input.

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

## How to run

### VS Code

1. Open the `Pacman` folder in VS Code.
2. Press `F5` (or open **Run and Debug**) and pick one of the launch configs:
   - **Run PacMan Game (Main)** (`W/A/S/D` or Arrow keys, `Q`/`Esc` to quit)
   - **Run Walker Demo**
   - **Run Game Tests**

### Terminal

```powershell
javac -d out src/pacman/*.java
java --enable-native-access=ALL-UNNAMED -cp out pacman.Main
```
