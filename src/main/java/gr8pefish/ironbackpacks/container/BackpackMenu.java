package gr8pefish.ironbackpacks.container;

import gr8pefish.ironbackpacks.api.backpack.BackpackInfo;
import gr8pefish.ironbackpacks.api.backpack.IBackpack;
import gr8pefish.ironbackpacks.api.backpack.variant.BackpackSize;
import gr8pefish.ironbackpacks.api.backpack.variant.BackpackVariant;
import gr8pefish.ironbackpacks.api.upgrade.BackpackUpgrade;
import gr8pefish.ironbackpacks.core.ModMenus;
import gr8pefish.ironbackpacks.core.ModSounds;
import gr8pefish.ironbackpacks.util.InventoryBlacklist;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * An open backpack: its slots, then the player's inventory and hotbar. What goes in is kept on the backpack itself as it changes. The
 * backpack stays where it is while it's open (its own slot can't be taken from or swapped with).
 * <p>
 * The layout (borders and offsets for backpacks wider than nine columns) is copygirl's, as 1.12's was.
 */
public class BackpackMenu extends AbstractContainerMenu {

    public static final int BORDER_TOP = 17;
    public static final int BORDER_SIDE = 7;
    public static final int BORDER_BOTTOM = 7;
    public static final int BUFFER_INVENTORY = 13;
    public static final int BUFFER_HOTBAR = 4;
    public static final int PLAYER_INV_WIDTH = 9 * 18;

    private final Player player;
    private final ItemStack backpack;
    // The player inventory slot the backpack is in (Inventory.SLOT_OFFHAND for the off hand)
    private final int backpackSlot;
    private final int columns;
    private final int rows;
    private final int size;
    private final SimpleContainer contents;

    public BackpackMenu(int windowId, Inventory inventory, int backpackSlot, int size) {
        super(ModMenus.BACKPACK.get(), windowId);
        this.player = inventory.player;
        this.backpackSlot = backpackSlot;
        this.backpack = inventory.getItem(backpackSlot);
        this.size = size;

        BackpackVariant variant = BackpackInfo.getVariant(this.backpack);
        BackpackSize backpackSize = variant != null && variant.size().totalSize() == size ? variant.size() : null;
        this.columns = backpackSize != null ? backpackSize.columns() : Math.min(9, Math.max(1, size));
        this.rows = backpackSize != null ? backpackSize.rows() : Math.max(1, (size + this.columns - 1) / this.columns);

        this.contents = new SimpleContainer(size) {
            @Override
            public void setChanged() {
                super.setChanged();
                BackpackMenu.this.save();
            }
        };
        BackpackInfo.getContents(this.backpack).copyInto(this.contents.getItems());

        int x = 1 + this.getContainerInvXOffset();
        int y = 1 + BORDER_TOP;
        for (int i = 0; i < size; i++) {
            this.addSlot(new Slot(this.contents, i, x + (i % this.columns) * 18, y + (i / this.columns) * 18, Slot.Section.CONTAINER) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return canHold(stack);
                }
            });
        }

        x = 1 + this.getPlayerInvXOffset();
        y = 1 + BORDER_TOP + this.getContainerInvHeight() + BUFFER_INVENTORY;
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                this.addSlot(this.playerSlot(inventory, column + row * 9 + 9, x + column * 18, y + row * 18));
        y += 3 * 18 + BUFFER_HOTBAR;
        for (int column = 0; column < 9; column++)
            this.addSlot(this.playerSlot(inventory, column, x + column * 18, y));
    }

    private Slot playerSlot(Inventory inventory, int index, int x, int y) {
        boolean locked = index == this.backpackSlot;
        return new Slot(inventory, index, x, y, index < 9 ? Slot.Section.HOTBAR : Slot.Section.INVENTORY) {
            @Override
            public boolean mayPickup(Player player) {
                return !locked;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return !locked;
            }
        };
    }

    /**
     * @return whether a backpack can hold the stack: not another backpack, nor anything blacklisted
     */
    public static boolean canHold(ItemStack stack) {
        return !(stack.getItem() instanceof IBackpack) && !InventoryBlacklist.isBlacklisted(stack);
    }

    /**
     * Opens the backpack in the player's inventory slot, if they may: the first to open it becomes its owner, and with the latch upgrade
     * only its owner can.
     *
     * @return whether it opened
     */
    public static boolean open(ServerPlayer player, int slot) {
        ItemStack stack = player.getInventory().getItem(slot);
        BackpackVariant variant = BackpackInfo.getVariant(stack);
        if (variant == null)
            return false;

        UUID owner = BackpackInfo.getOwner(stack);
        if (owner == null)
            BackpackInfo.setOwner(stack, player.getUUID());
        else if (BackpackInfo.hasUpgrade(stack, BackpackUpgrade.LOCK) && !owner.equals(player.getUUID())) {
            player.sendOverlayMessage(Component.translatable("message.ironbackpacks.locked"));
            return false;
        }

        int size = variant.size().totalSize();
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.BACKPACK_OPEN.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        Component title = stack.getHoverName();
        // The client builds its copy of the menu from the slot and size written here (see ModMenus)
        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return title;
            }

            @Override
            public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player p) {
                return new BackpackMenu(windowId, inventory, slot, size);
            }

            @Override
            public void writeClientSideData(ServerPlayer target, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                buffer.writeVarInt(slot);
                buffer.writeVarInt(size);
            }
        });
        return true;
    }

    private void save() {
        if (!this.player.level().isClientSide() && this.backpack.getItem() instanceof IBackpack)
            BackpackInfo.setContents(this.backpack, this.contents.getItems());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            this.save();
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.BACKPACK_CLOSE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    // Open only while the backpack is still in its slot
    @Override
    public boolean stillValid(Player player) {
        return player.getInventory().getItem(this.backpackSlot) == this.backpack && this.backpack.getItem() instanceof IBackpack;
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) {
        // Number keys (and the off hand key) swap with the inventory directly, so the backpack's own slot is kept out here
        if (containerInput == ContainerInput.SWAP && buttonNum == this.backpackSlot)
            return;
        super.clicked(slotIndex, buttonNum, containerInput, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player))
            return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < this.size) {
            if (!this.moveItemStackTo(stack, this.size, this.slots.size(), true))
                return ItemStack.EMPTY;
        } else if (!canHold(stack) || !this.moveItemStackTo(stack, 0, this.size, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty())
            slot.set(ItemStack.EMPTY);
        else
            slot.setChanged();
        return copy;
    }

    // Layout (screen pixels), from 1.12

    public int getColumns() {
        return columns;
    }

    public int getRows() {
        return rows;
    }

    public int getWidth() {
        return Math.max(this.columns, 9) * 18 + BORDER_SIDE * 2;
    }

    public int getHeight() {
        return BORDER_TOP + this.rows * 18 + BUFFER_INVENTORY + 4 * 18 + BUFFER_HOTBAR + BORDER_BOTTOM;
    }

    public int getContainerInvWidth() {
        return this.columns * 18;
    }

    public int getContainerInvHeight() {
        return this.rows * 18;
    }

    public int getContainerInvXOffset() {
        return BORDER_SIDE + Math.max(0, (PLAYER_INV_WIDTH - this.getContainerInvWidth()) / 2);
    }

    public int getPlayerInvXOffset() {
        return BORDER_SIDE + Math.max(0, (this.getContainerInvWidth() - PLAYER_INV_WIDTH) / 2);
    }

    public int getPlayerInvHeight() {
        return 4 * 18 + BUFFER_HOTBAR;
    }
}
