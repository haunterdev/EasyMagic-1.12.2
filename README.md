# Easy Magic (1.12.2 Backport)

Backport of [Easy Magic](https://modrinth.com/mod/easy-magic) by Fuzs to 1.12.2.

Keeps your item and lapis in the enchanting table when you close the GUI, shows floating item renders around the block, and adds a reroll button for enchantment options at a small lapis + XP cost. R presses the button too, and Controls has the key under Easy Magic. Also includes configurable enchantment previews, bookshelf power requirements, and lets you place non-solid blocks between bookshelves and the table without affecting enchantment level.

## Requirements

- Minecraft 1.12.2
- Minecraft Forge 14.23.5.2860+
- [MixinBooter](https://www.curseforge.com/minecraft/mc-mods/mixin-booter) 9.1+

## Mod Compatibility

Patches vanilla classes via Mixin only no block or container replacement, so other
enchanting mods keep working. Tested with:

- [Reagenchant](https://www.curseforge.com/minecraft/mc-mods/reagenchant), item retention,
  floating item render, reroll button, and enchantment hints all work on the reagent table
  
- [Apotheosis](https://www.curseforge.com/minecraft/mc-mods/apotheosis), enchantment hints
  disable themselves automatically since Apotheosis rewrites the enchanting logic; item
  retention and the reroll button keep working
  
- [So Many Enchantments](https://www.curseforge.com/minecraft/mc-mods/so-many-enchantments), the
  hints name exactly what you get, also with a raised Enchanting Focus. Upgrade offers and their
  tokens stay in the table when you close it, and lapis in the slot rerolls the upgrade offers

- [Unique Enchantments](https://www.curseforge.com/minecraft/mc-mods/unique-enchantments), with
  its Base, Battle and Utils parts

- [EnchantmentControl](https://www.curseforge.com/minecraft/mc-mods/enchantmentcontrol)
  
- [Enchanting Plus](https://www.curseforge.com/minecraft/mc-mods/enchanting-plus)

If another mod changes how bookshelves count toward the enchanting level, set `customBookshelfCount`
to `false` in `config/easymagic.cfg` and restart. Easy Magic then leaves that calculation alone.

The reroll button only accepts actual lapis lazuli (ore dictionary `gemLapis`). Items that
other mods allow into the lapis slot, like prismarine crystals, won't let you reroll.

## Building

`./gradlew build` (RetroFuturaGradle). The Reagenchant compat mixins compile against the
real jars, so building requires `Reagenchant-1.12.2-1.2.1.jar`, `LibraryEx-1.12.2-1.2.2.jar`,
and the night-config core/json 3.6.0 jars in `libs/`.

## License

Code is [MPL-2.0](LICENSE.md), the same licence as the original. The reroll button texture
is Fuzs' original asset and stays under
[its own terms](src/main/resources/assets/easymagic/LICENSE-ASSETS.md).
