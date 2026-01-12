package me.meqxsdev.elytraswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ElytraSwapClient implements ClientModInitializer {
	private static KeyBinding swapKey;
	
	@Override
	public void onInitializeClient() {
		// Register the keybind
		swapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.elytraswap.swap", // The translation key of the keybinding's name
			InputUtil.Type.KEYSYM, // The type of the keybinding, KEYSYM for keyboard, MOUSE for mouse.
			GLFW.GLFW_KEY_G, // The keycode of the key
			"category.elytraswap.general" // The translation key of the keybinding's category.
		));
		
		// Register tick event to check for key presses
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (swapKey.wasPressed() && client.player != null) {
				ElytraSwapHandler.handleSwap(client.player);
			}
		});
	}
}