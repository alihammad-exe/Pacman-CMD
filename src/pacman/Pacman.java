/*
 * Pacman.java
 *
 * This is the hero you control ('P').
 * It extends Walker and works with Main/World (which tell it which key you pressed)
 * and Maze (to make sure you can't walk straight through a '#' wall).
 */
package pacman;

public class Pacman extends Walker {

    private Direction pendingDirection;

    // Create Pac-Man at his starting spot with the letter 'P'.
    public Pacman(Position spawnPosition) {
        super("Pacman", 'P', spawnPosition);
        this.pendingDirection = Direction.NONE;
    }


    // Save the direction the player just pressed so nextMove() can test it on this turn.
    public void setPendingDirection(Direction dir) {
        this.pendingDirection = (dir != null) ? dir : Direction.NONE;
    }


    // Decide if Pac-Man can actually take the step the player asked for.
    // We peek at the square one step ahead—if it's a '#' wall, we return NONE so
    // Pac-Man stays safely in place instead of walking into the wall.
    @Override
    public Direction nextMove(Maze maze, Position target) {
        if (pendingDirection == Direction.NONE) {
            return Direction.NONE;
        }
        Position candidate = this.position.moved(pendingDirection);
        if (maze != null && maze.isWall(candidate)) {
            return Direction.NONE;
        }
        return pendingDirection;
    }
}
