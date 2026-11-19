package gr8pefish.ironbackpacks.item;

import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import gr8pefish.ironbackpacks.api.upgrade.IUpgrade;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

/**
 * An upgrade, put on a backpack in an anvil; the blank upgrade is what the others are made from. Its tooltip (cost, minimum tier and
 * description, with Shift held) is added on the client (IronBackpacksClient).
 */
public class UpgradeItem extends Item implements IUpgrade {

    private final @Nullable BackpackUpgrade upgrade;

    public UpgradeItem(@Nullable BackpackUpgrade upgrade, Item.Properties properties) {
        super(properties);
        this.upgrade = upgrade;
    }

    @Override
    public @Nullable BackpackUpgrade getUpgrade() {
        return upgrade;
    }
}
