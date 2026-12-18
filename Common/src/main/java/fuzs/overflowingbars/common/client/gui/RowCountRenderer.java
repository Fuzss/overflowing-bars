package fuzs.overflowingbars.common.client.gui;

import fuzs.overflowingbars.common.OverflowingBars;
import fuzs.overflowingbars.common.config.ClientConfig;
import fuzs.puzzleslib.common.api.client.gui.v2.GuiGraphicsHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;

public class RowCountRenderer {
    private static final int TINY_NUMBER_WIDTH = 3;
    private static final int TINY_NUMBER_HEIGHT = 5;
    private static final Identifier[] TINY_NUMBER_SPRITES = {
            OverflowingBars.id("hud/row_count/zero"),
            OverflowingBars.id("hud/row_count/one"),
            OverflowingBars.id("hud/row_count/two"),
            OverflowingBars.id("hud/row_count/three"),
            OverflowingBars.id("hud/row_count/four"),
            OverflowingBars.id("hud/row_count/five"),
            OverflowingBars.id("hud/row_count/six"),
            OverflowingBars.id("hud/row_count/seven"),
            OverflowingBars.id("hud/row_count/eight"),
            OverflowingBars.id("hud/row_count/nine")
    };
    private static final Identifier TINY_NUMBER_CROSS_SPRITE = OverflowingBars.id("hud/row_count/cross");

    public static void blitBarRowCount(GuiGraphicsExtractor graphics, int posX, int posY, int barValue, boolean left) {
        blitBarRowCount(graphics, posX, posY, barValue, left, 20);
    }

    public static void blitBarRowCount(GuiGraphicsExtractor graphics, int posX, int posY, int barValue, boolean left, int maxRowCount) {
        if (barValue <= 0 || maxRowCount <= 0) {
            return;
        }

        float rowCount = barValue / (float) maxRowCount;
        int numberValue;
        if (OverflowingBars.CONFIG.get(ClientConfig.class).rowCount.countFullRowsOnly) {
            numberValue = Mth.floor(rowCount);
        } else {
            numberValue = Mth.ceil(rowCount);
        }

        if (numberValue <= 0) {
            return;
        }

        DyeColor rowCountColor = OverflowingBars.CONFIG.get(ClientConfig.class).rowCount.rowCountColor;
        int textColor = ARGB.opaque(CommonColors.TEXTURE_TINT_COLORS.pick(rowCountColor));
        if (OverflowingBars.CONFIG.get(ClientConfig.class).rowCount.numberRenderer
                == ClientConfig.NumberRenderer.FONT) {
            Font font = Minecraft.getInstance().font;
            String text = numberValue + "x";
            if (left) {
                posX -= font.width(text);
            } else {
                posX += 5;
            }

            GuiGraphicsHelper.prepare8xTextOutline(graphics,
                    font,
                    Component.literal(text),
                    posX,
                    posY + 1,
                    textColor,
                    ARGB.opaque(0));
        } else {
            int[] numberDigits = getNumberDigits(numberValue);
            if (left) {
                posX -= 7;
            } else {
                posX += 4 * numberDigits.length;
            }

            for (int index = 0; index < numberDigits.length; index++) {
                blitBorderedSprite(graphics,
                        posX - 4 * index,
                        posY + 2,
                        TINY_NUMBER_SPRITES[numberDigits[index]],
                        textColor);
            }

            blitBorderedSprite(graphics, posX + 4, posY + 2, TINY_NUMBER_CROSS_SPRITE, textColor);
        }
    }

    private static int[] getNumberDigits(int numberValue) {
        // The result is in reverse order.
        int digitCount = numberValue == 0 ? 1 : (int) Math.log10(numberValue) + 1;
        int[] numberDigits = new int[digitCount];
        for (int index = 0; index < digitCount; index++) {
            numberDigits[index] = numberValue % 10;
            numberValue /= 10;
        }

        return numberDigits;
    }

    private static void blitBorderedSprite(GuiGraphicsExtractor graphics, int posX, int posY, Identifier sprite, int textColor) {
        // Blit drop shadow on all sides.
        int backgroundColor = ARGB.opaque(0);
        graphics.blitSprite(GuiPipeline.TEXTURED,
                sprite,
                posX - 1,
                posY,
                TINY_NUMBER_WIDTH,
                TINY_NUMBER_HEIGHT,
                backgroundColor);
        graphics.blitSprite(GuiPipeline.TEXTURED,
                sprite,
                posX + 1,
                posY,
                TINY_NUMBER_WIDTH,
                TINY_NUMBER_HEIGHT,
                backgroundColor);
        graphics.blitSprite(GuiPipeline.TEXTURED,
                sprite,
                posX,
                posY - 1,
                TINY_NUMBER_WIDTH,
                TINY_NUMBER_HEIGHT,
                backgroundColor);
        graphics.blitSprite(GuiPipeline.TEXTURED,
                sprite,
                posX,
                posY + 1,
                TINY_NUMBER_WIDTH,
                TINY_NUMBER_HEIGHT,
                backgroundColor);
        // Blit the actual number.
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, posX, posY, TINY_NUMBER_WIDTH, TINY_NUMBER_HEIGHT, textColor);
    }
}
