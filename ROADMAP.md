# Copper Shears roadmap

## Done
- 1.0.1: recipe unlock advancement so the recipe shows in the recipe book (unit test guards every recipe).
- Item `coppershears:copper_shears` (ShearsItem, vanilla shears Tool component, durability 150, copper repair).
- Shaped recipe (2 copper ingots diagonal), creative tab after vanilla shears, lang, texture + item model.
- Shears checks: MixinExtras `@WrapOperation` on each vanilla `stack.is(Items.SHEARS)` call
  (matched with `@Expression("?.is(SHEARS)")`, exact count enforced with `require`/`allow`), found by scanning
  the 26.3 jar for `getstatic Items.SHEARS`:
  - `mobInteract`: Sheep, MushroomCow, SnowGolem, Bogged, CopperGolem, SulfurCube (`ShearsMobInteractMixin`)
  - `useItemOn`: BeehiveBlock, PumpkinBlock (`ShearsUseItemOnMixin`)
  - `TripWireBlock.playerWillDestroy` (disarm), `LeashFenceKnotEntity.interact` (cut leashes)
  - `Entity.interact`: 2 sites, leash cutting and mob equipment shearing (`EntityMixin`)
  - Not wrapped on purpose: dispenser registration, creative tab, villager trades, datagen, the PumpkinBlock
    `ITEM_USED` stat. Replaces the old global `ItemStack.is(Object)` override, which made copper and iron
    shears "the same item" (`ItemStack.isSameItem`): crafting-grid repair / grindstone produced copper shears
    with 238 durability and iron shears could repair copper shears on an anvil.
- Loot: `minecraft:tool/can_shear` predicate overridden to accept copper shears (used by ~35 loot tables).
- Dispenser: `ShearsDispenseItemBehavior` registered for copper shears.
- Tags: `c:tools/shear`, `minecraft:enchantable/durability`, `minecraft:enchantable/mining`.

## Verified in the client gametest
- Registration, recipe present, durability 150, copper shears keep their own identity (`is`, `isSameItem`).
- Crafting-grid repair does not combine copper + iron shears (either order); copper + copper still does.
- Fast cobweb mining speed (Tool component).
- Right-click sheep: wool drops, sheep sheared, shears take 1 damage.
- Right-click pumpkin: carved pumpkin.
- Right-click beehive at honey level 5: honeycomb drops, honey level resets.
- Breaking oak leaves: leaves drop (can_shear loot).
- Texture renders in hand and hotbar (screenshots).

## Untested (expected to work through the same code paths)
- Mooshroom, snow golem, bogged, copper golem, sulfur cube shearing; tripwire disarm;
  leash cutting; dispenser shearing; cobweb/grass/vine/dead bush drops; enchanting (Efficiency/Unbreaking).

## Not done / notes
- The `can_shear` override replaces the vanilla predicate file; another mod overriding the same file wins by
  load order. A loot-table modify event would be more robust.
- Advancements that match `minecraft:shears` by item (none critical) are not changed.
