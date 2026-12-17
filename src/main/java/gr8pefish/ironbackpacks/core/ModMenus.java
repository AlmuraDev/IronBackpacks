package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.container.BackpackMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.ExtendedMenuSupplier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(Registries.MENU, IronBackpacks.MODID);

    // The server writes the backpack's inventory slot and size (see BackpackMenu.open)
    public static final DeferredHolder<MenuType<?>, MenuType<BackpackMenu>> BACKPACK = REGISTER.register("backpack",
            () -> new MenuType<>((ExtendedMenuSupplier<BackpackMenu>) (windowId, inventory, data) -> new BackpackMenu(windowId, inventory, data.readVarInt(),
                    data.readVarInt()), FeatureFlags.DEFAULT_FLAGS));
}
