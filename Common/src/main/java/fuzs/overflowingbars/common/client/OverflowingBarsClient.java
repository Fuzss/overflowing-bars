package fuzs.overflowingbars.common.client;

import fuzs.overflowingbars.common.OverflowingBars;
import fuzs.overflowingbars.common.client.gui.HealthBarRenderer;
import fuzs.overflowingbars.common.client.handler.GuiLayerHandler;
import fuzs.overflowingbars.common.client.helper.ChatOffsetHelper;
import fuzs.overflowingbars.common.client.init.ModEnumConstants;
import fuzs.overflowingbars.common.config.ClientConfig;
import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v2.context.HudLayersContext;
import fuzs.puzzleslib.common.api.client.event.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;

public class OverflowingBarsClient implements ClientModConstructor {

    @Override
    public void onConstructMod() {
        ModEnumConstants.bootstrap();
        registerEventHandlers();
    }

    private static void registerEventHandlers() {
        ClientTickEvents.START.register(HealthBarRenderer.INSTANCE::onStartTick);
    }

    @Override
    public void onRegisterHudLayers(HudLayersContext context) {
        if (OverflowingBars.CONFIG.get(ClientConfig.class).health.allowHealthLayers) {
            context.replaceHudLayer(HudLayersContext.PLAYER_HEALTH, (HudLayersContext.Layer layer) -> {
                return GuiLayerHandler::onRenderPlayerHealth;
            });
            context.addLeftHeightProvider(HudLayersContext.PLAYER_HEALTH, (Player player) -> {
                return (ChatOffsetHelper.twoHealthRows(player) ? 20 : 10)
                        + OverflowingBars.CONFIG.get(ClientConfig.class).health.manualRowShift();
            });
        }
        if (OverflowingBars.CONFIG.get(ClientConfig.class).armor.allowArmorLayers) {
            context.replaceHudLayer(HudLayersContext.ARMOR_LEVEL, (HudLayersContext.Layer layer) -> {
                return GuiLayerHandler::onRenderArmorLevel;
            });
            context.addLeftHeightProvider(HudLayersContext.ARMOR_LEVEL, (Player player) -> {
                if (ChatOffsetHelper.armorRow(player)) {
                    return 10 + OverflowingBars.CONFIG.get(ClientConfig.class).armor.manualRowShift();
                } else {
                    return 0;
                }
            });
        }
        context.registerHudLayer(HudLayersContext.ARMOR_LEVEL,
                GuiLayerHandler.TOUGHNESS_LEVEL_LEFT_ID,
                (GuiGraphicsExtractor graphics) -> {
                    GuiLayerHandler.onRenderToughnessLevel(graphics,
                            GuiLayerHandler.TOUGHNESS_LEVEL_LEFT_ID,
                            ClientConfig.HudSide.LEFT);
                });
        context.registerHudLayer(HudLayersContext.FOOD_LEVEL,
                GuiLayerHandler.TOUGHNESS_LEVEL_RIGHT_ID,
                (GuiGraphicsExtractor graphics) -> {
                    Hud hud = Minecraft.getInstance().gui.hud;
                    int vehicleMaxHearts = hud.getVehicleMaxHearts(hud.getPlayerVehicleWithHealth());
                    if (vehicleMaxHearts == 0) {
                        GuiLayerHandler.onRenderToughnessLevel(graphics,
                                GuiLayerHandler.TOUGHNESS_LEVEL_RIGHT_ID,
                                ClientConfig.HudSide.RIGHT);
                    }
                });
        context.registerHudLayer(HudLayersContext.VEHICLE_HEALTH,
                GuiLayerHandler.TOUGHNESS_LEVEL_RIGHT_MOUNTED_ID,
                (GuiGraphicsExtractor graphics) -> {
                    Hud hud = Minecraft.getInstance().gui.hud;
                    int vehicleMaxHearts = hud.getVehicleMaxHearts(hud.getPlayerVehicleWithHealth());
                    if (vehicleMaxHearts != 0) {
                        GuiLayerHandler.onRenderToughnessLevel(graphics,
                                GuiLayerHandler.TOUGHNESS_LEVEL_RIGHT_MOUNTED_ID,
                                ClientConfig.HudSide.RIGHT);
                    }
                });
        context.addLeftHeightProvider(GuiLayerHandler.TOUGHNESS_LEVEL_LEFT_ID, (Player player) -> {
            if (!ChatOffsetHelper.toughnessRow(player)) {
                return 0;
            }

            if (OverflowingBars.CONFIG.get(ClientConfig.class).toughness.hudSide != ClientConfig.HudSide.LEFT) {
                return 0;
            }

            return 10 + OverflowingBars.CONFIG.get(ClientConfig.class).toughness.manualRowShift();
        });
        context.addRightHeightProvider(GuiLayerHandler.TOUGHNESS_LEVEL_RIGHT_ID, (Player player) -> {
            Hud hud = Minecraft.getInstance().gui.hud;
            int vehicleMaxHearts = hud.getVehicleMaxHearts(hud.getPlayerVehicleWithHealth());
            if (vehicleMaxHearts != 0 || !ChatOffsetHelper.toughnessRow(player)) {
                return 0;
            }

            if (OverflowingBars.CONFIG.get(ClientConfig.class).toughness.hudSide != ClientConfig.HudSide.RIGHT) {
                return 0;
            }

            return 10 + OverflowingBars.CONFIG.get(ClientConfig.class).toughness.manualRowShift();
        });
        context.addRightHeightProvider(GuiLayerHandler.TOUGHNESS_LEVEL_RIGHT_MOUNTED_ID, (Player player) -> {
            Hud hud = Minecraft.getInstance().gui.hud;
            int vehicleMaxHearts = hud.getVehicleMaxHearts(hud.getPlayerVehicleWithHealth());
            if (vehicleMaxHearts == 0 || !ChatOffsetHelper.toughnessRow(player)) {
                return 0;
            }

            if (OverflowingBars.CONFIG.get(ClientConfig.class).toughness.hudSide != ClientConfig.HudSide.RIGHT) {
                return 0;
            }

            return 10 + OverflowingBars.CONFIG.get(ClientConfig.class).toughness.manualRowShift();
        });
    }
}
