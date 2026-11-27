package dev.viola.engine.terminal;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;

/**
 * Thin FFM bindings to the handful of Win32 console calls the engine needs:
 * switch stdin to raw input, enable VT output, and read the window size.
 *
 * <p>If the FFM downcalls cannot be resolved (non-Windows host, or the JVM was
 * started without {@code --enable-native-access}), {@link #isAvailable()}
 * returns false and callers fall back to line mode.
 */
public final class Win32 {

    private static final int STD_INPUT_HANDLE = -10;
    private static final int STD_OUTPUT_HANDLE = -11;

    private static final int ENABLE_PROCESSED_INPUT = 0x0001;
    private static final int ENABLE_LINE_INPUT = 0x0002;
    private static final int ENABLE_ECHO_INPUT = 0x0004;
    private static final int ENABLE_VIRTUAL_TERMINAL_INPUT = 0x0200;

    private static final int ENABLE_PROCESSED_OUTPUT = 0x0001;
    private static final int ENABLE_VIRTUAL_TERMINAL_PROCESSING = 0x0004;

    private static final MemoryLayout COORD = MemoryLayout.structLayout(
            ValueLayout.JAVA_SHORT.withName("X"),
            ValueLayout.JAVA_SHORT.withName("Y")
    ).withName("COORD");

    private static final MemoryLayout SMALL_RECT = MemoryLayout.structLayout(
            ValueLayout.JAVA_SHORT.withName("Left"),
            ValueLayout.JAVA_SHORT.withName("Top"),
            ValueLayout.JAVA_SHORT.withName("Right"),
            ValueLayout.JAVA_SHORT.withName("Bottom")
    ).withName("SMALL_RECT");

    private static final MemoryLayout SCREEN_BUFFER_INFO = MemoryLayout.structLayout(
            COORD.withName("dwSize"),
            COORD.withName("dwCursorPosition"),
            ValueLayout.JAVA_SHORT.withName("wAttributes"),
            SMALL_RECT.withName("srWindow"),
            COORD.withName("dwMaximumWindowSize")
    ).withName("CONSOLE_SCREEN_BUFFER_INFO");

    private static final VarHandle SR_LEFT = varHandle("Left");
    private static final VarHandle SR_TOP = varHandle("Top");
    private static final VarHandle SR_RIGHT = varHandle("Right");
    private static final VarHandle SR_BOTTOM = varHandle("Bottom");

    private static final MethodHandle GET_STD_HANDLE;
    private static final MethodHandle GET_CONSOLE_MODE;
    private static final MethodHandle SET_CONSOLE_MODE;
    private static final MethodHandle GET_SCREEN_BUFFER_INFO;

    private static final boolean AVAILABLE;

    private static int savedInputMode = -1;
    private static int savedOutputMode = -1;
    private static MemorySegment stdinHandle;
    private static MemorySegment stdoutHandle;

