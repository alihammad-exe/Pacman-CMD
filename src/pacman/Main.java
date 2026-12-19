/*
 * Main.java
 *
 * This is the starting point when you run the Pac-Man game.
 * It checks if you're in a real terminal: if yes, it plays the animated intro
 * and runs a smooth 60 Hz single-board game loop using ConsoleInput, World, and
 * AsciiArt. If not (like NetBeans Output), it switches to simple W/A/S/D + Enter mode.
 */
package pacman;

import java.util.Scanner;

public class Main {

    private static final String CLEAR_SCREEN = "\033[2J\033[H";
    private static final String CURSOR_HOME = "\033[H";
    private static final String HIDE_CURSOR = "\033[?25l";
    private static final String SHOW_CURSOR = "\033[?25h";
    private static final String SYNC_BEGIN = "\033[?2026h";
    private static final String SYNC_END = "\033[?2026l";
    private static final String RESET = "\033[0m";

    private static final long FRAME_NS = 16_666_667L; // ~60 frames per second
    private static final long PACMAN_STEP_NS = 135_000_000L; // Pac-Man moves every 0.135s
    private static final long GHOST_STEP_NS = 185_000_000L;  // Ghosts move every 0.185s

    // Start here: build a fresh World and check whether instant keyboard input works.
    // In a real terminal we run the 60 Hz animated game; otherwise we turn off colors
    // if needed and fall back to typing W/A/S/D + Enter.
    public static void main(String[] args) {
        World world = new World();
        ConsoleInput consoleInput = new ConsoleInput();

        if (consoleInput.isNativeReady()) {
            AsciiArt.playIntro(consoleInput);
            runAnimatedLoop(world, consoleInput);
        } else {
            boolean hasAnsi = System.getenv("WT_SESSION") != null
                    || System.getenv("TERM_PROGRAM") != null;
            world.setColorEnabled(hasAnsi);
            runLineFallbackLoop(world);
        }
    }


    // Run the smooth 60 Hz game loop on a single locked board.
    // It works using three independent clocks: one drains your key presses right away,
    // one moves Pac-Man (applying early corner turns the moment a path opens), and one
    // moves the 3 chasing guardians slightly slower so you have a fair shot at winning.
    private static void runAnimatedLoop(World world, ConsoleInput input) {
        Direction activeDir = Direction.NONE;
        Direction queuedDir = Direction.NONE;
        boolean quitRequested = false;

        int animTick = 0;
        System.out.print(CLEAR_SCREEN + HIDE_CURSOR);
        drawFrame(world, animTick);

        long now = System.nanoTime();
        long nextPacmanStep = now + PACMAN_STEP_NS;
        long nextGhostStep = now + GHOST_STEP_NS;
        long nextFrame = now + FRAME_NS;

        try {
            while (world.getState() == World.GameState.RUNNING && !quitRequested) {
                while (true) {
                    ConsoleInput.KeyAction key = input.pollKey();
                    if (key == ConsoleInput.KeyAction.NONE) {
                        break;
                    }
                    if (key == ConsoleInput.KeyAction.QUIT) {
                        quitRequested = true;
                        break;
                    }
                    Direction nextDir = ConsoleInput.toDirection(key);
                    if (nextDir != Direction.NONE) {
                        queuedDir = nextDir;
                    }
                }

                if (quitRequested) {
                    break;
                }

                now = System.nanoTime();
                boolean stateChanged = false;
                Position prevPacmanPos = world.getPacman().getPosition();

                // Move Pac-Man when his timer is up, and snap into any queued turn if open.
                if (now >= nextPacmanStep) {
                    if (queuedDir != Direction.NONE && world.canPacmanMove(queuedDir)) {
                        activeDir = queuedDir;
                        queuedDir = Direction.NONE;
                    }
                    boolean hit = world.stepPacman(activeDir);
                    if (hit) {
                        activeDir = Direction.NONE;
                        queuedDir = Direction.NONE;
                    }
                    nextPacmanStep = now + PACMAN_STEP_NS;
                    stateChanged = true;
                }

                // Move all 3 guardians when their timer is up.
                if (world.getState() == World.GameState.RUNNING && now >= nextGhostStep) {
                    boolean hit = world.stepGhosts(prevPacmanPos);
                    if (hit) {
                        activeDir = Direction.NONE;
                        queuedDir = Direction.NONE;
                    }
                    nextGhostStep = now + GHOST_STEP_NS;
                    stateChanged = true;
                }

                // Redraw the whole board in place at 60 Hz.
                if (stateChanged || now >= nextFrame) {
                    animTick++;
                    drawFrame(world, animTick);
                    nextFrame = now + FRAME_NS;
                }

                long sleepNs = nextFrame - System.nanoTime();
                if (sleepNs > 1_000_000L) {
                    try {
                        Thread.sleep(sleepNs / 1_000_000L);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        quitRequested = true;
                        break;
                    }
                }
            }
        } finally {
            System.out.print(SHOW_CURSOR + RESET);
            System.out.flush();
        }

        printEndingBanner(world, quitRequested);
    }


    // Pack the entire board into one String and send it to the terminal in a single write.
    // Wrapping it in SYNC_BEGIN / SYNC_END tells the terminal to swap the whole picture
    // at once instead of drawing line-by-line, which stops any screen flicker.
    private static void drawFrame(World world, int animTick) {
        StringBuilder frame = new StringBuilder(4096);
        frame.append(SYNC_BEGIN)
             .append(CURSOR_HOME)
             .append(world.render(animTick))
             .append("Controls: W/A/S/D or Arrow Keys to steer | Q or Esc to quit\033[K\n")
             .append(SYNC_END);
        System.out.print(frame.toString());
        System.out.flush();
    }


    // Simple fallback mode for IDE consoles or piped tests where instant single-key
    // reading isn't available: asks the player to type W/A/S/D and press Enter.
    private static void runLineFallbackLoop(World world) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Welcome to PacMan CMD!");
            System.out.println("Controls: W (Up), A (Left), S (Down), D (Right), Q (Quit) + Enter");
            System.out.print(world.render());

            while (world.getState() == World.GameState.RUNNING) {
                System.out.print("Enter move (W/A/S/D or Q): ");
                if (!scanner.hasNextLine()) {
                    break;
                }

                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("Q")) {
                    printEndingBanner(world, true);
                    return;
                }

                Direction dir = Direction.fromInput(input);
                if (dir == Direction.NONE) {
                    System.out.println("Invalid key. Use W, A, S, D (or Q to quit).");
                    continue;
                }

                world.step(dir);
                System.out.print(world.render());
            }

            printEndingBanner(world, false);
        }
    }


    // Show the final message (or the big animated GAME OVER / YOU WIN! ASCII banner).
    private static void printEndingBanner(World world, boolean quitRequested) {
        if (quitRequested) {
            System.out.println();
            System.out.println("Thanks for playing! Final Score: " + world.getScore());
        } else if (world.getState() == World.GameState.WON) {
            AsciiArt.playVictoryBanner(world.getScore(), world.isColorEnabled());
        } else if (world.getState() == World.GameState.LOST) {
            AsciiArt.playGameOverBanner(world.getScore(), world.isColorEnabled());
        }
    }
}
