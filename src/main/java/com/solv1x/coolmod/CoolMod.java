package com.solv1x.coolmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoolMod implements ModInitializer {
    public static final String MOD_ID = "coolmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<Item> THUNDER_STAFF_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "thunder_staff"));

    public static final Item THUNDER_STAFF = Registry.register(
            Registries.ITEM,
            THUNDER_STAFF_KEY,
            new ThunderStaffItem(new Item.Settings()
                    .registryKey(THUNDER_STAFF_KEY)
                    .maxCount(1))
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(THUNDER_STAFF);
        });

        LOGGER.info("CoolMod loaded! Thunder Staff is ready.");
    }
}
