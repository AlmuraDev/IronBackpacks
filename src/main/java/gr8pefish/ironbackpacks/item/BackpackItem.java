package gr8pefish.ironbackpacks.item;

import gr8pefish.ironbackpacks.api.backpack.BackpackInfo;
import gr8pefish.ironbackpacks.api.backpack.IBackpack;
import gr8pefish.ironbackpacks.api.backpack.variant.BackpackVariant;
import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import gr8pefish.ironbackpacks.container.BackpackMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * A backpack. Using it opens it; the latch upgrade keeps everyone but its owner (who first opened it) out.
 * <p>
 * The lines that depend on Shift being held are added on the client (IronBackpacksClient), so this class reaches no client code.
 */
public class BackpackItem extends Item implements IBackpack {

    private final BackpackVariant variant;

    public BackpackItem(BackpackVariant variant, Item.Properties properties) {
        super(properties);
        this.variant = variant;
    }

    @Override
    public BackpackVariant getVariant() {
        return variant;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            int slot = hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().getSelectedSlot();
            BackpackMenu.open(serverPlayer, slot);
        }
        return InteractionResult.SUCCESS;
    }

    // The damage bar upgrade shows how full the backpack is: by count against how much each slot could hold, green when full
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return BackpackInfo.hasUpgrade(stack, BackpackUpgrade.DAMAGE_BAR);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * fullness(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(fullness(stack) / 3.0F, 1.0F, 1.0F);
    }

    private float fullness(ItemStack stack) {
        int size = variant.size().totalSize();
        int full = 0;
        int total = 0;
        int counted = 0;
        for (ItemStack item : (Iterable<ItemStack>) BackpackInfo.getContents(stack).nonEmptyItemCopyStream()::iterator) {
            full += item.getCount();
            total += item.getMaxStackSize();
            counted++;
        }
        total += Math.max(0, size - counted) * 64;
        return total == 0 ? 0.0F : (float) full / total;
    }

    // Burnt or blown up, it drops what it held, as a shulker box does
    @Override
    public void onDestroyed(ItemEntity itemEntity) {
        ItemUtils.onContainerDestroyed(itemEntity, BackpackInfo.getContents(itemEntity.getItem()).nonEmptyItemCopyStream());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        if (variant.type().hasSpecialties())
            builder.accept(Component.translatable("tooltip.ironbackpacks.backpack.emphasis." + variant.specialty().getName()).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.ironbackpacks.backpack.tier", variant.type().tier() + 1).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.ironbackpacks.backpack.upgrade.used", BackpackInfo.getPointsUsed(stack),
                BackpackInfo.getMaxPoints(stack)).withStyle(ChatFormatting.GRAY));
    }
}
