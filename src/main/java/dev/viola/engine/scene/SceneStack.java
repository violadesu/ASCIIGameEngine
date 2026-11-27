package dev.viola.engine.scene;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.game.GameContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/** Stack of scenes. Top gets input and update; all render back to front. */
public final class SceneStack {

    private static final Logger log = LogManager.getLogger(SceneStack.class);

    private final Deque<Scene> stack = new ArrayDeque<>();
    private final GameContext ctx;

    public SceneStack(GameContext ctx) {
        this.ctx = ctx;
    }

    public void push(Scene scene) {
        Scene previous = stack.peek();
        if (previous != null) {
            previous.pause();
        }
        scene.attach(ctx);
        stack.push(scene);
        log.debug("Push scene: {} (depth={})", scene.getClass().getSimpleName(), stack.size());
        scene.onEnter();
    }

    public Scene pop() {
        Scene scene = stack.poll();
        if (scene != null) {
            log.debug("Pop scene: {} (depth={})", scene.getClass().getSimpleName(), stack.size());
            scene.onExit();
            Scene next = stack.peek();
            if (next != null) {
                next.resume();
            }
        }
        return scene;
    }

    public Scene top() {
        return stack.peek();
    }

    public int depth() {
        return stack.size();
    }

    public void clear() {
        while (!stack.isEmpty()) {
            pop();
        }
    }

    public void update(double dt) {
        Scene top = stack.peek();
        if (top == null) {
            return;
        }
        for (Scene scene : stack) {
            Scene.UpdatePolicy policy = scene.updatePolicy();
            if (policy == Scene.UpdatePolicy.NEVER) {
                continue;
            }
            if (policy == Scene.UpdatePolicy.ALWAYS || scene == top) {
                scene.update(dt);
            }
        }
    }

    public void render(Grid grid, double dt) {
        Iterator<Scene> it = stack.descendingIterator();
        while (it.hasNext()) {
            it.next().render(grid, dt);
        }
    }

    public void renderUi(Grid ui, double dt) {
        Iterator<Scene> it = stack.descendingIterator();
        while (it.hasNext()) {
            it.next().renderUi(ui, dt);
        }
    }

    public boolean handleKey(KeyEvent event) {
        Scene top = stack.peek();
        return top != null && top.handleKey(event);
    }
}
