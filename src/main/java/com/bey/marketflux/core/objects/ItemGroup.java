package com.bey.marketflux.core.objects;

import org.bukkit.Material;
import java.util.HashSet;
import java.util.Set;

public class ItemGroup {
    private final String id;
    private final String displayName;
    private final Set<Material> materials;

    public ItemGroup(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
        this.materials = new HashSet<>();
    }

    public void addMaterial(Material material) {
        this.materials.add(material);
    }

    public boolean contains(Material material) {
        return this.materials.contains(material);
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
}