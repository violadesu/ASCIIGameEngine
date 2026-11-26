package dev.viola.ecs;

/** Stateless (or self-contained) behavior that operates over a {@link World}. */
public interface EcsSystem {

    void update(World world, double dt);
}
