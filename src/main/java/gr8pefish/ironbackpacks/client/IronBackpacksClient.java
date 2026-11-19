package gr8pefish.ironbackpacks.client;

import com.mojang.blaze3d.platform.InputConstants;
import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.api.backpack.BackpackInfo;
import gr8pefish.ironbackpacks.api.backpack.IBackpack;
import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import gr8pefish.ironbackpacks.api.upgrade.IUpgrade;
import gr8pefish.ironbackpacks.client.gui.BackpackScreen;
import gr8pefish.ironbackpacks.core.ModMenus;
import gr8pefish.ironbackpacks.network.OpenBackpackPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/**
 * The client side: the backpack screen, the open-backpack key (I) and the tooltips' Shift lines. Only the client loads this class.
 */
@Mod(value = IronBackpacks.MODID, dist = Dist.CLIENT)
public class IronBackpacksClient {

    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(IronBackpacks.MODID, "keys"));
    private static final KeyMapping KEY_OPEN = new KeyMapping("key.ironbackpacks.open", KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD,
            InputConstants.KEY_I, CATEGORY);
    private static final int DESCRIPTION_WIDTH = 200;

    public IronBackpacksClient(IEventBus modBus) {
        modBus.addListener(IronBackpacksClient::onRegisterMenuScreens);
        modBus.addListener(IronBackpacksClient::onRegisterKeys);
        NeoForge.EVENT_BUS.addListener(IronBackpacksClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(IronBackpacksClient::onTooltip);
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.BACKPACK.get(), BackpackScreen::new);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(KEY_OPEN);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        while (KEY_OPEN.consumeClick()) {
            if (Minecraft.getInstance().player != null)
                ClientPacketDistributor.sendToServer(OpenBackpackPayload.INSTANCE);
        }
    }

    private static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        boolean shift = Minecraft.getInstance().hasShiftDown();

        if (stack.getItem() instanceof IBackpack) {
            List<BackpackUpgrade> upgrades = BackpackInfo.getUpgrades(stack);
            if (upgrades.isEmpty())
                return;
            if (!shift) {
                tooltip.add(Component.translatable("tooltip.ironbackpacks.shift").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
                return;
            }
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.ironbackpacks.backpack.upgrade.list").withStyle(ChatFormatting.GRAY));
            for (BackpackUpgrade upgrade : upgrades)
                tooltip.add(Component.literal("  - ").append(Component.translatable("item.ironbackpacks." + upgrade.itemPath()))
                        .withStyle(ChatFormatting.GRAY));
        } else if (stack.getItem() instanceof IUpgrade upgradeItem && upgradeItem.getUpgrade() != null) {
            BackpackUpgrade upgrade = upgradeItem.getUpgrade();
            if (!shift) {
                tooltip.add(Component.translatable("tooltip.ironbackpacks.shift").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
                return;
            }
            tooltip.add(Component.translatable("tooltip.ironbackpacks.upgrade.cost", upgrade.applicationCost()).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.ironbackpacks.upgrade.minimum_tier", upgrade.minimumTier() + 1).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.empty());
            Component description = Component.translatable("item.ironbackpacks." + upgrade.itemPath() + ".desc");
            for (FormattedText line : Minecraft.getInstance().font.getSplitter().splitLines(description, DESCRIPTION_WIDTH, Style.EMPTY))
                tooltip.add(Component.literal(line.getString()).withStyle(ChatFormatting.GRAY));
        }
    }
}
