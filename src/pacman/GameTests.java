/*
 * GameTests.java
 *
 * A built-in self-test file that checks all the core rules of our game without
 * needing any extra testing libraries. It tests Maze, World, Pacman, Ghost,
 * scoring, losing 3 lives, winning the game, and WalkerDemo.
 */
package pacman;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

public class GameTests {

    private static int passed = 0;

    // Run each test one by one; if any assertion fails, Java stops and tells us why.
    public static void main(String[] args) {
        testMazeDimensionsAndConnectivity();
        testPacmanBlockedByWall();
        testDotEatingAndScoring();
        testMultiLifeCollisionAndGameOver();
        testWinConditionWhenAllDotsEaten();
        testWalkerDemoRunsCleanly();

        System.out.println("ALL " + passed + " TESTS PASSED!");
    }


    // Check that the maze is 21x29, has solid '#' walls all around the outside,
    // keeps spawn spots open, and lets Pac-Man reach every single '.' dot on the map.
    private static void testMazeDimensionsAndConnectivity() {
        Maze maze = new Maze();
        assertTrue(maze.getRows() == 21 && maze.getCols() == 29, "Maze should be 21x29");

        for (int c = 0; c < maze.getCols(); c++) {
            assertTrue(maze.isWall(new Position(0, c)), "Top border must be wall");
            assertTrue(maze.isWall(new Position(maze.getRows() - 1, c)), "Bottom border must be wall");
        }
        for (int r = 0; r < maze.getRows(); r++) {
            assertTrue(maze.isWall(new Position(r, 0)), "Left border must be wall");
            assertTrue(maze.isWall(new Position(r, maze.getCols() - 1)), "Right border must be wall");
        }

        Position pacSpawn = new Position(15, 14);
        assertTrue(!maze.isWall(pacSpawn), "Pacman spawn must be open");
        assertTrue(!maze.isWall(new Position(9, 12)), "Ghost 1 spawn must be open");
        assertTrue(!maze.isWall(new Position(9, 14)), "Ghost 2 spawn must be open");
        assertTrue(!maze.isWall(new Position(9, 16)), "Ghost 3 spawn must be open");

        Set<Position> visited = bfsReachable(maze, pacSpawn);
        assertTrue(visited.contains(new Position(9, 14)), "Ghost house must be reachable");

        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                Position p = new Position(r, c);
                if (maze.hasDot(p)) {
                    assertTrue(visited.contains(p), "Every dot must be reachable: " + p);
                }
            }
        }
        pass("testMazeDimensionsAndConnectivity");
    }


    // Explore every walkable square starting from Pac-Man's spawn (like pouring water
    // into the maze) so we can prove no dot is trapped behind closed walls.
    private static Set<Position> bfsReachable(Maze maze, Position start) {
        Set<Position> visited = new HashSet<>();
        Queue<Position> queue = new LinkedList<>();
        visited.add(start);
        queue.add(start);

        Direction[] dirs = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };
        while (!queue.isEmpty()) {
            Position curr = queue.poll();
            for (Direction d : dirs) {
                Position next = curr.moved(d);
                if (!maze.isWall(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return visited;
    }


    // Try walking straight UP into the wall above Pac-Man's spawn and confirm he doesn't move.
    private static void testPacmanBlockedByWall() {
        World world = new World(new Random(1));
        Position start = world.getPacman().getPosition();
        world.step(Direction.UP);
        assertTrue(world.getPacman().getPosition().equals(start), "Pacman should not walk into wall");
        pass("testPacmanBlockedByWall");
    }


    // Step onto a '.' dot and confirm your score goes up by 10 and dots left drops by 1.
    private static void testDotEatingAndScoring() {
        World world = new World(new Random(2));
        int dotsBefore = world.getMaze().getRemainingDots();
        world.step(Direction.LEFT);
        assertTrue(world.getScore() == 10, "Score should increase by 10 after eating one dot");
        assertTrue(world.getMaze().getRemainingDots() == dotsBefore - 1, "Dots left should decrement by 1");
        pass("testDotEatingAndScoring");
    }


    // Drop a ghost onto Pac-Man's tile 3 times in a row to test the full life system:
    // lives should go 3 -> 2 -> 1 -> 0, respawning after hits 1 & 2 and ending on hit 3.
    private static void testMultiLifeCollisionAndGameOver() {
        World world = new World(new Random(3));
        Ghost firstGhost = world.getGhosts().get(0);

        for (int expectedLives = 2; expectedLives >= 0; expectedLives--) {
            firstGhost.moveTo(world.getPacman().getPosition(), Direction.NONE);
            world.step(Direction.NONE);
            assertTrue(world.getLives() == expectedLives, "Lives should equal " + expectedLives);

            if (expectedLives > 0) {
                assertTrue(world.getState() == World.GameState.RUNNING, "Game should still be running");
                assertTrue(world.getPacman().getPosition().equals(world.getPacman().getSpawnPosition()),
                        "Pacman should respawn after non-fatal hit");
            } else {
                assertTrue(world.getState() == World.GameState.LOST, "Game should be LOST at 0 lives");
            }
        }
        pass("testMultiLifeCollisionAndGameOver");
    }


    // Clear every dot except one right next to Pac-Man, eat that last dot, and confirm WON state.
    private static void testWinConditionWhenAllDotsEaten() {
        World world = new World(new Random(4));
        Maze maze = world.getMaze();
        Position targetDot = world.getPacman().getPosition().moved(Direction.LEFT);

        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                Position p = new Position(r, c);
                if (!p.equals(targetDot)) {
                    maze.clearTile(p);
                }
            }
        }

        assertTrue(maze.getRemainingDots() == 1, "Exactly 1 dot should remain");
        world.step(Direction.LEFT);
        assertTrue(world.getState() == World.GameState.WON, "World should transition to WON");
        pass("testWinConditionWhenAllDotsEaten");
    }


    // Run Milestone 1's WalkerDemo to make sure it finishes all 20 steps without any errors.
    private static void testWalkerDemoRunsCleanly() {
        WalkerDemo.main(new String[0]);
        pass("testWalkerDemoRunsCleanly");
    }


    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void pass(String testName) {
        passed++;
        System.out.println("[PASS] " + testName);
    }
}
