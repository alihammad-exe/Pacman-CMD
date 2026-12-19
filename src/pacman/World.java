/*
 * World.java
 *
 * This is the main game brain that ties everything together.
 * It holds the Maze, Pacman, and the 3 chasing Guardians (Blinky, Pinky, Inky),
 * keeps track of your score, 3 lives, and dot streak, and builds the colorful
 * board string that Main prints on screen every frame.
 */
package pacman;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class World {

    public enum GameState {
        RUNNING,
        WON,
        LOST
    }

    public static final int POINTS_PER_DOT = 10;
    public static final int INITIAL_LIVES = 3;

    // ANSI color codes that let us paint text in different colors in modern terminals.
    private static final String RESET = "\033[0m";
    private static final String GREEN = "\033[92m";
    private static final String BOLD_GREEN = "\033[1;92m";
    private static final String BLUE = "\033[94m";
    private static final String BOLD_BLUE = "\033[1;94m";
    private static final String YELLOW = "\033[93m";
    private static final String BOLD_YELLOW = "\033[1;93m";
    private static final String BOLD_RED = "\033[1;91m";
    private static final String BOLD_MAGENTA = "\033[1;95m";
    private static final String CYAN = "\033[36m";
    private static final String BRIGHT_CYAN = "\033[96m";
    private static final String WHITE = "\033[37m";
    private static final String CLEAR_EOL = "\033[K";

    private final Maze maze;
    private final Pacman pacman;
    private final List<Ghost> ghosts;
    private final int totalDots;
    private int score;
    private int lives;
    private int streak;
    private GameState state;
    private String statusMessage;
    private boolean colorEnabled = true;

    public World() {
        this(new Random());
    }


    // Set up a brand-new game: create the 21x29 maze, place Pac-Man near the bottom
    // center, and put all 3 chasing guardians inside the center ghost house.
    public World(Random rng) {
        this.maze = new Maze();
        Position pacmanSpawn = new Position(15, 14);
        this.pacman = new Pacman(pacmanSpawn);
        this.maze.clearTile(pacmanSpawn);
        this.totalDots = this.maze.getRemainingDots();

        this.ghosts = new ArrayList<>();
        this.ghosts.add(new ChaserGhost("Blinky", new Position(9, 14), BOLD_RED, rng));
        this.ghosts.add(new ChaserGhost("Pinky", new Position(9, 12), BOLD_MAGENTA, rng));
        this.ghosts.add(new ChaserGhost("Inky", new Position(9, 16), BOLD_BLUE, rng));

        this.score = 0;
        this.lives = INITIAL_LIVES;
        this.streak = 0;
        this.state = GameState.RUNNING;
        this.statusMessage = "Eat all dots! Blinky, Pinky & Inky are hunting you!";
    }


    // Run one combined turn (move Pac-Man, then move all ghosts).
    // Tests and the simple line-by-line fallback mode call this directly.
    public void step(Direction inputDir) {
        Position prevPacmanPos = pacman.getPosition();
        stepPacman(inputDir);
        if (state == GameState.RUNNING) {
            stepGhosts(prevPacmanPos);
        }
    }


    // Move Pac-Man one step in the requested direction, eat any dot he lands on,
    // update your score/streak, and check if he walked straight into a guardian.
    // Returns true if Pac-Man got caught on this step.
    public boolean stepPacman(Direction inputDir) {
        if (state != GameState.RUNNING) {
            return false;
        }

        statusMessage = "";
        pacman.setPendingDirection(inputDir);
        Direction pacMove = pacman.nextMove(maze, null);
        if (pacMove != Direction.NONE) {
            pacman.moveTo(pacman.getPosition().moved(pacMove), pacMove);
        }

        if (maze.eatDot(pacman.getPosition())) {
            score += POINTS_PER_DOT;
            streak++;
            statusMessage = streak >= 5
                    ? "+10 pts! (Streak x" + streak + ")"
                    : "+10 pts!";
            if (maze.isAllDotsEaten()) {
                state = GameState.WON;
                statusMessage = "YOU WIN! All dots eaten!";
                return false;
            }
        } else if (pacMove != Direction.NONE) {
            streak = 0;
        }

        if (hasDirectCollision()) {
            handlePlayerHit();
            return true;
        }
        return false;
    }


    // Move each of the 3 guardians one step toward its target and check two kinds of
    // crashes: landing on Pac-Man's square, or swapping places head-on in a hallway.
    public boolean stepGhosts(Position prevPacmanPos) {
        if (state != GameState.RUNNING) {
            return false;
        }

        for (int i = 0; i < ghosts.size(); i++) {
            Ghost ghost = ghosts.get(i);
            Position prevGhostPos = ghost.getPosition();
            Position target = getTargetForGhost(i);
            Direction ghostMove = ghost.nextMove(maze, target);
            if (ghostMove != Direction.NONE) {
                ghost.moveTo(ghost.getPosition().moved(ghostMove), ghostMove);
            }

            boolean sameTile = ghost.collidesWith(pacman);
            boolean swappedTiles = prevPacmanPos != null
                    && ghost.getPosition().equals(prevPacmanPos)
                    && prevGhostPos.equals(pacman.getPosition());

            if (sameTile || swappedTiles) {
                handlePlayerHit();
                return true;
            }
        }
        return false;
    }


    // Give each guardian a slightly different target so they spread out and trap
    // Pac-Man instead of clumping onto one tile: Blinky aims straight at Pac-Man,
    // Pinky aims 2 steps ahead of him, and Inky flanks 2 steps behind him.
    private Position getTargetForGhost(int index) {
        Position pacPos = pacman.getPosition();
        Direction pacDir = pacman.getLastDirection();
        if (index == 1 && pacDir != Direction.NONE) {
            return pacPos.moved(pacDir).moved(pacDir);
        }
        if (index == 2 && pacDir != Direction.NONE) {
            return pacPos.moved(pacDir.opposite()).moved(pacDir.opposite());
        }
        return pacPos;
    }


    // Check if the square one step in 'dir' is open (used by the 60 Hz loop
    // so early corner turns fire the instant an opening appears).
    public boolean canPacmanMove(Direction dir) {
        if (dir == null || dir == Direction.NONE) {
            return false;
        }
        return !maze.isWall(pacman.getPosition().moved(dir));
    }


    // Check whether any guardian is standing on the exact same square as Pac-Man.
    private boolean hasDirectCollision() {
        for (Ghost ghost : ghosts) {
            if (ghost.collidesWith(pacman)) {
                return true;
            }
        }
        return false;
    }


    // Subtract 1 life when a guardian catches Pac-Man. If that was the last life,
    // mark the game LOST; otherwise send everyone back to their starting spots.
    private void handlePlayerHit() {
        lives--;
        streak = 0;
        if (lives <= 0) {
            lives = 0;
            state = GameState.LOST;
            statusMessage = "GAME OVER! A ghost caught Pacman.";
        } else {
            pacman.resetToSpawn();
            for (Ghost ghost : ghosts) {
                ghost.resetToSpawn();
            }
            statusMessage = "Caught by a ghost! Lives left: " + lives + ". Respawning...";
        }
    }


    public String render() {
        return render(0);
    }


    // Draw the entire game frame into one String: the "OOP Lab Project" subtitle,
    // the green HUD bar with a spinning | / - \ icon, score, blue life icons, a
    // [####......] progress bar, and the 21x29 maze with animated characters.
    public String render(int animTick) {
        int eaten = totalDots - maze.getRemainingDots();
        int pct = (totalDots > 0) ? (eaten * 100) / totalDots : 100;
        char[] spinChars = { '|', '/', '-', '\\' };
        char spin = spinChars[(animTick / 6) % spinChars.length];

        int filled = pct / 10;
        StringBuilder bar = new StringBuilder(12);
        bar.append('[');
        for (int i = 0; i < 10; i++) {
            bar.append(i < filled ? '#' : '.');
        }
        bar.append(']');

        StringBuilder lifeIcons = new StringBuilder();
        for (int i = 0; i < lives; i++) {
            lifeIcons.append('P');
            if (i < lives - 1) lifeIcons.append(' ');
        }
        if (lives == 0) {
            lifeIcons.append('-');
        }

        StringBuilder sb = new StringBuilder(4096);
        sb.append(c(CYAN)).append("       ~*~  ").append(c(GREEN)).append("OOP Lab Project").append(c(CYAN)).append("  ~*~").append(eol()).append('\n');
        sb.append(c(GREEN)).append("+=======================================================+").append(c(RESET)).append(eol()).append('\n');
        sb.append(c(BOLD_GREEN)).append(" ").append(spin).append(" PACMAN CMD").append(c(RESET))
          .append(" | ").append(c(GREEN)).append(String.format("Score:%-4d", score)).append(c(RESET))
          .append(" | ").append(c(BLUE)).append("Lives: ").append(c(BOLD_BLUE)).append(String.format("%-5s", lifeIcons)).append(c(RESET))
          .append(" | ").append(c(BRIGHT_CYAN)).append(bar).append(String.format(" %3d%%", pct)).append(c(RESET))
          .append(eol()).append('\n');
        sb.append(c(GREEN)).append("+=======================================================+").append(c(RESET)).append(eol()).append('\n');

        boolean mouthOpen = ((animTick / 8) % 2) == 0;
        boolean ghostAlt = ((animTick / 10) % 2) == 0;
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                sb.append(getColoredCellAt(r, c, mouthOpen, ghostAlt)).append(' ');
            }
            sb.append(eol()).append('\n');
        }

        if (!statusMessage.isEmpty()) {
            sb.append(c(BOLD_GREEN)).append(" * ").append(c(RESET)).append(statusMessage).append(eol()).append('\n');
        } else {
            sb.append(eol()).append('\n');
        }
        return sb.toString();
    }


    private String c(String ansi) {
        return colorEnabled ? ansi : "";
    }

    private String eol() {
        return colorEnabled ? CLEAR_EOL : "";
    }


    // Decide what character and color to draw at square (r, c).
    // Ghosts are drawn on top in bold red/magenta/blue (shimmering G/g), then Pac-Man
    // in bold yellow (chomping between P and < > ^ v), then white walls and cyan dots.
    private String getColoredCellAt(int r, int c, boolean mouthOpen, boolean ghostAlt) {
        Position pos = new Position(r, c);
        for (Ghost ghost : ghosts) {
            if (ghost.getPosition().equals(pos)) {
                char gChar = ghostAlt ? 'G' : 'g';
                return c(ghost.getAnsiColor()) + gChar + c(RESET);
            }
        }
        if (pacman.getPosition().equals(pos)) {
            char pChar = mouthOpen ? getChompChar(pacman.getLastDirection()) : 'P';
            return c(mouthOpen ? BOLD_YELLOW : YELLOW) + pChar + c(RESET);
        }

        char tile = maze.getTile(r, c);
        if (tile == Maze.WALL) {
            return c(WHITE) + tile + c(RESET);
        }
        if (tile == Maze.DOT) {
            return c(CYAN) + tile + c(RESET);
        }
        return " ";
    }


    // Pick the mouth shape that points the way Pac-Man is currently heading.
    private char getChompChar(Direction dir) {
        switch (dir) {
            case RIGHT: return '<';
            case LEFT:  return '>';
            case UP:    return 'v';
            case DOWN:  return '^';
            default:    return 'P';
        }
    }


    public void setColorEnabled(boolean colorEnabled) {
        this.colorEnabled = colorEnabled;
    }

    public boolean isColorEnabled() {
        return colorEnabled;
    }

    public Maze getMaze() {
        return maze;
    }

    public Pacman getPacman() {
        return pacman;
    }

    public List<Ghost> getGhosts() {
        return Collections.unmodifiableList(ghosts);
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public GameState getState() {
        return state;
    }

    public String getStatusMessage() {
        return statusMessage;
    }
}
