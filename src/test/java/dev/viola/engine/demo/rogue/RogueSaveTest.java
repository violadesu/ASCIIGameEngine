package dev.viola.engine.demo.rogue;

import dev.viola.engine.demo.rogue.entity.Player;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RogueSaveTest {

    @Test
    void roundTripRestoresPlayerMonstersAndFloor() throws Exception {
        RogueScene original = new RogueScene(true);
        Player player = original.player();
        player.damage(5);
        player.setPosition(7, 9);
        int monsterCount = original.monsters().size();
        int floor = original.floor();

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        original.save(new DataOutputStream(bytes));

        RogueScene loaded = new RogueScene(true);
        loaded.load(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));

        assertEquals(15, loaded.player().hp());
        assertEquals(7, loaded.player().x());
        assertEquals(9, loaded.player().y());
        assertEquals(monsterCount, loaded.monsters().size());
        assertEquals(floor, loaded.floor());
    }

    @Test
    void loadingRejectsUnknownVersion() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeInt(999);
        out.flush();

        RogueScene scene = new RogueScene(true);
        try {
            scene.load(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));
        } catch (java.io.IOException expected) {
            assertEquals("unsupported save version 999", expected.getMessage());
            return;
        }
        throw new AssertionError("expected IOException for unknown version");
    }
}
