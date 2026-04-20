# MarketFlux

A Paper/Folia plugin for Minecraft 1.21.1 that adds a dynamic economy event system. Server admins can trigger market events that apply price multipliers to item groups, affecting how much players earn when selling items through connected shop plugins.

## Features

- **Market Events** — Define named events in YAML that boost or reduce prices for item groups (e.g. a "Harvest Festival" that increases farm item prices by 50%)
- **Item Groups** — Organize `Material` types into named groups (e.g. `farm_basic`, `ores`) and apply modifiers per group
- **O(1) price lookup** — Multipliers are pre-calculated into a `Map<Material, Double>` cache that only recalculates when an event starts or stops, not on every transaction
- **Paper + Folia support** — Scheduler is abstracted behind a `TaskScheduler` interface with separate `PaperScheduler` (BukkitScheduler) and `FoliaScheduler` (GlobalRegionScheduler) implementations. The correct one is selected at startup via class detection
- **EconomyShopGUI integration** — Hooks into `PreTransactionEvent` to intercept sell transactions and apply the active multiplier before the price is finalized
- **Admin commands** — `/marketflux start <id>` and `/marketflux stop <id>` for live event management
- **Bedrock + Java UI** — `ForecastMenuJava` for Java Edition inventory UI and `ForecastFormBedrock` for Bedrock Edition forms via Floodgate (in progress)

## Architecture

```
MarketFlux (JavaPlugin)
├── core/
│   ├── engine/EventEngine.java      — manages active events and the multiplier cache
│   ├── engine/ModifierCalculator.java
│   └── objects/                     — MarketEvent, Modifier, ItemGroup POJOs
├── config/
│   ├── EventLoader.java             — loads events.yml at startup
│   └── GroupsLoader.java            — loads groups.yml, maps Material -> groupId
├── hooks/
│   ├── HookManager.java
│   └── types/EconomyShopGUIHook.java — intercepts sell transactions
├── scheduler/
│   ├── TaskScheduler.java           — interface
│   ├── PaperScheduler.java
│   └── FoliaScheduler.java
└── commands/
    └── AdminCommand.java
```

## Technical Details

- **Platform:** Paper `1.21.1` / Folia `1.20.1`
- **Java:** `21`
- **Build:** Gradle with `shadow` plugin for fat JAR
- **Folia detection:** Uses `Class.forName("io.papermc.paper.threadedregions.RegionizedServer")` at startup to select the correct scheduler implementation at runtime without hard-coding either

## Building

```bash
./gradlew shadowJar
```

The shaded `.jar` will be in `build/libs/`.

## Project Context

Personal project. Designed to add economy depth to survival servers without requiring complex database setups — all configuration is file-based YAML and the price lookup path is kept as fast as possible to avoid any impact on shop transaction latency.
