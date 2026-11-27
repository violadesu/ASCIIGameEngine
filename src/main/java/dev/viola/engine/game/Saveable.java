package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * Contract for state that can be persisted. The engine does not pick a format;
 * implementations write whatever they need to the provided streams.
 */
public interface Saveable {

    void save(DataOutput out) throws IOException;

    void load(DataInput in) throws IOException;
}
