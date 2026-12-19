/*
 * Ghost.java
 *
 * This is the shared parent class for all enemy guardians ('G').
 * RandomGhost and ChaserGhost both build on top of it. Its main job is looking
 * around at the 4 neighboring squares and filtering out any walls or backwards
 * turns so the ghosts glide smoothly down hallways.
 */
package pacman;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Ghost extends Walker {

    protected final Random rng;
    protected final String ansiColor;

    // Set up a ghost with a name, starting spot, display color, and a Random generator.
    // Passing Random in from outside makes it easy to repeat exact runs during testing.
    public Ghost(String name, Position spawnPosition, String ansiColor, Random rng) {
        super(name, 'G', spawnPosition);
        this.ansiColor = ansiColor;
        this.rng = rng;
    }


    public Ghost(String name, Position spawnPosition, Random rng) {
        this(name, spawnPosition, "\033[91m", rng);
    }


    public String getAnsiColor() {
        return ansiColor;
    }


    // Find all open directions the ghost can step into from where it's standing.
    // First we check UP, DOWN, LEFT, and RIGHT to see which ones aren't walls.
    // Then, if there's more than one open way, we drop the backward direction so the
    // ghost keeps moving forward instead of awkwardly bouncing back and forth.
    protected List<Direction> getPreferredDirections(Maze maze) {
        List<Direction> allValid = new ArrayList<>();
        Direction[] cardinals = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };

        for (Direction dir : cardinals) {
            Position next = this.position.moved(dir);
            if (maze == null || !maze.isWall(next)) {
                allValid.add(dir);
            }
        }

        if (allValid.size() > 1 && this.lastDirection != Direction.NONE) {
            Direction backward = this.lastDirection.opposite();
            List<Direction> forwardOnly = new ArrayList<>();
            for (Direction dir : allValid) {
                if (dir != backward) {
                    forwardOnly.add(dir);
                }
            }
            if (!forwardOnly.isEmpty()) {
                return forwardOnly;
            }
        }

        return allValid;
    }
}
