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

## Porting

The files in `src/main/resources/data/minecraft/worldgen/feature` are frozen copies of the **26.3** vanilla ore features with only `size` changed. On every Minecraft port, regenerate the vanilla JSON (from `<dir>\data\minecraft\worldgen\feature`), re-apply the sizes, update the vanilla values in `BiggerVeinsTest`, and re-run the tests (the client gametest checks `minecraft:ore_coal` loads with the new size).

```powershell
# Dump vanilla data (needs JDK 25; quote the -D arg in PowerShell)
& "C:\Program Files\Java\jdk-25.0.2\bin\java.exe" "-DbundlerMainClass=net.minecraft.data.Main" -jar ~\.gradle\caches\fabric-loom\<mc_version>\minecraft-server.jar --server --output <dir>
```

## Build (PowerShell)

```powershell
.\gradlew.bat build   # jar in build\libs
```

License: CC0-1.0
