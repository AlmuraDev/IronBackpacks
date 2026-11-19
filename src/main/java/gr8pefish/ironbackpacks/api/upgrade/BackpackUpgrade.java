package gr8pefish.ironbackpacks.api.upgrade;

import gr8pefish.ironbackpacks.IronBackpacks;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * An upgrade a backpack can have put on in an anvil. Each is its own item, {@code ironbackpacks:upgrade_<path>}; a backpack keeps the
 * ids of its upgrades ({@code ironbackpacks:lock}), as 1.12 did.
 *
 * @param identifier      its id, as 1.12 saved it
 * @param applicationCost the upgrade points it takes up (the extra upgrade point gives one back)
 * @param minimumTier     the lowest backpack tier it goes on (0 = basic)
 */
public record BackpackUpgrade(Identifier identifier, int applicationCost, int minimumTier) {

    public static final BackpackUpgrade DAMAGE_BAR = new BackpackUpgrade(id("damage_bar"), 1, 0);
    public static final BackpackUpgrade LOCK = new BackpackUpgrade(id("lock"), 1, 0);
    public static final BackpackUpgrade EXTRA_UPGRADE = new BackpackUpgrade(id("extra_upgrade"), -1, 0);
    public static final BackpackUpgrade EVERLASTING = new BackpackUpgrade(id("everlasting"), 4, 1);

    /** Every upgrade, in the order the creative tab shows them */
    public static final List<BackpackUpgrade> ALL = List.of(DAMAGE_BAR, LOCK, EXTRA_UPGRADE, EVERLASTING);

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(IronBackpacks.MODID, path);
    }

    /**
     * @return its item's path, as {@code upgrade_lock}
     */
    public String itemPath() {
        return "upgrade_" + identifier.getPath();
    }

    /**
     * @return the upgrade with this id, or null
     */
    public static BackpackUpgrade byId(Identifier identifier) {
        for (BackpackUpgrade upgrade : ALL)
            if (upgrade.identifier.equals(identifier))
                return upgrade;
        return null;
    }
}
