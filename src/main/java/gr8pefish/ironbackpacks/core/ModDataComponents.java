package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.IronBackpacks;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.UUID;

/**
 * What a backpack keeps on its stack (1.12 kept it in its {@code packInfo} and {@code packInv} tags). Its colour is vanilla's dyed colour.
 */
public class ModDataComponents {

    public static final DeferredRegister.DataComponents REGISTER = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, IronBackpacks.MODID);

    // What is in the backpack (not vanilla's container component, so its tooltip doesn't list it all)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> CONTENTS = REGISTER.registerComponentType("contents",
            builder -> builder.persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC));

    // The ids of the upgrades put on it, in the order they went on (shears take the last one off)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Identifier>>> UPGRADES = REGISTER.registerComponentType("upgrades",
            builder -> builder.persistent(Identifier.CODEC.listOf()).networkSynchronized(Identifier.STREAM_CODEC.apply(ByteBufCodecs.list())));

    // Who first opened it; with the latch upgrade, only they can open it
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> OWNER = REGISTER.registerComponentType("owner",
            builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));
}
