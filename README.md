# More Enchantment Info

Open the **Enchanted Book** category in your recipe viewer to see which items an enchantment works on, which enchantments conflict with it, and what levels are available.

Hover over the icons below an enchantment’s name to check its rarity, item categories, and whether you can find it in loot, trade for it, or get it at an enchanting table. The page also shows a description when one is available.

## Compatibility

Install More Enchantment Info alongside a viewer listed for your Minecraft version. You don’t need JEI if you use REI, EMI, or RRV.

| Minecraft | Loaders | Viewers |
| --- | --- | --- |
| 1.20.1 | Fabric, Forge | JEI, REI, EMI |
| 1.21.1 | Fabric, NeoForge | JEI, REI, EMI |
| 26.1.2 | Fabric, NeoForge | JEI, REI, RRV |
| 26.4 | Fabric, NeoForge | JEI, RRV |

The 26.x variants share one mod per loader. Screen access changes in 26.2 and atlas creation changes in 26.4, so the two services select their implementations independently.

To run a 26.4 development client, use `./gradlew runVersionFabric264Client` or `./gradlew runVersionNeoforge264Client`. JEI is the default; use `-Pviewer=rrv` for RRV. REI 26.3 is used only for compilation, not as a 26.4 runtime dependency.

## Screenshots

| JEI · Fabric 1.21.1 | REI · Fabric 1.21.1 |
| :---: | :---: |
| ![JEI showing Aqua Affinity and Bane of Arthropods](docs/screenshots/jei.png) | ![REI showing Aqua Affinity and Bane of Arthropods](docs/screenshots/rei.png) |

| EMI · Fabric 1.21.1 | RRV · Fabric 26.1.2 |
| :---: | :---: |
| ![EMI showing applicable items and conflicting enchantments](docs/screenshots/emi.png) | ![RRV showing Loyalty and Luck of the Sea](docs/screenshots/rrv.png) |

## Credits

- https://modrinth.com/resourcepack/jowys-8x8-classic_style_items
- https://modrinth.com/resourcepack/unfaithful-8x
- https://modrinth.com/resourcepack/tiny-pixels