package com.github.devcyntrix.deathchest;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import com.github.devcyntrix.deathchest.config.DeathChestConfig;
import com.github.devcyntrix.deathchest.config.HologramOptions;
import com.github.devcyntrix.deathchest.feature.chest.DeathChestModel;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.*;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@DisplayName("Hologram tests")
public class ChestHologramTest {

    private DeathChestPlugin plugin;

    private DeathChestModel model;

    @BeforeEach
    public void setUp() {
        ServerMock server = MockBukkit.getOrCreateMock();

        InputStream stream = getClass().getClassLoader().getResourceAsStream("default-config.yml");
        if (stream == null)
            throw new IllegalStateException("Missing config");
        DeathChestConfig config;
        try (InputStreamReader reader = new InputStreamReader(stream)) {
            config = DeathChestConfig.load(YamlConfiguration.loadConfiguration(reader));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        DeathChestPlugin.setTest(true);
        this.plugin = MockBukkit.load(DeathChestPlugin.class, config);

        PlayerMock player = server.addPlayer();
        List<ItemStack> content = new ArrayList<>(List.of(new ItemStack(Material.OAK_LOG)));
        this.model = plugin.createDeathChest(player.getLocation(), content.toArray(ItemStack[]::new));
        server.getScheduler().performOneTick();

        Assertions.assertFalse(model.getLocation().getBlock().isEmpty());
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Hologram spawn")
    public void spawnHologram() {
        World world = model.getWorld();
        Assertions.assertNotNull(world);

        Collection<ArmorStand> armorStands = world.getEntitiesByClass(ArmorStand.class);
        HologramOptions hologramOptions = plugin.getDeathChestConfig().hologramOptions();
        boolean enabled = hologramOptions.enabled();

        Assertions.assertEquals(hologramOptions.enabled(), !armorStands.isEmpty());
        if (!enabled)
            return;
        Assertions.assertEquals(hologramOptions.lines().size(), armorStands.size());
    }

    @Test
    @DisplayName("Hologram respawns when its chunk loads again")
    public void respawnHologram() {
        World world = model.getWorld();
        Assertions.assertNotNull(world);
        int lines = plugin.getDeathChestConfig().hologramOptions().lines().size();

        // Simulates the chunk unload, which discards the armor stands
        world.getEntitiesByClass(ArmorStand.class).forEach(ArmorStand::remove);
        Assertions.assertTrue(world.getEntitiesByClass(ArmorStand.class).isEmpty());

        for (int i = 0; i < 2; i++) { // The second time checks that lines aren't duplicated
            plugin.getServer().getPluginManager().callEvent(new EntitiesLoadEvent(model.getLocation().getChunk(), List.of()));
            ((ServerMock) plugin.getServer()).getScheduler().performOneTick();
            Assertions.assertEquals(lines, world.getEntitiesByClass(ArmorStand.class).size());
        }
    }

    @Test
    @DisplayName("Hologram remove")
    public void removeHologram() {
        World world = model.getWorld();
        Assertions.assertNotNull(world);

        plugin.getDeathChestService().destroyChest(model);

        Collection<ArmorStand> armorStands = world.getEntitiesByClass(ArmorStand.class);
        Assertions.assertTrue(armorStands.isEmpty());
    }

}
