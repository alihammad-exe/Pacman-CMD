/*
 * RandomGhost.java
 *
 * A ghost that wanders around by picking any open hallway at random.
 * WalkerDemo uses two of these for the Milestone 1 wandering test, and it shares
 * the same Ghost parent class as ChaserGhost.
 */
package pacman;

import java.util.List;
import java.util.Random;

public class RandomGhost extends Ghost {

    public RandomGhost(String name, Position spawnPosition, Random rng) {
        super(name, spawnPosition, rng);
    }

    public RandomGhost(String name, Position spawnPosition, String ansiColor, Random rng) {
        super(name, spawnPosition, ansiColor, rng);
    }


    // Ask Ghost for all open non-wall directions, then roll a random number to pick one.
    // If the ghost is somehow boxed in on all four sides, return NONE so it stays put.
    @Override
    public Direction nextMove(Maze maze, Position target) {
        List<Direction> options = getPreferredDirections(maze);
        if (options.isEmpty()) {
            return Direction.NONE;
        }
        return options.get(rng.nextInt(options.size()));
    }
}
