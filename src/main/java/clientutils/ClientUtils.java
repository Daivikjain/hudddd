package clientutils;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ClientUtils implements ClientModInitializer {
    private static KeyMapping gammaKey;
    private static KeyMapping freelookKey;
    private static KeyMapping zoomKey;
    /** Created but never registered: it works in game but is hidden from the Controls screen and never saved. */
    private static KeyMapping freecamKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("clientutils", "main"));
        gammaKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.clientutils.gamma", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        freelookKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.clientutils.freelook", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.clientutils.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        freecamKey = new KeyMapping("key.clientutils.freecam", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, category);

        ClientTickEvents.END_CLIENT_TICK.register(ClientUtils::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            Freecam.reset();
            FreeLook.reset();
        });
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            Freecam.reset();
            FreeLook.reset();
            Zoom.setHeld(false);
            return;
        }

        while (gammaKey.consumeClick()) {
            Config cfg = Config.get();
            cfg.gammaEnabled = !cfg.gammaEnabled;
            Config.save();
            message(mc, "clientutils.msg.gamma", cfg.gammaEnabled);
        }

        while (freecamKey.consumeClick()) {
            Freecam.toggle(mc);
        }
        Freecam.tick(mc);

        FreeLook.tick(mc, freelookKey);
        Zoom.setHeld(zoomKey.isDown() && mc.screen == null);
    }

    public static void message(Minecraft mc, String key, boolean on) {
        if (!Config.get().messages || mc.player == null) return;
        Component state = Component.translatable(on ? "clientutils.on" : "clientutils.off");
        mc.player.displayClientMessage(Component.translatable(key, state), true);
    }
}
