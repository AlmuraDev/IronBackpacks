package gr8pefish.ironbackpacks.client.gui;

import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.container.BackpackMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * An open backpack, drawn from pieces of one texture so it fits any size up to 17 x 7.
 * <p>
 * All hail copygirl: the drawing is hers, from WearableBackpacks (with permission), as 1.12's was, with gr8pefish's change for seven rows.
 */
public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(IronBackpacks.MODID, "textures/gui/backpack_gui.png");
    private static final int TEXTURE_SIZE = 512;
    private static final int LABEL_COLOR = 0xFF404040;

    public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.getWidth(), menu.getHeight());
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, this.title, BackpackMenu.BORDER_SIDE + 1, 6, LABEL_COLOR, false);
        graphics.text(this.font, this.playerInventoryTitle, this.menu.getPlayerInvXOffset() + 1,
                BackpackMenu.BORDER_TOP + this.menu.getContainerInvHeight() + 3, LABEL_COLOR, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(graphics, mouseX, mouseY, partialTicks);

        int x = this.leftPos;
        int y = this.topPos;

        int b = BackpackMenu.BORDER_SIDE;
        int bTop = BackpackMenu.BORDER_TOP;
        int bBot = BackpackMenu.BORDER_BOTTOM;
        int w = this.imageWidth - b * 2;
        int h = this.menu.getContainerInvHeight();
        int pw = BackpackMenu.PLAYER_INV_WIDTH;
        int ph = this.menu.getPlayerInvHeight();
        int maxw = 17 * 18;
        int maxh = 7 * 18;
        int bufi = BackpackMenu.BUFFER_INVENTORY;

        int x1 = x;
        int x2 = x + b;
        int x3 = x + this.imageWidth - b;
        int px = x + this.menu.getPlayerInvXOffset();

        int tx1 = 4;
        int tx2 = tx1 + b + 2;
        int tx3 = tx2 + maxw + 2;
        int ty = 4;
        int tpx = 2 + b + 2 + (maxw - (pw + b * 2)) / 2 + 2;

        // Top
        quad(graphics, x1, y, tx1, ty, b, bTop);
        quad(graphics, x2, y, tx2, ty, w, bTop);
        quad(graphics, x3, y, tx3, ty, b, bTop);
        y += bTop;
        ty += bTop + 2;

        // Backpack background
        quad(graphics, x1, y, tx1, ty, b, h);
        quad(graphics, x2, y, tx2, ty, w, h);
        quad(graphics, x3, y, tx3, ty, b, h);
        // Backpack slots (v moved for seven rows)
        quad(graphics, x + this.menu.getContainerInvXOffset(), y, tx2, 274, this.menu.getContainerInvWidth(), h);
        y += h;
        ty += maxh + 2;

        // Between the backpack and the player's inventory
        if (this.menu.getColumns() > 9) {
            int sw = (w - (pw + b * 2)) / 2;
            quad(graphics, x1, y, tx1 - 2, ty, b, bBot);
            quad(graphics, x2, y, tx1 + b, ty, sw, bBot);
            quad(graphics, px - b, y, tpx, ty, pw + b * 2, bufi);
            quad(graphics, px + pw + b, y, tx3 - sw, ty, sw, bBot);
            quad(graphics, x3, y, tx3 + 2, ty, b, bBot);
        }
        ty += bufi + 2;
        if (this.menu.getColumns() <= 9)
            quad(graphics, x, y, tpx, ty, pw + b * 2, bufi);
        y += bufi;
        ty += bufi + 2;

        // Player inventory
        quad(graphics, px - b, y, tpx, ty, pw + b * 2, ph + bBot);
    }

    private static void quad(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
        if (width > 0 && height > 0)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, u, v, width, height, TEXTURE_SIZE, TEXTURE_SIZE);
    }
}
