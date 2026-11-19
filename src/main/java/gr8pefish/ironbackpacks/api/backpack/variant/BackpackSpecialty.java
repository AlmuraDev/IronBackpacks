package gr8pefish.ironbackpacks.api.backpack.variant;

import java.util.Locale;

/**
 * The emphasis a backpack above basic is made with.
 */
public enum BackpackSpecialty {
    /** No emphasis (the basic backpack) */
    NONE,
    /** More room */
    STORAGE,
    /** More upgrade points */
    UPGRADE;

    public String getName() {
        return name().toLowerCase(Locale.ENGLISH);
    }

    /**
     * @return the specialty of the name, as 1.12 saved it ({@code STORAGE}); NONE when it isn't one
     */
    public static BackpackSpecialty byName(String name) {
        for (BackpackSpecialty specialty : values())
            if (specialty.getName().equalsIgnoreCase(name))
                return specialty;
        return NONE;
    }
}
