package gr8pefish.ironbackpacks.api.backpack;

import gr8pefish.ironbackpacks.api.backpack.variant.BackpackVariant;

/**
 * Marks an item as a backpack. What a backpack holds is on its stack; see {@link BackpackInfo}.
 */
public interface IBackpack {

    /**
     * @return the variant this backpack item is
     */
    BackpackVariant getVariant();
}
