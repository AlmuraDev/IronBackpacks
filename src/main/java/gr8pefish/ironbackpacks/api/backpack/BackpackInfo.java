package gr8pefish.ironbackpacks.api.backpack;

import gr8pefish.ironbackpacks.api.backpack.variant.BackpackVariant;
import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import gr8pefish.ironbackpacks.core.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Reads and changes what a backpack keeps on its stack: its contents, upgrades, owner and colour.
 */
public final class BackpackInfo {

    private BackpackInfo() {
    }

    /**
     * @return the stack's backpack variant, or null when it isn't a backpack
     */
    public static @Nullable BackpackVariant getVariant(ItemStack stack) {
        return stack.getItem() instanceof IBackpack backpack ? backpack.getVariant() : null;
    }

    public static ItemContainerContents getContents(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CONTENTS.get(), ItemContainerContents.EMPTY);
    }

    public static void setContents(ItemStack stack, List<ItemStack> items) {
        ItemContainerContents contents = ItemContainerContents.fromItems(items);
        if (contents.equals(ItemContainerContents.EMPTY))
            stack.remove(ModDataComponents.CONTENTS.get());
        else
            stack.set(ModDataComponents.CONTENTS.get(), contents);
    }

    /**
     * @return the upgrades on the backpack, in the order they went on (ids this version doesn't know are left out)
     */
    public static List<BackpackUpgrade> getUpgrades(ItemStack stack) {
        List<BackpackUpgrade> upgrades = new ArrayList<>();
        for (Identifier id : stack.getOrDefault(ModDataComponents.UPGRADES.get(), List.<Identifier>of())) {
            BackpackUpgrade upgrade = BackpackUpgrade.byId(id);
            if (upgrade != null)
                upgrades.add(upgrade);
        }
        return upgrades;
    }

    public static boolean hasUpgrade(ItemStack stack, BackpackUpgrade upgrade) {
        return stack.getOrDefault(ModDataComponents.UPGRADES.get(), List.<Identifier>of()).contains(upgrade.identifier());
    }

    public static void addUpgrade(ItemStack stack, BackpackUpgrade upgrade) {
        List<Identifier> ids = new ArrayList<>(stack.getOrDefault(ModDataComponents.UPGRADES.get(), List.<Identifier>of()));
        ids.add(upgrade.identifier());
        stack.set(ModDataComponents.UPGRADES.get(), List.copyOf(ids));
    }

    public static void removeUpgrade(ItemStack stack, BackpackUpgrade upgrade) {
        List<Identifier> ids = new ArrayList<>(stack.getOrDefault(ModDataComponents.UPGRADES.get(), List.<Identifier>of()));
        ids.remove(upgrade.identifier());
        if (ids.isEmpty())
            stack.remove(ModDataComponents.UPGRADES.get());
        else
            stack.set(ModDataComponents.UPGRADES.get(), List.copyOf(ids));
    }

    public static int getPointsUsed(ItemStack stack) {
        int used = 0;
        for (BackpackUpgrade upgrade : getUpgrades(stack))
            used += upgrade.applicationCost();
        return used;
    }

    public static int getMaxPoints(ItemStack stack) {
        BackpackVariant variant = getVariant(stack);
        return variant == null ? 0 : variant.maxUpgradePoints();
    }

    public static @Nullable UUID getOwner(ItemStack stack) {
        return stack.get(ModDataComponents.OWNER.get());
    }

    public static void setOwner(ItemStack stack, UUID owner) {
        stack.set(ModDataComponents.OWNER.get(), owner);
    }

    /**
     * @return the backpack's dyed colour (RGB), or -1 when it isn't dyed
     */
    public static int getColor(ItemStack stack) {
        DyedItemColor color = stack.get(DataComponents.DYED_COLOR);
        return color == null ? -1 : color.rgb();
    }
}
