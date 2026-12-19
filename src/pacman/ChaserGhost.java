/*
 * ChaserGhost.java
 *
 * A smart ghost that actively hunts a target (Pac-Man) through the maze.
 * World uses three of these (Blinky, Pinky, and Inky). Because both RandomGhost
 * and ChaserGhost extend Ghost, World can call nextMove() on any ghost without
 * worrying about which brain it uses.
 */
package pacman;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChaserGhost extends Ghost {

    public ChaserGhost(String name, Position spawnPosition, Random rng) {
        super(name, spawnPosition, rng);
    }

    public ChaserGhost(String name, Position spawnPosition, String ansiColor, Random rng) {
        super(name, spawnPosition, ansiColor, rng);
    }


    // Look at every open direction and measure which one lands closest to the target.
    // We loop through all valid steps, track the shortest Manhattan distance we find,
    // and if two paths tie for best, we pick randomly between them so the ghost
    // doesn't always take the exact same predictable corner.
    @Override
    public Direction nextMove(Maze maze, Position target) {
        List<Direction> options = getPreferredDirections(maze);
        if (options.isEmpty()) {
            return Direction.NONE;
        }
        if (target == null) {
            return options.get(rng.nextInt(options.size()));
        }

        int bestDist = Integer.MAX_VALUE;
        List<Direction> bestMoves = new ArrayList<>();

        for (Direction dir : options) {
            int dist = this.position.moved(dir).manhattanDistance(target);
            if (dist < bestDist) {
                bestDist = dist;
                bestMoves.clear();
                bestMoves.add(dir);
            } else if (dist == bestDist) {
                bestMoves.add(dir);
            }
        }

        return bestMoves.get(rng.nextInt(bestMoves.size()));
    }
}
