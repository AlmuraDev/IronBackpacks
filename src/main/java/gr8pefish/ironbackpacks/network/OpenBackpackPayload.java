package gr8pefish.ironbackpacks.network;

import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.api.backpack.IBackpack;
import gr8pefish.ironbackpacks.container.BackpackMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;

/**
 * The open-backpack key: the server opens the backpack in the player's main hand, else the off hand, else the first one in their
 * hotbar and then the rest of their inventory.
 */
public record OpenBackpackPayload() implements CustomPacketPayload {

    public static final OpenBackpackPayload INSTANCE = new OpenBackpackPayload();
    public static final CustomPacketPayload.Type<OpenBackpackPayload> TYPE = new CustomPacketPayload.Type<>(
            Identifier.fromNamespaceAndPath(IronBackpacks.MODID, "open_backpack"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBackpackPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        int selected = inventory.getSelectedSlot();
        if (inventory.getItem(selected).getItem() instanceof IBackpack) {
            BackpackMenu.open(player, selected);
            return;
        }
        if (inventory.getItem(Inventory.SLOT_OFFHAND).getItem() instanceof IBackpack) {
            BackpackMenu.open(player, Inventory.SLOT_OFFHAND);
            return;
        }
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            if (inventory.getItem(slot).getItem() instanceof IBackpack) {
                BackpackMenu.open(player, slot);
                return;
            }
        }
    }
}
