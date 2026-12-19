/*
 * WalkerDemo.java
 *
 * This is the Milestone 1 practice program from the lab sheet.
 * It creates two wandering RandomGhosts (ghost1 and ghost2) and one directed
 * Pacman, walks them for 20 steps on the Maze, prints everyone's coordinates
 * after each step, and announces if a ghost lands on the same spot as Pac-Man.
 */
package pacman;

import java.util.Random;

public class WalkerDemo {

    private static final int TOTAL_STEPS = 20;

    // Run a 20-step simulation where Pac-Man follows a preset list of directions
    // and the two ghosts wander randomly around him, checking for collisions each step.
    public static void main(String[] args) {
        Maze maze = new Maze();
        Random rng = new Random(42);

        Pacman pacman = new Pacman(new Position(15, 14));
        RandomGhost ghost1 = new RandomGhost("ghost1", new Position(9, 12), rng);
        RandomGhost ghost2 = new RandomGhost("ghost2", new Position(9, 16), rng);

        Direction[] scriptedMoves = {
            Direction.LEFT, Direction.LEFT, Direction.UP, Direction.UP, Direction.RIGHT,
            Direction.RIGHT, Direction.RIGHT, Direction.UP, Direction.UP, Direction.LEFT,
            Direction.LEFT, Direction.DOWN, Direction.DOWN, Direction.LEFT, Direction.LEFT,
            Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.DOWN, Direction.RIGHT
        };

        System.out.println("=== Milestone 1: Walker Demo (20 Steps) ===");
        System.out.printf("Start -> Pacman: %s | ghost1: %s | ghost2: %s%n",
                pacman.getPosition(), ghost1.getPosition(), ghost2.getPosition());

        // Loop 20 times: move Pac-Man, move both ghosts, print positions, and check crashes.
        for (int step = 1; step <= TOTAL_STEPS; step++) {
            Direction pacDir = scriptedMoves[(step - 1) % scriptedMoves.length];
            pacman.setPendingDirection(pacDir);
            Direction chosenPacMove = pacman.nextMove(maze, null);
            if (chosenPacMove != Direction.NONE) {
                pacman.moveTo(pacman.getPosition().moved(chosenPacMove), chosenPacMove);
            }

            Direction g1Move = ghost1.nextMove(maze, pacman.getPosition());
            if (g1Move != Direction.NONE) {
                ghost1.moveTo(ghost1.getPosition().moved(g1Move), g1Move);
            }

            Direction g2Move = ghost2.nextMove(maze, pacman.getPosition());
            if (g2Move != Direction.NONE) {
                ghost2.moveTo(ghost2.getPosition().moved(g2Move), g2Move);
            }

            System.out.printf("Step %2d -> Pacman: %-8s | ghost1: %-8s | ghost2: %-8s%n",
                    step, pacman.getPosition(), ghost1.getPosition(), ghost2.getPosition());

            if (ghost1.collidesWith(pacman)) {
                System.out.println("  [!] Collision detected: ghost1 shares location with Pacman!");
            }
            if (ghost2.collidesWith(pacman)) {
                System.out.println("  [!] Collision detected: ghost2 shares location with Pacman!");
            }
        }
    }
}
