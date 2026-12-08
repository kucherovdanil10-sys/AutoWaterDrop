package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;

public class AutoWaterDropClient implements ClientModInitializer {
private static boolean enabled = false;
private static KeyBinding toggleKey;

@Override
public void onInitializeClient() {
    toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.autowaterdrop.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "category.autowaterdrop"
    ));

    ClientTickEvents.END_CLIENT_TICK.register(client -> {
        if (client.player == null || client.world == null) return;

        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            client.player.sendMessage(Text.literal("Auto-Water: " + (enabled ? "ВКЛ" : "ВЫКЛ")), true);
        }

        if (!enabled) return;

        if (client.player.fallDistance > 3.0f && !client.player.isTouchingWater()) {
            BlockHitResult hit = client.world.raycast(new RaycastContext(
                    client.player.getPos(),
                    client.player.getPos().add(0, -3.5, 0),
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    client.player
            ));

            if (hit.getType() == HitResult.Type.BLOCK) {
                for (int i = 0; i < 9; i++) {
                    if (client.player.getInventory().getStack(i).getItem() == Items.WATER_BUCKET) {
                        client.player.getInventory().selectedSlot = i;
                        client.player.setPitch(90.0f);
                        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
                        break;
                    }
                }
            }
        }
    });
}
}