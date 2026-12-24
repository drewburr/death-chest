package com.github.devcyntrix.deathchest;

import com.github.devcyntrix.deathchest.api.DeathChestStore;
import com.github.devcyntrix.deathchest.feature.chest.DeathChestModel;
import com.github.devcyntrix.deathchest.feature.chest.store.MemoryStore;
import com.github.devcyntrix.deathchest.feature.chest.store.YamlStore;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;

import java.util.List;
import java.util.stream.Stream;

@DisplayName("Chest store tests")
public class ChestStoreTest {

    private World world;

    static Stream<DeathChestStore> stores() {
        return Stream.of(new MemoryStore(), new YamlStore());
    }

    @BeforeEach
    public void setUp() {
        this.world = MockBukkit.getOrCreateMock().addSimpleWorld("world");
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    private DeathChestModel createModel(int x) {
        return new DeathChestModel(new Location(world, x, 64, 0), 1L, -1L, null, false);
    }

    @ParameterizedTest(autoCloseArguments = false)
    @MethodSource("stores")
    @DisplayName("Saving a changed chest again doesn't duplicate it")
    public void saveTwice(DeathChestStore store) {
        DeathChestModel model = createModel(0);
        store.update(List.of(model));
        model.setBreakingEntityId(42); // Changes the hash code of the model
        store.update(List.of(model));

        Assertions.assertEquals(1, store.getChests().size());
        Assertions.assertEquals(1, store.getChests(world).size());

        // A hidden second copy would survive the removal
        store.remove(model);
        Assertions.assertTrue(store.getChests().isEmpty());
    }

    @ParameterizedTest(autoCloseArguments = false)
    @MethodSource("stores")
    @DisplayName("Removing a changed chest removes only that chest")
    public void removeChanged(DeathChestStore store) {
        DeathChestModel model = createModel(0);
        DeathChestModel other = createModel(1);
        store.update(List.of(model, other));
        model.setDeleting(true); // Changes the hash code of the model
        store.remove(model);

        Assertions.assertEquals(1, store.getChests().size());
        Assertions.assertSame(other, store.getChests(world).iterator().next());
    }

    @ParameterizedTest(autoCloseArguments = false)
    @MethodSource("stores")
    @DisplayName("Duplicates of a chest are merged")
    public void mergeDuplicates(DeathChestStore store) {
        DeathChestModel duplicate = createModel(0);
        duplicate.setBreakingEntityId(42);
        store.put(createModel(0));
        store.put(duplicate);

        Assertions.assertEquals(1, store.getChests().size());
    }
}
