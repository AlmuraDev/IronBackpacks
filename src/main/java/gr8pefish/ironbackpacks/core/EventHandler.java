package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.api.backpack.BackpackInfo;
import gr8pefish.ironbackpacks.api.backpack.IBackpack;
import gr8pefish.ironbackpacks.api.backpack.variant.BackpackVariant;
import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import gr8pefish.ironbackpacks.api.upgrade.IUpgrade;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.player.AnvilCraftEvent;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/**
 * Upgrades go on in an anvil (backpack on the left, upgrade on the right) and come off with shears in the right slot, last on first
 * off; the backpack and shears come back to the player. Backpacks with the everlasting upgrade never despawn.
 */
public class EventHandler {

    @SubscribeEvent
    public void onAnvil(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (!(left.getItem() instanceof IBackpack))
            return;

        if (right.getItem() instanceof IUpgrade upgradeItem && upgradeItem.getUpgrade() != null) {
            ItemStack upgraded = tryUpgradeBackpack(left, upgradeItem.getUpgrade());
            if (!upgraded.isEmpty()) {
                event.setOutput(upgraded);
                event.setXpCost(1);
                event.setMaterialCost(1);
            }
        } else if (right.is(Tags.Items.TOOLS_SHEAR)) {
            ItemStack removed = tryRemoveUpgrade(left);
            if (!removed.isEmpty()) {
                event.setOutput(removed);
                event.setXpCost(1);
                event.setMaterialCost(0);
            }
        }
    }

    // Taking the upgrade out of the anvil: the backpack, without it, and the shears go back to the player
    @SubscribeEvent
    public void onAnvilTaken(AnvilCraftEvent.Post event) {
        ItemStack output = event.getOutput();
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (!(output.getItem() instanceof IUpgrade upgradeItem) || upgradeItem.getUpgrade() == null)
            return;
        if (!(left.getItem() instanceof IBackpack) || !right.is(Tags.Items.TOOLS_SHEAR))
            return;

        BackpackInfo.removeUpgrade(left, upgradeItem.getUpgrade());
        event.getEntity().getInventory().placeItemBackInInventory(left, Prediction.SERVER_ONLY);
        event.getEntity().getInventory().placeItemBackInInventory(right, Prediction.SERVER_ONLY);
    }

    @SubscribeEvent
    public void onItemExpire(ItemExpireEvent event) {
        ItemEntity entity = event.getEntity();
        if (entity.getItem().getItem() instanceof IBackpack && BackpackInfo.hasUpgrade(entity.getItem(), BackpackUpgrade.EVERLASTING))
            entity.setUnlimitedLifetime();
    }

    private static ItemStack tryUpgradeBackpack(ItemStack backpack, BackpackUpgrade upgrade) {
        BackpackVariant variant = BackpackInfo.getVariant(backpack);
        if (variant == null || BackpackInfo.hasUpgrade(backpack, upgrade))
            return ItemStack.EMPTY;
        if (BackpackInfo.getMaxPoints(backpack) - BackpackInfo.getPointsUsed(backpack) < upgrade.applicationCost())
            return ItemStack.EMPTY;
        if (variant.type().tier() < upgrade.minimumTier())
            return ItemStack.EMPTY;

        ItemStack output = backpack.copy();
        BackpackInfo.addUpgrade(output, upgrade);
        return output;
    }

    private static ItemStack tryRemoveUpgrade(ItemStack backpack) {
        List<BackpackUpgrade> upgrades = BackpackInfo.getUpgrades(backpack);
        if (upgrades.isEmpty())
            return ItemStack.EMPTY;
        DeferredItem<?> item = ModItems.UPGRADES.get(upgrades.getLast());
        return item == null ? ItemStack.EMPTY : new ItemStack(item.get());
    }
}
