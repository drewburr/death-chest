package com.github.devcyntrix.deathchest.feature.chest.store;

import com.github.devcyntrix.deathchest.DeathChestPlugin;
import com.github.devcyntrix.deathchest.api.DeathChestStore;
import com.github.devcyntrix.deathchest.feature.chest.DeathChestModel;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class MemoryStore implements DeathChestStore {

    // Keyed by location because the hash code of a model changes during its lifetime
    private final Table<World, Location, DeathChestModel> deathChestsCache = HashBasedTable.create();

    @Override
    public ConfigurationSection getDefaultOptions() {
        return new MemoryConfiguration();
    }

    @Override
    public void init(DeathChestPlugin plugin, ConfigurationSection section) throws IOException {

    }

    @Override
    public void put(DeathChestModel chest) {
        this.deathChestsCache.put(chest.getWorld(), chest.getLocation(), chest);
    }

    @Override
    public void update(Collection<DeathChestModel> chests) {
        for (DeathChestModel chest : chests) {
            this.deathChestsCache.put(chest.getWorld(), chest.getLocation(), chest);
        }
    }

    @Override
    public Set<DeathChestModel> getChests() {
        return new HashSet<>(this.deathChestsCache.values());
    }

    @Override
    public Set<DeathChestModel> getChests(@NotNull World world) {
        return new HashSet<>(this.deathChestsCache.row(world).values());
    }

    @Override
    public void remove(@NotNull DeathChestModel chest) {
        this.deathChestsCache.remove(chest.getWorld(), chest.getLocation());
    }

    @Override
    public void close() throws IOException {

    }
}
