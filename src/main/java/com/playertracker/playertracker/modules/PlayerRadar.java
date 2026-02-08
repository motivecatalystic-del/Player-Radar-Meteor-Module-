package com.playertracker.playertracker.modules;

import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class PlayerRadar extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> maxDistance = sgGeneral.add(new IntSetting.Builder()
        .name("max-distance")
        .description("Maximum distance to show players")
        .defaultValue(100)
        .min(10)
        .sliderMax(500)
        .build()
    );

    private final Setting<SettingColor> textColor = sgGeneral.add(new ColorSetting.Builder()
        .name("text-color")
        .description("Color of the player names")
        .defaultValue(new SettingColor(0, 255, 0))
        .build()
    );

    public PlayerRadar() {
        super(Categories.Player, "player-radar", "Shows nearby players on screen");
    }

    @EventHandler
    private void onRender2D(Render2DEvent event) {
        if (mc.world == null || mc.player == null) return;

        TextRenderer renderer = TextRenderer.get();
        int yOffset = 10;

        for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;

            double distance = mc.player.distanceTo(player);

            if (distance <= maxDistance.get()) {
                String name = player.getName().getString();
                String text = String.format("%s (%.1fm)", name, distance);

                renderer.begin(1.0, false, true);
                renderer.render(text, 10, yOffset, textColor.get(), true);
                renderer.end();

                yOffset += 12;
            }
        }
    }
}
