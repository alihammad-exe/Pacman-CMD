/*
 * ConsoleInput.java
 *
 * Reads single keystrokes (W/A/S/D or Arrow keys) right away in Windows terminals
 * without waiting for you to press Enter. It connects Java to Windows' built-in
 * msvcrt.dll (_kbhit and _getch) using Java 25's Foreign Function API, and Main
 * calls it every frame so steering feels instant.
 */
package pacman;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class ConsoleInput {

    public enum KeyAction {
        NONE,
        UP,
        DOWN,
        LEFT,
        RIGHT,
        QUIT
    }

    private final MethodHandle kbhitHandle;
    private final MethodHandle getchHandle;
    private final boolean nativeReady;

    // Connect to Windows msvcrt.dll once at startup to grab two tiny functions:
    // _kbhit() tells us if a key is waiting, and _getch() reads it without Enter.
    // If we aren't in a real Windows terminal (like piped tests), nativeReady stays false.
    public ConsoleInput() {
        MethodHandle kbhit = null;
        MethodHandle getch = null;
        boolean ready = false;

        boolean isWindows = System.getProperty("os.name", "").toLowerCase().contains("win");
        if (isWindows && System.console() != null) {
            try {
                Linker linker = Linker.nativeLinker();
                SymbolLookup msvcrt = SymbolLookup.libraryLookup("msvcrt", java.lang.foreign.Arena.global());

                kbhit = linker.downcallHandle(
                        msvcrt.find("_kbhit").orElseThrow(),
                        FunctionDescriptor.of(ValueLayout.JAVA_INT)
                );
                getch = linker.downcallHandle(
                        msvcrt.find("_getch").orElseThrow(),
                        FunctionDescriptor.of(ValueLayout.JAVA_INT)
                );
                ready = true;
            } catch (Throwable ignored) {
                ready = false;
            }
        }

        this.kbhitHandle = kbhit;
        this.getchHandle = getch;
        this.nativeReady = ready;
    }


    public boolean isNativeReady() {
        return nativeReady;
    }


    // Check if the player pressed a key without pausing the 60 Hz animation.
    // Arrow keys on Windows send two bytes (0 or 224 followed by 72/80/75/77),
    // so when we see 0 or 224 we read the second byte to know which arrow was pressed.
    public KeyAction pollKey() {
        if (!nativeReady) {
            return KeyAction.NONE;
        }

        try {
            int hit = (int) kbhitHandle.invokeExact();
            if (hit == 0) {
                return KeyAction.NONE;
            }

            int ch = (int) getchHandle.invokeExact();
            if (ch == 0 || ch == 224) {
                int ext = (int) getchHandle.invokeExact();
                switch (ext) {
                    case 72: return KeyAction.UP;
                    case 80: return KeyAction.DOWN;
                    case 75: return KeyAction.LEFT;
                    case 77: return KeyAction.RIGHT;
                    default: return KeyAction.NONE;
                }
            }

            if (ch == 27 || ch == 'q' || ch == 'Q') {
                return KeyAction.QUIT;
            }

            switch (Character.toUpperCase((char) ch)) {
                case 'W': return KeyAction.UP;
                case 'S': return KeyAction.DOWN;
                case 'A': return KeyAction.LEFT;
                case 'D': return KeyAction.RIGHT;
                default:  return KeyAction.NONE;
            }
        } catch (Throwable ignored) {
            return KeyAction.NONE;
        }
    }


    // Convert a KeyAction into a Direction enum so World knows which way to steer Pac-Man.
    public static Direction toDirection(KeyAction action) {
        switch (action) {
            case UP:    return Direction.UP;
            case DOWN:  return Direction.DOWN;
            case LEFT:  return Direction.LEFT;
            case RIGHT: return Direction.RIGHT;
            default:    return Direction.NONE;
        }
    }
}
