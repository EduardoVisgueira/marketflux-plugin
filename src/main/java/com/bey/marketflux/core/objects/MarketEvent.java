package com.bey.marketflux.core.objects;

import java.util.List;

public class MarketEvent {
    private final String id;
    private final String displayName;
    private final List<Modifier> modifiers;
    private final double chance;
    private final String bossBarMessage;

    public MarketEvent(String id, String displayName, List<Modifier> modifiers, double chance, String bossBarMessage) {
        this.id = id;
        this.displayName = displayName;
        this.modifiers = modifiers;
        this.chance = chance;
        this.bossBarMessage = bossBarMessage;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public List<Modifier> getModifiers() { return modifiers; }
    public double getChance() { return chance; }
    public String getBossBarMessage() { return bossBarMessage; }
}