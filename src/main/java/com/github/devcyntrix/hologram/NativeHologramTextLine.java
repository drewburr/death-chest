package com.github.devcyntrix.hologram;

import com.github.devcyntrix.hologram.api.HologramTextLine;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class NativeHologramTextLine implements HologramTextLine {

    // The reference is kept instead of the unique id because entities of unloaded chunks cannot be looked up
    @NotNull
    private ArmorStand armorStand;

    @NotNull
    private Location location;

    @NotNull
    private String text;

    public NativeHologramTextLine(@NotNull Plugin plugin, @NotNull Location location, @NotNull String text) {
        Preconditions.checkNotNull(location.getWorld());
        this.location = location;
        this.text = text;
        this.armorStand = spawn();
    }

    private @NotNull ArmorStand spawn() {
        ArmorStand stand = location.getWorld().spawn(location, ArmorStand.class);
        stand.setMarker(true);
        stand.setInvisible(true);
        stand.setCustomName(text);
        stand.setCustomNameVisible(true);
        stand.setPersistent(false);
        return stand;
    }

    /**
     * Replaces the armor stand because it is discarded when its chunk unloads.
     */
    public void respawn() {
        this.armorStand.remove();
        this.armorStand = spawn();
    }

    public void teleport(@NotNull Location location) {
        this.location = location;
        if (!armorStand.isValid()) return;
        armorStand.teleport(location);
    }

    @Override
    public void rename(@NotNull String text) {
        this.text = text;
        if (!armorStand.isValid()) return;
        armorStand.setCustomName(text);
    }

    @Override
    public void remove() {
        armorStand.remove();
    }


    public @NotNull Location getLocation() {
        return location.clone();
    }

    public @NotNull ArmorStand getArmorStand() {
        return armorStand;
    }
}
