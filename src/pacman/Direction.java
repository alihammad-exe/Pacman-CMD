/*
 * Direction.java
 *
 * Think of this file as the compass for the whole game.
 * It defines the four ways anyone can move (UP, DOWN, LEFT, RIGHT) plus NONE
 * for standing still. Position uses it to calculate the next square, Pacman uses
 * it to understand your W/A/S/D keys, and Ghosts use it to pick where to go.
 */
package pacman;

public enum Direction {

    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1),
    NONE(0, 0);

    private final int dRow;
    private final int dCol;

    // Each direction stores how much to add to the row and column.
    // Moving UP subtracts 1 from the row because row 0 is at the very top of the screen,
    // while moving RIGHT adds 1 to the column as you go left-to-right.
    Direction(int dRow, int dCol) {
        this.dRow = dRow;
        this.dCol = dCol;
    }


    public int getDRow() {
        return dRow;
    }

    public int getDCol() {
        return dCol;
    }


    // This turns whatever letter the player typed (W, A, S, or D) into a Direction.
    // It grabs the first character, makes it uppercase so lowercase 'w' works too,
    // and returns NONE if the key wasn't a valid move so the game never crashes.
    public static Direction fromInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return NONE;
        }
        char key = Character.toUpperCase(input.trim().charAt(0));
        switch (key) {
            case 'W': return UP;
            case 'S': return DOWN;
            case 'A': return LEFT;
            case 'D': return RIGHT;
            default:  return NONE;
        }
    }


    // This gives back the exact opposite way (like UP -> DOWN, LEFT -> RIGHT).
    // Ghosts use this trick so they don't keep stepping backward and forward
    // on the same two tiles like a broken robot.
    public Direction opposite() {
        switch (this) {
            case UP:    return DOWN;
            case DOWN:  return UP;
            case LEFT:  return RIGHT;
            case RIGHT: return LEFT;
            default:    return NONE;
        }
    }
}
