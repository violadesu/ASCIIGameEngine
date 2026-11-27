package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.event.EventBus;
import dev.viola.engine.input.InputState;
import dev.viola.engine.scene.SceneStack;

/**
 * Shared services handed to scenes. Deliberately backend-agnostic.
 */
public final class GameContext {

    private final EventBus bus;
    private SceneStack scenes;
    private Runnable quitHandler = () -> {
    };
    private int screenWidth;
    private int screenHeight;
    private int uiWidth;
    private int uiHeight;
    private InputState inputState = InputState.NONE;
    private double renderAlpha = 1.0;
    private double tickStep;

    public GameContext(EventBus bus) {
        this.bus = bus;
    }

    public EventBus bus() {
        return bus;
    }

    public SceneStack scenes() {
        return scenes;
    }

    public void setScenes(SceneStack scenes) {
        this.scenes = scenes;
    }

    public int screenWidth() {
        return screenWidth;
    }

    public int screenHeight() {
        return screenHeight;
    }

    /** Width of the UI grid in UI columns. */
    public int uiWidth() {
        return uiWidth;
    }

    public int uiHeight() {
        return uiHeight;
    }

    public void setScreenSize(int width, int height) {
        this.screenWidth = width;
        this.screenHeight = height;
    }

    public void setUiSize(int width, int height) {
        this.uiWidth = width;
        this.uiHeight = height;
    }

    public InputState inputState() {
        return inputState;
    }

    /**
     * Fraction of the next fixed step already elapsed, in 0..1. Scenes use it
     * to interpolate rendering between simulation ticks. Always 1.0 for
     * frame-driven tickers.
     */
    public double renderAlpha() {
        return renderAlpha;
    }

    /** Length of the last simulation step in seconds (frame delta when variable). */
    public double tickStep() {
        return tickStep;
    }

    /** Called by the game core after each ticker pass. */
    public void setFrameTiming(double alpha, double step) {
        this.renderAlpha = Math.max(0.0, Math.min(1.0, alpha));
        this.tickStep = Math.max(0.0, step);
    }

    public void setInputState(InputState inputState) {
        this.inputState = inputState == null ? InputState.NONE : inputState;
    }

    public void quit() {
        quitHandler.run();
    }

    public void setQuitHandler(Runnable handler) {
        this.quitHandler = handler;
    }
}
