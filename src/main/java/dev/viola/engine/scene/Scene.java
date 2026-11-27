package dev.viola.engine.scene;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.game.GameContext;

/**
 * A layer of game state. Scenes are stacked; only the top scene receives input
 * and updates, while every scene still renders (bottom to top). That makes a
 * modal dialog just another scene pushed on top.
 *
 * <p>Rendering happens into two grids: {@link #render} draws the game viewport,
 * {@link #renderHud} draws the separate HUD panel. The HUD grid keeps a fixed
 * cell size even when the game viewport is zoomed.
 */
public abstract class Scene {

    /** When this scene receives {@link #update} calls. */
    public enum UpdatePolicy {
        /** Always updates, even when covered by a modal. */
        ALWAYS,
        /** Updates only while it is the top of the stack (default). */
        WHEN_ON_TOP,
        /** Never updates automatically (turn-driven scenes). */
        NEVER
    }

    protected GameContext ctx;

    final void attach(GameContext ctx) {
        this.ctx = ctx;
    }

    public void onEnter() {
    }

    public void onExit() {
    }

    public UpdatePolicy updatePolicy() {
        return UpdatePolicy.WHEN_ON_TOP;
    }

    public void pause() {
    }

    public void resume() {
    }

    public void update(double dt) {
    }

    public abstract void render(Grid grid, double dt);

    /**
     * Draws into the UI layer (fixed scale, transparent). Default: nothing.
     * UI scenes such as prompts and dialogue bars render here so they never
     * scale with the game viewport.
     */
    public void renderUi(Grid ui, double dt) {
    }

    /** Return true if the key was consumed. */
    public boolean handleKey(KeyEvent event) {
        return false;
    }
}
