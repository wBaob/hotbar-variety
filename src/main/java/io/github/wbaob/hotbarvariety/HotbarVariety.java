package io.github.wbaob.hotbarvariety;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import org.lwjgl.glfw.GLFW;

public final class HotbarVariety implements ClientModInitializer {
    private static Options options;
    private static KeyMapping toggle;
    private static KeyMapping settings;
    private static boolean toggleHeld;
    private static boolean enabled;
    private static LocalPlayer pendingPlayer;

    @Override
    public void onInitializeClient() {
        options = Options.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("hotbar_variety", "building"));
        toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.hotbar_variety.toggle", GLFW.GLFW_KEY_R, category));
        settings = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.hotbar_variety.settings", GLFW.GLFW_KEY_UNKNOWN, category));
        ClientTickEvents.START_CLIENT_TICK.register(HotbarVariety::update);
    }

    public static void placedBlock(LocalPlayer player) {
        if (enabled) {
            pendingPlayer = player;
        }
    }

    private static void update(Minecraft client) {
        boolean pressed = toggle.isDown() && !toggleHeld;
        toggleHeld = toggle.isDown();
        boolean openSettings = settings.consumeClick();
        while (settings.consumeClick()) {
            // Drain repeated presses.
        }
        LocalPlayer player = client.player;
        LocalPlayer placedBy = pendingPlayer;
        pendingPlayer = null;
        if (player == null || client.gui.screen() != null) {
            return;
        }
        if (openSettings || (pressed && player.isShiftKeyDown())) {
            client.gui.setScreen(new VarietyScreen(options));
            return;
        }
        if (pressed) {
            enabled = !enabled;
            player.sendOverlayMessage(Component.translatable(enabled
                    ? "message.hotbar_variety.on" : "message.hotbar_variety.off"));
            if (options.sound) {
                player.playSound(enabled ? SoundEvents.TRIPWIRE_CLICK_OFF : SoundEvents.TRIPWIRE_CLICK_ON,
                        0.5F, 1.0F);
            }
        }
        if (enabled && placedBy == player && !player.isSpectator()) {
            selectNextBlock(player.getInventory());
        }
    }

    private static void selectNextBlock(Inventory inventory) {
        int chosenSlot = -1;
        int totalWeight = 0;
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            var stack = inventory.getItem(slot);
            if (options.locked[slot] || stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
                continue;
            }
            int weight = options.weighted ? stack.getCount() : 1;
            totalWeight += weight;
            if (ThreadLocalRandom.current().nextInt(totalWeight) < weight) {
                chosenSlot = slot;
            }
        }
        if (chosenSlot >= 0) {
            inventory.setSelectedSlot(chosenSlot);
        }
    }
}
