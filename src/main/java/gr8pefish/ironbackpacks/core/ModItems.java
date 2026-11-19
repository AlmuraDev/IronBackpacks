package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.ConfigHandler;
import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.api.backpack.variant.BackpackVariant;
import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import gr8pefish.ironbackpacks.item.BackpackItem;
import gr8pefish.ironbackpacks.item.UpgradeItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One item for each backpack variant and each upgrade (1.12 had one backpack and one upgrade item, told apart by NBT).
 */
public class ModItems {

    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(IronBackpacks.MODID);

    public static final Map<BackpackVariant, DeferredItem<BackpackItem>> BACKPACKS = new LinkedHashMap<>();
    // Only the upgrades turned on in the config
    public static final Map<BackpackUpgrade, DeferredItem<UpgradeItem>> UPGRADES = new LinkedHashMap<>();

    public static final DeferredItem<UpgradeItem> UPGRADE_BLANK = REGISTER.registerItem("upgrade_blank", props -> new UpgradeItem(null, props),
            Item.Properties::new);

    static {
        for (BackpackVariant variant : BackpackVariant.ALL)
            BACKPACKS.put(variant, REGISTER.registerItem(variant.itemPath(), props -> new BackpackItem(variant, props),
                    () -> new Item.Properties().stacksTo(1)));

        for (BackpackUpgrade upgrade : BackpackUpgrade.ALL)
            if (ConfigHandler.isEnabled(upgrade))
                UPGRADES.put(upgrade, REGISTER.registerItem(upgrade.itemPath(), props -> new UpgradeItem(upgrade, props), Item.Properties::new));
    }

    public static BackpackItem backpack(BackpackVariant variant) {
        return BACKPACKS.get(variant).get();
    }
}
