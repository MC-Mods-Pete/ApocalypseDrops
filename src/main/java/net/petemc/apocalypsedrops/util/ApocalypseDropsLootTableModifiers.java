package net.petemc.apocalypsedrops.util;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.petemc.apocalypsedrops.config.ApocalypseDropsConfig;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

public class ApocalypseDropsLootTableModifiers {

    private static final String ZOMBIE_TABLE = "minecraft:entities/zombie";
    private static final String HUSK_TABLE = "minecraft:entities/husk";
    // Zombies from the Undead Nights mod. Matched by id only, so there is no dependency on that mod.
    private static final String UN_HORDE_ZOMBIE_TABLE = "undeadnights:entities/horde_zombie";
    private static final String UN_ELITE_ZOMBIE_TABLE = "undeadnights:entities/elite_zombie";
    private static final String UN_DEMOLITION_ZOMBIE_TABLE = "undeadnights:entities/demolition_zombie";

    public static void modifyLootTables() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            String id = key.identifier().toString();
            if (ZOMBIE_TABLE.equals(id)) {
                addDrops(tableBuilder, () -> ApocalypseDropsConfig.INSTANCE.enableZombieDrops);
            } else if (HUSK_TABLE.equals(id)) {
                addDrops(tableBuilder, () -> ApocalypseDropsConfig.INSTANCE.enableHuskDrops);
            } else if (UN_HORDE_ZOMBIE_TABLE.equals(id)) {
                addDrops(tableBuilder, () -> ApocalypseDropsConfig.INSTANCE.enableUndeadNightsHordeZombieDrops);
            } else if (UN_ELITE_ZOMBIE_TABLE.equals(id)) {
                addDrops(tableBuilder, () -> ApocalypseDropsConfig.INSTANCE.enableUndeadNightsEliteZombieDrops);
            } else if (UN_DEMOLITION_ZOMBIE_TABLE.equals(id)) {
                addDrops(tableBuilder, () -> ApocalypseDropsConfig.INSTANCE.enableUndeadNightsDemolitionZombieDrops);
            }
        });
    }

    // One pool per item. Enabled flag and chance are read from the config when the loot is rolled,
    // so changes in the config screen are active immediately without reloading the loot tables.
    private static void addDrops(LootTable.Builder tableBuilder, BooleanSupplier enabled) {
        addDrop(tableBuilder, enabled, Items.ENDER_PEARL, () -> ApocalypseDropsConfig.INSTANCE.enderPearlDropChance);
        addDrop(tableBuilder, enabled, Items.BONE, () -> ApocalypseDropsConfig.INSTANCE.boneDropChance);
        addDrop(tableBuilder, enabled, Items.GUNPOWDER, () -> ApocalypseDropsConfig.INSTANCE.gunpowderDropChance);
        addDrop(tableBuilder, enabled, Items.STRING, () -> ApocalypseDropsConfig.INSTANCE.stringDropChance);
        addDrop(tableBuilder, enabled, Items.SPIDER_EYE, () -> ApocalypseDropsConfig.INSTANCE.spiderEyeDropChance);
        addDrop(tableBuilder, enabled, Items.PHANTOM_MEMBRANE, () -> ApocalypseDropsConfig.INSTANCE.phantomMembraneDropChance);
        addDrop(tableBuilder, enabled, Items.POTATO, () -> ApocalypseDropsConfig.INSTANCE.potatoDropChance);
        addDrop(tableBuilder, enabled, Items.CARROT, () -> ApocalypseDropsConfig.INSTANCE.carrotDropChance);
        addDrop(tableBuilder, enabled, Items.BLAZE_ROD, () -> ApocalypseDropsConfig.INSTANCE.blazeRodDropChance);
        addDrop(tableBuilder, enabled, Items.NETHER_WART, () -> ApocalypseDropsConfig.INSTANCE.netherWartDropChance);
    }

    private static void addDrop(LootTable.Builder tableBuilder, BooleanSupplier enabled, Item item, DoubleSupplier chance) {
        // One roll and one item per drop are the defaults of a loot pool and an item entry.
        LootPool.Builder poolBuilder = LootPool.lootPool()
                .when(Holder.direct(new ConfigChanceLootCondition(enabled, chance)))
                .add(LootItem.lootTableItem(item));
        tableBuilder.withPool(poolBuilder);
    }
}
