<p align="center"><img src="src/main/resources/assets/biggerveins/icon.png" width="128" alt="Bigger Veins icon"></p>

# Bigger Veins

A small vanilla-plus Fabric mod for **Minecraft 26.3**: ore clumps generate bigger. Same rarity and the same places as vanilla, just more ore in each clump. Pairs well with [Bountiful Ores](https://github.com/Uipg9/bountifulores).

| Ore clump | Vanilla size | Bigger Veins |
|---|---|---|
| Coal (incl. buried) | 17 | 26 |
| Iron / small iron | 9 / 4 | 14 / 6 |
| Gold (incl. buried) | 9 | 14 |
| Copper small / large | 10 / 20 | 15 / 30 |
| Redstone | 8 | 12 |
| Lapis (incl. buried) | 7 | 11 |
| Diamond small / medium / large / buried | 4 / 8 / 12 / 8 | 5 / 10 / 16 / 10 |
| Emerald | 3 | 4 |
| Nether gold / quartz | 10 / 14 | 15 / 21 |
| Ancient debris | 2-3 | unchanged |

- Data only (overrides `data/minecraft/worldgen/feature/ore_*.json`), no mixins. Only affects newly generated chunks.
- The large tuff/granite copper and iron veins are not changed.

## Build (PowerShell)

```powershell
.\gradlew.bat build   # jar in build\libs
```

License: CC0-1.0
