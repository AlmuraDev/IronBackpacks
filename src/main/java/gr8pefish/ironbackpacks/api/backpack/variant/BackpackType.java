package gr8pefish.ironbackpacks.api.backpack.variant;

import gr8pefish.ironbackpacks.IronBackpacks;
import net.minecraft.resources.Identifier;

/**
 * A tier of backpack: basic, iron, gold or diamond.
 *
 * @param identifier           its id, as 1.12 saved it ({@code ironbackpacks:iron})
 * @param tier                 0 for basic, then up by one to 3 for diamond
 * @param baseMaxUpgradePoints the upgrade points before the specialty
 * @param hasSpecialties       whether it comes as storage and upgrade (all but basic)
 * @param baseSize             its size before the specialty
 */
public record BackpackType(Identifier identifier, int tier, int baseMaxUpgradePoints, boolean hasSpecialties, BackpackSize baseSize) {

    public static final BackpackType BASIC = new BackpackType(id("basic"), 0, 4, false, new BackpackSize(9, 2));
    public static final BackpackType IRON = new BackpackType(id("iron"), 1, 7, true, new BackpackSize(9, 3));
    public static final BackpackType GOLD = new BackpackType(id("gold"), 2, 12, true, new BackpackSize(9, 5));
    public static final BackpackType DIAMOND = new BackpackType(id("diamond"), 3, 18, true, new BackpackSize(9, 7));

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(IronBackpacks.MODID, path);
    }

    /**
     * The upgrade points with the specialty: the upgrade emphasis adds five.
     */
    public int maxUpgradePoints(BackpackSpecialty specialty) {
        return baseMaxUpgradePoints + (specialty == BackpackSpecialty.UPGRADE ? 5 : 0);
    }

    /**
     * The size with the specialty: the storage emphasis adds a row, or two columns once the rows are at their most.
     */
    public BackpackSize size(BackpackSpecialty specialty) {
        if (specialty != BackpackSpecialty.STORAGE)
            return baseSize;
        return baseSize.rows() == BackpackSize.MAX_ROWS
                ? new BackpackSize(baseSize.columns() + 2, baseSize.rows())
                : new BackpackSize(baseSize.columns(), baseSize.rows() + 1);
    }
}
