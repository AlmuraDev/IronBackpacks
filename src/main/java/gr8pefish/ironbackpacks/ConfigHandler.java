package gr8pefish.ironbackpacks;

import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The upgrades that exist (config/ironbackpacks-startup.toml). It is read before anything registers, as 1.12's was: a turned-off
 * upgrade has no item and no recipe, so the server and its players need the same settings.
 */
public class ConfigHandler {

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLE_DAMAGE_BAR;
    private static final ModConfigSpec.BooleanValue ENABLE_PACK_LATCH;
    private static final ModConfigSpec.BooleanValue ENABLE_EXTRA_UPGRADE;
    private static final ModConfigSpec.BooleanValue ENABLE_EVERLASTING;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("upgrades");
        ENABLE_DAMAGE_BAR = builder.comment("Enables the Damage Bar upgrade").define("enableDamageBar", true);
        ENABLE_PACK_LATCH = builder.comment("Enables the Latch upgrade").define("enablePackLatch", true);
        ENABLE_EXTRA_UPGRADE = builder.comment("Enables the Extra Upgrade upgrade").define("enableExtraUpgrade", true);
        ENABLE_EVERLASTING = builder.comment("Enables the Everlasting upgrade").define("enableEverlasting", true);
        builder.pop();
        SPEC = builder.build();
    }

    public static boolean isEnabled(BackpackUpgrade upgrade) {
        if (upgrade == BackpackUpgrade.DAMAGE_BAR)
            return ENABLE_DAMAGE_BAR.getAsBoolean();
        if (upgrade == BackpackUpgrade.LOCK)
            return ENABLE_PACK_LATCH.getAsBoolean();
        if (upgrade == BackpackUpgrade.EXTRA_UPGRADE)
            return ENABLE_EXTRA_UPGRADE.getAsBoolean();
        if (upgrade == BackpackUpgrade.EVERLASTING)
            return ENABLE_EVERLASTING.getAsBoolean();
        return true;
    }
}
