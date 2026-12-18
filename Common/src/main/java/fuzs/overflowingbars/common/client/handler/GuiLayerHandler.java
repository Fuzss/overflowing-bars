package fuzs.overflowingbars.common.client.handler;

import fuzs.overflowingbars.common.OverflowingBars;
import fuzs.overflowingbars.common.client.gui.BarOverlayRenderer;
import fuzs.overflowingbars.common.config.ClientConfig;
import fuzs.puzzleslib.common.api.client.core.v2.context.HudLayersContext;
import fuzs.puzzleslib.common.api.client.gui.v2.ScreenHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public class GuiLayerHandler {
    public static final Identifier TOUGHNESS_LEVEL_LEFT_ID = OverflowingBars.id("toughness_level/left");
    public static final Identifier TOUGHNESS_LEVEL_RIGHT_ID = OverflowingBars.id("toughness_level/right");
    public static final Identifier TOUGHNESS_LEVEL_RIGHT_MOUNTED_ID = OverflowingBars.id("toughness_level/right/mounted");

    public static void onRenderPlayerHealth(GuiGraphicsExtractor guiGraphics) {
        Player player = getCameraPlayer();
        if (player != null) {
            ClientConfig.IconRowConfig config = OverflowingBars.CONFIG.get(ClientConfig.class).health;
            int guiHeight = ScreenHelper.getLeftStatusBarHeight(HudLayersContext.PLAYER_HEALTH);
            guiHeight += config.manualRowShift();
            BarOverlayRenderer.renderHealthLevelBars(guiGraphics, player, guiHeight, config.allowCount);
        }
    }

    public static void onRenderArmorLevel(GuiGraphicsExtractor guiGraphics) {
        Player player = getCameraPlayer();
        if (player != null) {
            ClientConfig.AbstractArmorRowConfig config = OverflowingBars.CONFIG.get(ClientConfig.class).armor;
            int guiHeight = ScreenHelper.getLeftStatusBarHeight(HudLayersContext.ARMOR_LEVEL);
            guiHeight += config.manualRowShift();
            BarOverlayRenderer.renderArmorLevelBar(guiGraphics, player, guiHeight, config.allowCount);
        }
    }

    public static void onRenderToughnessLevel(GuiGraphicsExtractor guiGraphics, Identifier heightProviderLocation, ClientConfig.HudSide hudSide) {
        ClientConfig.ToughnessRowConfig config = OverflowingBars.CONFIG.get(ClientConfig.class).toughness;
        Player player = getCameraPlayer();
        if (config.hudSide == hudSide && config.armorToughnessBar && player != null) {
            int guiHeight;
            if (hudSide == ClientConfig.HudSide.LEFT) {
                guiHeight = ScreenHelper.getLeftStatusBarHeight(heightProviderLocation);
            } else {
                guiHeight = ScreenHelper.getRightStatusBarHeight(heightProviderLocation);
            }

            guiHeight += config.manualRowShift();
            BarOverlayRenderer.renderToughnessLevelBar(guiGraphics,
                    player,
                    guiHeight,
                    config.allowCount,
                    hudSide == ClientConfig.HudSide.LEFT,
                    !config.allowToughnessLayers);
        }
    }

    @Nullable
    private static Player getCameraPlayer() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.gui.hud.isHidden() && minecraft.gameMode.canHurtPlayer()) {
            return minecraft.gui.hud.getCameraPlayer();
        } else {
            return null;
        }
    }
}
