package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.api.backpack.variant.BackpackVariant;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, IronBackpacks.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = REGISTER.register("ironbackpacks", () -> CreativeModeTab.builder()
            .icon(() -> new ItemStack(ModItems.backpack(BackpackVariant.IRON_STORAGE)))
            .title(Component.translatable("itemGroup.ironbackpacks"))
            .displayItems((parameters, output) -> ModItems.REGISTER.getEntries().forEach(holder -> output.accept(holder.get())))
            .build());
}
