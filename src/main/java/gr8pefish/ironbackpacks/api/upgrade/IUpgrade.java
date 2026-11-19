package gr8pefish.ironbackpacks.api.upgrade;

import org.jspecify.annotations.Nullable;

/**
 * Marks an item as a backpack upgrade.
 */
public interface IUpgrade {

    /**
     * @return the upgrade this item puts on a backpack, or null for the blank upgrade
     */
    @Nullable BackpackUpgrade getUpgrade();
}
