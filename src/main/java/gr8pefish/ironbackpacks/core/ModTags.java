package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.IronBackpacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {

    // Items that can't go in a backpack (besides other backpacks); a datapack can add to it, as can config/ironbackpacks/blacklist.json
    public static final TagKey<Item> BLACKLISTED = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(IronBackpacks.MODID, "blacklisted"));
}