    static {
        MethodHandle std = null;
        MethodHandle getMode = null;
        MethodHandle setMode = null;
        MethodHandle getInfo = null;
        boolean ok = false;
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup lookup = linker.defaultLookup();
            if (lookup.find("GetStdHandle").isEmpty()) {
                lookup = SymbolLookup.libraryLookup("kernel32.dll", Arena.global());
            }
            std = linker.downcallHandle(lookup.find("GetStdHandle").orElseThrow(),
                    FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.JAVA_INT));
            getMode = linker.downcallHandle(lookup.find("GetConsoleMode").orElseThrow(),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
            setMode = linker.downcallHandle(lookup.find("SetConsoleMode").orElseThrow(),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));
            getInfo = linker.downcallHandle(lookup.find("GetConsoleScreenBufferInfo").orElseThrow(),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
            ok = true;
        } catch (Throwable t) {
            // Fall through: host is not a Windows console or native access is denied.
        }
        GET_STD_HANDLE = std;
        GET_CONSOLE_MODE = getMode;
        SET_CONSOLE_MODE = setMode;
        GET_SCREEN_BUFFER_INFO = getInfo;
        AVAILABLE = ok;
    }

    private Win32() {
    }

    private static VarHandle varHandle(String field) {
        return SCREEN_BUFFER_INFO.varHandle(
                MemoryLayout.PathElement.groupElement("srWindow"),
                MemoryLayout.PathElement.groupElement(field));
    }

    public static boolean isAvailable() {
        return AVAILABLE;
    }

    public static boolean enableVtOutput() {
        if (!AVAILABLE) {
            return false;
        }
        try {
            MemorySegment out = stdout();
            if (invalid(out)) {
                return false;
            }
            if (savedOutputMode < 0) {
                int current = readMode(out);
                if (current < 0) {
                    return false;
                }
                savedOutputMode = current;
            }
            int mode = savedOutputMode | ENABLE_PROCESSED_OUTPUT | ENABLE_VIRTUAL_TERMINAL_PROCESSING;
            return ((int) SET_CONSOLE_MODE.invoke(out, mode)) != 0;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean enableRawInput() {
        if (!AVAILABLE) {
            return false;
        }
        try {
            MemorySegment in = stdin();
            if (invalid(in)) {
                return false;
            }
            int current = readMode(in);
            if (current < 0) {
                return false;
            }
            savedInputMode = current;
            int mode = current & ~(ENABLE_LINE_INPUT | ENABLE_ECHO_INPUT | ENABLE_PROCESSED_INPUT);
            mode |= ENABLE_VIRTUAL_TERMINAL_INPUT;
            return ((int) SET_CONSOLE_MODE.invoke(in, mode)) != 0;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Visible window size as {columns, rows}, or null if unknown. */
    public static int[] getWindowSize() {
        if (!AVAILABLE) {
            return null;
        }
        try {
            MemorySegment out = stdout();
            if (invalid(out)) {
                return null;
            }
            try (Arena arena = Arena.ofConfined()) {
                MemorySegment info = arena.allocate(SCREEN_BUFFER_INFO);
                if (((int) GET_SCREEN_BUFFER_INFO.invoke(out, info)) == 0) {
                    return null;
                }
                int left = (short) SR_LEFT.get(info);
                int top = (short) SR_TOP.get(info);
                int right = (short) SR_RIGHT.get(info);
                int bottom = (short) SR_BOTTOM.get(info);
                int w = right - left + 1;
                int h = bottom - top + 1;
                if (w <= 0 || h <= 0) {
                    return null;
                }
                return new int[]{w, h};
            }
        } catch (Throwable t) {
            return null;
        }
    }

    public static void restoreAll() {
        if (!AVAILABLE) {
            return;
        }
        try {
            if (savedInputMode >= 0 && stdinHandle != null && !invalid(stdinHandle)) {
                SET_CONSOLE_MODE.invoke(stdinHandle, savedInputMode);
                savedInputMode = -1;
            }
            if (savedOutputMode >= 0 && stdoutHandle != null && !invalid(stdoutHandle)) {
                SET_CONSOLE_MODE.invoke(stdoutHandle, savedOutputMode);
                savedOutputMode = -1;
            }
        } catch (Throwable ignored) {
            // Nothing useful to do if restore fails during shutdown.
        }
    }

    private static MemorySegment stdin() {
        if (stdinHandle == null) {
            stdinHandle = callGetStdHandle(STD_INPUT_HANDLE);
        }
        return stdinHandle;
    }

    private static MemorySegment stdout() {
        if (stdoutHandle == null) {
            stdoutHandle = callGetStdHandle(STD_OUTPUT_HANDLE);
        }
        return stdoutHandle;
    }

    private static MemorySegment callGetStdHandle(int which) {
        try {
            return (MemorySegment) GET_STD_HANDLE.invoke(which);
        } catch (Throwable t) {
            return MemorySegment.NULL;
        }
    }

    private static int readMode(MemorySegment handle) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment ptr = arena.allocate(ValueLayout.JAVA_INT);
            if (((int) GET_CONSOLE_MODE.invoke(handle, ptr)) == 0) {
                return -1;
            }
            return ptr.get(ValueLayout.JAVA_INT, 0);
        } catch (Throwable t) {
            return -1;
        }
    }

    private static boolean invalid(MemorySegment handle) {
        long addr = handle.address();
        return addr == 0L || addr == -1L;
    }
}
