package dev.viola.engine.ecs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Entity store. Entities are plain ints; components live in per-type maps keyed
 * by entity id. Kept deliberately simple: no archetypes, no column storage.
 * That is enough for a turn-based game and stays easy to reason about.
 */
public final class World {

    private final Map<Class<? extends Component>, Map<Integer, Component>> stores = new HashMap<>();
    private final Set<Integer> alive = new LinkedHashSet<>();
    private int nextId = 1;

    public int create() {
        int id = nextId++;
        alive.add(id);
        return id;
    }

    public void destroy(int entity) {
        alive.remove(entity);
        for (Map<Integer, Component> store : stores.values()) {
            store.remove(entity);
        }
    }

    public boolean isAlive(int entity) {
        return alive.contains(entity);
    }

    public <T extends Component> T add(int entity, T component) {
        stores.computeIfAbsent(component.getClass(), k -> new HashMap<>()).put(entity, component);
        return component;
    }

    @SuppressWarnings("unchecked")
    public <T extends Component> T get(int entity, Class<T> type) {
        Map<Integer, Component> store = stores.get(type);
        return store == null ? null : (T) store.get(entity);
    }

    public boolean has(int entity, Class<? extends Component> type) {
        Map<Integer, Component> store = stores.get(type);
        return store != null && store.containsKey(entity);
    }

    public void remove(int entity, Class<? extends Component> type) {
        Map<Integer, Component> store = stores.get(type);
        if (store != null) {
            store.remove(entity);
        }
    }

    /** Snapshot of entities that have every listed component type. */
    @SafeVarargs
    public final int[] query(Class<? extends Component>... types) {
        if (types.length == 0) {
            return alive.stream().mapToInt(Integer::intValue).toArray();
        }
        Map<Integer, Component> driver = null;
        for (Class<? extends Component> type : types) {
            Map<Integer, Component> store = stores.get(type);
            if (store == null) {
                return new int[0];
            }
            if (driver == null || store.size() < driver.size()) {
                driver = store;
            }
        }
        IntStream.Builder result = IntStream.builder();
        for (int id : driver.keySet()) {
            if (!alive.contains(id)) {
                continue;
            }
            boolean match = true;
            for (Class<? extends Component> type : types) {
                Map<Integer, Component> store = stores.get(type);
                if (store == null || !store.containsKey(id)) {
                    match = false;
                    break;
                }
            }
            if (match) {
                result.add(id);
            }
        }
        return result.build().toArray();
    }

    public int entityCount() {
        return alive.size();
    }

    public List<Class<? extends Component>> componentTypes() {
        return new ArrayList<>(stores.keySet());
    }
}
