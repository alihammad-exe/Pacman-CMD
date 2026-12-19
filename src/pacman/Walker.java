/*
 * Walker.java
 *
 * This is the shared parent blueprint for every moving character in the maze.
 * Both Pacman (controlled by you) and Ghost (controlled by the computer) build
 * on top of this class. World uses it to reset everyone to their starting spots
 * and check when two characters bump into each other.
 */
package pacman;

public abstract class Walker {

    protected Position position;
    protected final Position spawnPosition;
    protected final char symbol;
    protected final String name;
    protected Direction lastDirection;

    // Set up a new character with a name, a letter to draw on screen ('P' or 'G'),
    // and its starting spot. We also save that starting spot forever in spawnPosition
    // so we know where to send them back if Pac-Man gets caught.
    public Walker(String name, char symbol, Position spawnPosition) {
        this.name = name;
        this.symbol = symbol;
        this.spawnPosition = spawnPosition;
        this.position = spawnPosition;
        this.lastDirection = Direction.NONE;
    }


    // Every child class (Pacman, RandomGhost, ChaserGhost) must fill this in.
    // It's how each character decides which way to step next based on the maze.
    public abstract Direction nextMove(Maze maze, Position target);


    // Actually move the character to its new square and remember the direction it came from.
    // Saving lastDirection lets ghosts avoid turning right back around on the next turn.
    public void moveTo(Position nextPosition, Direction dir) {
        this.position = nextPosition;
        this.lastDirection = dir;
    }


    // Put the character right back at its starting square and clear its last direction.
    // World calls this whenever Pac-Man loses a life so everyone resets fairly.
    public void resetToSpawn() {
        this.position = this.spawnPosition;
        this.lastDirection = Direction.NONE;
    }


    // Check if this character is standing on the exact same square as another one.
    public boolean collidesWith(Walker other) {
        return this.position.equals(other.position);
    }


    public Position getPosition() {
        return position;
    }

    public Position getSpawnPosition() {
        return spawnPosition;
    }

    public char getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public Direction getLastDirection() {
        return lastDirection;
    }
}
