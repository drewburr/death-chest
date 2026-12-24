package com.github.devcyntrix.deathchest;

import com.github.devcyntrix.deathchest.config.DeathChestConfig;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.*;
import org.mockbukkit.mockbukkit.MockBukkit;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Objects;

@DisplayName("Auto update default tests")
public class AutoUpdateDefaultTest {

    private YamlConfiguration config;

    @BeforeEach
    public void setUp() throws IOException {
        MockBukkit.getOrCreateMock();
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(DeathChestPlugin.class.getResourceAsStream("/config.yml")))) {
            this.config = YamlConfiguration.loadConfiguration(reader);
        }
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Disabled in the shipped config")
    public void disabledInShippedConfig() {
        Assertions.assertFalse(DeathChestConfig.load(config).autoUpdate());
    }

    @Test
    @DisplayName("Disabled if the option is missing")
    public void disabledIfMissing() {
        config.set("auto-update", null);
        Assertions.assertFalse(DeathChestConfig.load(config).autoUpdate());
    }

    @Test
    @DisplayName("Can still be enabled")
    public void canBeEnabled() {
        config.set("auto-update", true);
        Assertions.assertTrue(DeathChestConfig.load(config).autoUpdate());
    }
}
