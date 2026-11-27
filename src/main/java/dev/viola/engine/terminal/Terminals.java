package dev.viola.engine.terminal;

/** Platform-aware terminal construction. */
public final class Terminals {

    private Terminals() {
    }

    public static Terminal create() {
        boolean vt = Win32.enableVtOutput();
        boolean raw = Win32.enableRawInput();
        if (!vt || !raw) {
            System.err.println("[ascii-engine] Win32 console setup incomplete; "
                    + "run with --enable-native-access=ALL-UNNAMED inside Windows Terminal / cmd.");
        }
        return new AnsiTerminal();
    }
}
