/*
 * AsciiArt.java
 *
 * Holds the big colorful ASCII art banners and animations for Main:
 * the "PAC-MAN" intro splash with a moving chase strip, the big "GAME OVER"
 * banner when you run out of lives, and the "YOU WIN!" banner when you clear the map.
 */
package pacman;

public class AsciiArt {

    private static final String RESET = "\033[0m";
    private static final String CLEAR_SCREEN = "\033[2J\033[H";
    private static final String CURSOR_HOME = "\033[H";
    private static final String HIDE_CURSOR = "\033[?25l";
    private static final String SHOW_CURSOR = "\033[?25h";
    private static final String SYNC_BEGIN = "\033[?2026h";
    private static final String SYNC_END = "\033[?2026l";
    private static final String CLEAR_EOL = "\033[K";

    private static final String[] TITLE_LINES = {
        "  ____   _    ____       __  __    _    _   _ ",
        " |  _ \\ / \\  / ___|     |  \\/  |  / \\  | \\ | |",
        " | |_) / _ \\| |   _____ | |\\/| | / _ \\ |  \\| |",
        " |  __/ ___ \\ |__|_____|| |  | |/ ___ \\| |\\  |",
        " |_| /_/   \\_\\____|     |_|  |_/_/   \\_\\_| \\_|"
    };

    private static final String[] GAME_OVER_LINES = {
        "   ____    _    __  __ _____    _____     _______ ____  ",
        "  / ___|  / \\  |  \\/  | ____|  / _ \\ \\   / / ____|  _ \\ ",
        " | |  _  / _ \\ | |\\/| |  _|   | | | \\ \\ / /|  _| | |_) |",
        " | |_| |/ ___ \\| |  | | |___  | |_| |\\ V / | |___|  _ < ",
        "  \\____/_/   \\_\\_|  |_|_____|  \\___/  \\_/  |_____|_| \\_\\"
    };

    private static final String[] VICTORY_LINES = {
        " __   _____  _   _  __        _____ _   _ _ ",
        " \\ \\ / / _ \\| | | | \\ \\      / /_ _| \\ | | |",
        "  \\ V / | | | | | |  \\ \\ /\\ / / | ||  \\| | |",
        "   | || |_| | |_| |   \\ V  V /  | || |\\  |_|",
        "   |_| \\___/ \\___/     \\_/\\_/  |___|_| \\_(_)"
    };


