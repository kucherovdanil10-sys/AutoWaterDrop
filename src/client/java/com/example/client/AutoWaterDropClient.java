package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class AutoWaterDropClient implements ClientModInitializer {
private static boolean enabled = false;
private static KeyMapping toggleKey;

@Override
public void onInitializeClient() {
    toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.autowaterdrop.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "category.autowaterdrop"
    ));

    ClientTickEvents.END_CLIENT_TICK.register(client -> {
        if (client.player == null || client.level == null) return;

        while (toggleKey.consumeClick()) {
            enabled = !enabled;
            client.player.displayClientMessage(Component.literal("Auto-Water: " + (enabled ? "ВКЛ" : "ВЫКЛ")), true);
        }

        if (!enabled) return;

        if (client.player.fallDistance > 3.0f && !client.player.isInWater()) {
            BlockHitResult hit = client.level.clip(new ClipContext(
                    client.player.position(),
                    client.player.position().add(0, -3.5, 0),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    client.player
            ));

            if (hit.getType() == HitResult.Type.BLOCK) {
                for (int i = 0; i < 9; i++) {
                    if (client.player.getInventory().getItem(i).is(Items.WATER_BUCKET)) {
                        client.player.getInventory().setSelectedSlot(i);
                        client.player.setXRot(90.0f);
                        if (client.gameMode != null) {
                            client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
                        }
                        break;
                    }
                }
            }
        }
    });
}
}
