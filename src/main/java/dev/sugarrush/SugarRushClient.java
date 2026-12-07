package dev.sugarrush;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class SugarRushClient implements ClientModInitializer {
    private boolean wasDown;

    @Override
    public void onInitializeClient() {
        // Right Shift opens the GUI (Esc closes it).
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean down = GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !wasDown && mc.currentScreen == null && mc.player != null) {
                mc.setScreen(new SugarRushScreen());
            }
            wasDown = down;
        });
    }
}
