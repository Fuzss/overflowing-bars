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
    private static final Identifier TINY_NUMBERS_LOCATION = OverflowingBars.id("textures/font/tiny_numbers.png");

    public static void drawBarRowCount(GuiGraphicsExtractor graphics, int posX, int posY, int barValue, boolean left) {
        drawBarRowCount(graphics, posX, posY, barValue, left, 20);
    }

    public static void drawBarRowCount(GuiGraphicsExtractor graphics, int posX, int posY, int barValue, boolean left, int maxRowCount) {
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

            for (int i = 0; i < numberDigits.length; i++) {
                drawBorderedSprite(graphics, 3, 5, posX - 4 * i, posY + 2, 5 * numberDigits[i], 0, textColor);
            }

            drawBorderedSprite(graphics, 3, 5, posX + 4, posY + 2, 0, 7, textColor);
        }
    }

    private static int[] getNumberDigits(int numberValue) {
        // The result is in reverse order.
        int digitCount = numberValue == 0 ? 1 : (int) Math.log10(numberValue) + 1;
        int[] numberDigits = new int[digitCount];
        for (int i = 0; i < digitCount; i++) {
            numberDigits[i] = numberValue % 10;
            numberValue /= 10;
        }

        return numberDigits;
    }

    private static void drawBorderedSprite(GuiGraphicsExtractor graphics, int width, int height, int posX, int posY, int textureX, int textureY, int textColor) {
        // drop shadow on all sides
        int backgroundColor = ARGB.opaque(0);
        graphics.blit(GuiPipeline.TEXTURED,
                TINY_NUMBERS_LOCATION,
                posX - 1,
                posY,
                textureX,
                textureY,
                width,
                height,
                256,
                256,
                backgroundColor);
        graphics.blit(GuiPipeline.TEXTURED,
                TINY_NUMBERS_LOCATION,
                posX + 1,
                posY,
                textureX,
                textureY,
                width,
                height,
                256,
                256,
                backgroundColor);
        graphics.blit(GuiPipeline.TEXTURED,
                TINY_NUMBERS_LOCATION,
                posX,
                posY - 1,
                textureX,
                textureY,
                width,
                height,
                256,
                256,
                backgroundColor);
        graphics.blit(GuiPipeline.TEXTURED,
                TINY_NUMBERS_LOCATION,
                posX,
                posY + 1,
                textureX,
                textureY,
                width,
                height,
                256,
                256,
                backgroundColor);
        // actual number
        graphics.blit(GuiPipeline.TEXTURED,
                TINY_NUMBERS_LOCATION,
                posX,
                posY,
                textureX,
                textureY,
                width,
                height,
                256,
                256,
                textColor);
    }
}