    // Show a short (~1.5 second) animated title screen before the game starts.
    // On every frame it redraws the big "PAC-MAN" letters with a rolling gold/orange
    // color wave and moves a tiny Pac-Man + 3 ghosts across the bottom; any key skips it.
    public static void playIntro(ConsoleInput input) {
        if (!input.isNativeReady()) {
            return;
        }

        System.out.print(CLEAR_SCREEN + HIDE_CURSOR);
        int totalFrames = 45;

        try {
            for (int f = 0; f < totalFrames; f++) {
                if (input.pollKey() != ConsoleInput.KeyAction.NONE) {
                    break;
                }

                StringBuilder frame = new StringBuilder(2048);
                frame.append(SYNC_BEGIN).append(CURSOR_HOME);
                frame.append("\n         \033[36m~*~  \033[92mOOP Lab Project\033[36m  ~*~\033[0m").append(CLEAR_EOL).append("\n\n");

                for (int r = 0; r < TITLE_LINES.length; r++) {
                    frame.append(renderWaveLine(TITLE_LINES[r], f * 0.25 + r * 0.4, 255, 220, 40, 255, 110, 0));
                    frame.append(CLEAR_EOL).append('\n');
                }

                frame.append('\n');
                frame.append(renderChaseStrip(f)).append(CLEAR_EOL).append('\n');
                frame.append("\n   \033[92mGet Ready!  (Press any key to start...)\033[0m").append(CLEAR_EOL).append('\n');
                frame.append(SYNC_END);

                System.out.print(frame.toString());
                System.out.flush();
                Thread.sleep(32);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            System.out.print(SHOW_CURSOR + RESET);
            System.out.flush();
        }
    }


    // Draw one frame of the little intro chase bar: Pac-Man moves one step right each
    // frame using modulo (%) to wrap around, with the 3 colored ghosts trailing behind him.
    private static String renderChaseStrip(int frame) {
        int width = 44;
        int pacX = frame % width;
        char pacChar = (frame % 4 < 2) ? '<' : 'P';
        StringBuilder sb = new StringBuilder("   ");

        for (int x = 0; x < width; x++) {
            if (x == pacX) {
                sb.append("\033[1;93m").append(pacChar).append(RESET);
            } else if (x == (pacX - 4 + width) % width) {
                sb.append("\033[1;91mG").append(RESET);
            } else if (x == (pacX - 6 + width) % width) {
                sb.append("\033[1;95mG").append(RESET);
            } else if (x == (pacX - 8 + width) % width) {
                sb.append("\033[1;94mG").append(RESET);
            } else if (x > pacX) {
                sb.append("\033[36m.\033[0m");
            } else {
                sb.append(' ');
            }
        }
        return sb.toString();
    }


    // Show the big "GAME OVER" banner below the board in a red-to-orange color wave.
    public static void playGameOverBanner(int score, boolean colorEnabled) {
        playEndBanner(GAME_OVER_LINES, score, "Better luck next time!", colorEnabled,
                255, 45, 45, 255, 165, 30);
    }


    // Show the big "YOU WIN!" banner below the board in a green-to-gold color wave.
    public static void playVictoryBanner(int score, boolean colorEnabled) {
        playEndBanner(VICTORY_LINES, score, "Maze cleared! Champion!", colorEnabled,
                50, 255, 120, 255, 230, 50);
    }


    // Animate the big end-of-game banner right underneath the final maze board.
    // On each frame, it moves the cursor up a few lines to repaint the letters in place
    // with a shifting color wave; if colors are off, it just prints the art once plainly.
    private static void playEndBanner(String[] lines, int score, String subtitle,
            boolean colorEnabled, int r1, int g1, int b1, int r2, int g2, int b2) {

        if (!colorEnabled) {
            System.out.println();
            for (String line : lines) {
                System.out.println(line);
            }
            System.out.println("  " + subtitle + " Final Score: " + score);
            return;
        }

        int frames = 18;
        System.out.println();
        System.out.print(HIDE_CURSOR);
        try {
            for (int f = 0; f < frames; f++) {
                StringBuilder sb = new StringBuilder(2048);
                sb.append(SYNC_BEGIN);
                if (f > 0) {
                    sb.append("\033[").append(lines.length + 2).append("A");
                }
                for (int i = 0; i < lines.length; i++) {
                    sb.append(renderWaveLine(lines[i], f * 0.45 + i * 0.35, r1, g1, b1, r2, g2, b2));
                    sb.append(CLEAR_EOL).append('\n');
                }
                sb.append("\n  \033[1;97m").append(subtitle)
                  .append("  \033[1;93mFinal Score: ").append(score).append(RESET)
                  .append(CLEAR_EOL).append('\n');
                sb.append(SYNC_END);

                System.out.print(sb.toString());
                System.out.flush();
                if (f < frames - 1) {
                    Thread.sleep(60);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            System.out.print(SHOW_CURSOR + RESET);
            System.out.flush();
        }
    }


    // Color every letter in a line by smoothly blending between two RGB colors using a sine wave.
    // As 'phase' increases each frame, the bright highlight slides across the text like a neon sign.
    private static String renderWaveLine(String line, double phase,
            int r1, int g1, int b1, int r2, int g2, int b2) {

        StringBuilder sb = new StringBuilder(line.length() * 16);
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == ' ') {
                sb.append(' ');
                continue;
            }
            double t = 0.5 + 0.5 * Math.sin(phase + i * 0.22);
            int r = (int) (r1 + (r2 - r1) * t);
            int g = (int) (g1 + (g2 - g1) * t);
            int b = (int) (b1 + (b2 - b1) * t);
            sb.append("\033[1;38;2;").append(r).append(';').append(g).append(';').append(b).append('m')
              .append(ch);
        }
        sb.append(RESET);
        return sb.toString();
    }
}
