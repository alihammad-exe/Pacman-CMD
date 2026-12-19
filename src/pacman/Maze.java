/*
 * Maze.java
 *
 * This file builds and stores the 21x29 Pac-Man map made of '#' walls, '.' dots,
 * and ' ' empty spaces. Instead of typing out 600+ characters by hand, it draws
 * symmetric walls with helper methods. Walkers ask it where walls are, and World
 * asks it to remove dots as Pac-Man eats them.
 */
package pacman;

public class Maze {

    public static final char WALL = '#';
    public static final char DOT = '.';
    public static final char EMPTY = ' ';

    public static final int DEFAULT_ROWS = 21;
    public static final int DEFAULT_COLS = 29;

    private final int rows;
    private final int cols;
    private final char[][] grid;
    private int remainingDots;

    // Create the standard 21x29 maze right out of the box.
    public Maze() {
        this(DEFAULT_ROWS, DEFAULT_COLS);
    }


    public Maze(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new char[rows][cols];
        buildProgrammaticMaze();
    }


    // Build the entire maze in three steps: first fill every square with a '.' dot,
    // then stamp '#' walls around the outer edge and mirrored inner hallways, and
    // finally count how many dots are left on the board so we know when the player wins.
    private void buildProgrammaticMaze() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = DOT;
            }
        }

        buildOuterBorder();

        // Top section: mirrored corner blocks and a center pillar.
        addVerticalWall(14, 1, 3);
        addSymmetricHWall(2, 2, 5);
        addSymmetricHWall(2, 7, 11);

        addSymmetricHWall(4, 2, 5);
        addSymmetricVWall(7, 4, 8);
        addSymmetricHWall(6, 8, 10);
        addHorizontalWall(5, 11, 17);
        addVerticalWall(14, 5, 6);

        // Middle side hallways and side pockets.
        addSymmetricHWall(6, 2, 4);
        addSymmetricHWall(10, 2, 4);
        addSymmetricVWall(5, 8, 12);

        // Center ghost house with a wide doorway at the top (cols 13..15) so ghosts can walk out.
        addHorizontalWall(8, 10, 12);
        addHorizontalWall(8, 16, 18);
        addVerticalWall(10, 8, 11);
        addVerticalWall(18, 8, 11);
        addHorizontalWall(11, 10, 18);
        clearRect(9, 11, 10, 17);

        // Bottom hallways around Pac-Man's starting spot (15, 14).
        addHorizontalWall(13, 10, 18);
        addVerticalWall(14, 13, 14);
        addSymmetricVWall(7, 12, 16);
        addSymmetricHWall(14, 2, 4);
        addSymmetricHWall(16, 3, 5);
        addSymmetricHWall(16, 9, 12);
        addSymmetricHWall(18, 2, 11);
        addVerticalWall(14, 17, 18);

        recountDots();
    }


    // Put '#' walls along the top, bottom, left, and right edges so nobody can walk off the map.
    private void buildOuterBorder() {
        addHorizontalWall(0, 0, cols - 1);
        addHorizontalWall(rows - 1, 0, cols - 1);
        addVerticalWall(0, 0, rows - 1);
        addVerticalWall(cols - 1, 0, rows - 1);
    }


    // Draw a flat horizontal line of '#' walls on one row between startCol and endCol.
    private void addHorizontalWall(int row, int startCol, int endCol) {
        if (row < 0 || row >= rows) return;
        for (int c = Math.max(0, startCol); c <= Math.min(cols - 1, endCol); c++) {
            grid[row][c] = WALL;
        }
    }


    // Draw a straight vertical line of '#' walls down one column between startRow and endRow.
    private void addVerticalWall(int col, int startRow, int endRow) {
        if (col < 0 || col >= cols) return;
        for (int r = Math.max(0, startRow); r <= Math.min(rows - 1, endRow); r++) {
            grid[r][col] = WALL;
        }
    }


    // Draw a horizontal wall on the left side and automatically copy its mirror image
    // onto the right side using (cols - 1 - col) so the map stays symmetric.
    private void addSymmetricHWall(int row, int startCol, int endCol) {
        addHorizontalWall(row, startCol, endCol);
        addHorizontalWall(row, cols - 1 - endCol, cols - 1 - startCol);
    }


    // Draw a vertical wall on the left side and mirror it onto the right side too.
    private void addSymmetricVWall(int col, int startRow, int endRow) {
        addVerticalWall(col, startRow, endRow);
        addVerticalWall(cols - 1 - col, startRow, endRow);
    }


    // Wipe a rectangular box clean into empty ' ' spaces (used inside the ghost house
    // so there aren't any dots sitting underneath the ghosts).
    private void clearRect(int r1, int c1, int r2, int c2) {
        for (int r = Math.max(0, r1); r <= Math.min(rows - 1, r2); r++) {
            for (int c = Math.max(0, c1); c <= Math.min(cols - 1, c2); c++) {
                grid[r][c] = EMPTY;
            }
        }
    }


    // Walk through the whole 2D grid once and count every '.' dot we find.
    private void recountDots() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == DOT) {
                    count++;
                }
            }
        }
        this.remainingDots = count;
    }


    // Check if a position is a '#' wall or outside the grid boundaries.
    // Treating out-of-bounds as a wall guarantees nobody ever crashes with an array error.
    public boolean isWall(Position pos) {
        int r = pos.getRow();
        int c = pos.getCol();
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            return true;
        }
        return grid[r][c] == WALL;
    }


    // Check if there is still an uneaten '.' dot sitting on this square.
    public boolean hasDot(Position pos) {
        int r = pos.getRow();
        int c = pos.getCol();
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            return false;
        }
        return grid[r][c] == DOT;
    }


    // Eat a dot at this spot: turn the '.' into a ' ' space, subtract 1 from remainingDots,
    // and return true so World knows to add 10 points to the score.
    public boolean eatDot(Position pos) {
        if (!hasDot(pos)) {
            return false;
        }
        grid[pos.getRow()][pos.getCol()] = EMPTY;
        remainingDots--;
        return true;
    }


    // Erase a dot from a starting tile (like Pac-Man's spawn) before the game begins.
    public void clearTile(Position pos) {
        if (hasDot(pos)) {
            grid[pos.getRow()][pos.getCol()] = EMPTY;
            remainingDots--;
        }
    }


    public char getTile(int row, int col) {
        return grid[row][col];
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getRemainingDots() {
        return remainingDots;
    }

    public boolean isAllDotsEaten() {
        return remainingDots == 0;
    }
}
