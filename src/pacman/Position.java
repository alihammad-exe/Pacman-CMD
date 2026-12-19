/*
 * Position.java
 *
 * This is a simple (row, col) address on the game board—just like a seat number
 * in a movie theater. Almost every file uses it: Walkers store where they are
 * standing, Maze checks what's on a square, and World checks if two characters
 * landed on the same spot.
 */
package pacman;

import java.util.Objects;

public final class Position {

    private final int row;
    private final int col;

    // Save the row and column when a Position is created.
    // Because both numbers are marked 'final', a Position can never be changed by
    // mistake—if someone moves, we just make a new Position for their new spot.
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }


    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }


    // Create a new Position that is one step away in the given direction.
    // It works by adding the direction's row/column shift to our current spot,
    // which lets us check if the next tile is a wall before actually moving there.
    public Position moved(Direction dir) {
        return new Position(this.row + dir.getDRow(), this.col + dir.getDCol());
    }


    // Measure how many grid steps apart two spots are (ignoring walls).
    // It adds up the up-down difference and the left-right difference, which is
    // how the chasing ghosts figure out which turn brings them closer to Pac-Man.
    public int manhattanDistance(Position other) {
        return Math.abs(this.row - other.row) + Math.abs(this.col - other.col);
    }


    // Java needs equals() and hashCode() so we can ask "is ghostPos.equals(pacPos)?"
    // Instead of comparing memory addresses, this compares the actual row and col numbers.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Position)) return false;
        Position other = (Position) obj;
        return this.row == other.row && this.col == other.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
