package gr8pefish.ironbackpacks.api.backpack.variant;

import java.util.List;

/**
 * A backpack as made: its tier and specialty. Each variant is its own item, {@code ironbackpacks:backpack_<tier>[_<specialty>]}.
 */
public record BackpackVariant(BackpackType type, BackpackSpecialty specialty) {

    public static final BackpackVariant BASIC = new BackpackVariant(BackpackType.BASIC, BackpackSpecialty.NONE);
    public static final BackpackVariant IRON_STORAGE = new BackpackVariant(BackpackType.IRON, BackpackSpecialty.STORAGE);
    public static final BackpackVariant IRON_UPGRADE = new BackpackVariant(BackpackType.IRON, BackpackSpecialty.UPGRADE);
    public static final BackpackVariant GOLD_STORAGE = new BackpackVariant(BackpackType.GOLD, BackpackSpecialty.STORAGE);
    public static final BackpackVariant GOLD_UPGRADE = new BackpackVariant(BackpackType.GOLD, BackpackSpecialty.UPGRADE);
    public static final BackpackVariant DIAMOND_STORAGE = new BackpackVariant(BackpackType.DIAMOND, BackpackSpecialty.STORAGE);
    public static final BackpackVariant DIAMOND_UPGRADE = new BackpackVariant(BackpackType.DIAMOND, BackpackSpecialty.UPGRADE);

    /** Every variant, by tier */
    public static final List<BackpackVariant> ALL = List.of(BASIC, IRON_STORAGE, IRON_UPGRADE, GOLD_STORAGE, GOLD_UPGRADE, DIAMOND_STORAGE,
            DIAMOND_UPGRADE);

    public BackpackSize size() {
        return type.size(specialty);
    }

    public int maxUpgradePoints() {
        return type.maxUpgradePoints(specialty);
    }

    /**
     * @return its item's path, as {@code backpack_iron_storage}
     */
    public String itemPath() {
        String path = "backpack_" + type.identifier().getPath();
        return specialty == BackpackSpecialty.NONE ? path : path + "_" + specialty.getName();
    }

    /**
     * @return the variant 1.12 saved as this type and specialty, or null when there is none
     */
    public static BackpackVariant byLegacy(String type, String specialty) {
        for (BackpackVariant variant : ALL)
            if (variant.type.identifier().toString().equals(type) && (variant.specialty == BackpackSpecialty.byName(specialty)
                    || !variant.type.hasSpecialties()))
                return variant;
        return null;
    }
}
