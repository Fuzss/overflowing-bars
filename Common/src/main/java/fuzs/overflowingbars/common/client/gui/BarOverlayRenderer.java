package fuzs.overflowingbars.common.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class BarOverlayRenderer {
    public static void renderHealthLevelBars(GuiGraphicsExtractor graphics, Player player, int leftHeight, boolean rowCount) {
        int posX = graphics.guiWidth() / 2 - 91;
        int posY = graphics.guiHeight() - leftHeight;
        HealthBarRenderer.INSTANCE.renderPlayerHealth(graphics, posX, posY, player);
        if (rowCount) {
            int allHearts = Mth.ceil(player.getHealth());
            RowCountRenderer.drawBarRowCount(graphics, posX - 2, posY, allHearts, true);
            int maxAbsorption = (20 - Mth.ceil(Math.min(20, allHearts) / 2.0F)) * 2;
            RowCountRenderer.drawBarRowCount(graphics,
                    posX - 2,
                    posY - 10,
                    Mth.ceil(player.getAbsorptionAmount()),
                    true,
                    maxAbsorption);
        }
    }

    public static void renderArmorLevelBar(GuiGraphicsExtractor graphics, Player player, int leftHeight, boolean rowCount) {
        int posX = graphics.guiWidth() / 2 - 91;
        int posY = graphics.guiHeight() - leftHeight;
        ArmorBarRenderer.renderArmorBar(graphics, posX, posY, player);
        if (rowCount) {
            RowCountRenderer.drawBarRowCount(graphics, posX - 2, posY, player.getArmorValue(), true);
        }
    }

    public static void renderToughnessLevelBar(GuiGraphicsExtractor graphics, Player player, int guiHeight, boolean rowCount, boolean leftSide, boolean matchVanilla) {
        int posX = graphics.guiWidth() / 2 + (leftSide ? -91 : 91);
        int posY = graphics.guiHeight() - guiHeight;
        ArmorBarRenderer.renderToughnessBar(graphics, posX, posY, player, leftSide, matchVanilla);
        if (rowCount && !matchVanilla) {
            int toughnessValue = Mth.floor(player.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
            RowCountRenderer.drawBarRowCount(graphics, posX - 2, posY, toughnessValue, leftSide);
        }
    }
}
