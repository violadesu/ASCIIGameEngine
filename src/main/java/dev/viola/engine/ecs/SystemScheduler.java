package dev.viola.engine.ecs;

import java.util.ArrayList;
import java.util.List;

/** Runs registered systems in insertion order every tick. */
public final class SystemScheduler {

    private final List<EcsSystem> systems = new ArrayList<>();

    public SystemScheduler add(EcsSystem system) {
        systems.add(system);
        return this;
    }

    public void tick(World world, double dt) {
        for (EcsSystem system : systems) {
            system.update(world, dt);
        }
    }

    public void clear() {
        systems.clear();
    }
}
