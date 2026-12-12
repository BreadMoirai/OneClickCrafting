//? <1.21.9 {
/*package com.github.breadmoirai.oneclickcrafting.input.screenkeys.v21_9;

import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.IntConsumer;

public final class ScreenKeys {
   private ScreenKeys() {
   }

   // Calls onKey with the key code before the screen handles a key press.
   public static void onKeyPress(Screen screen, IntConsumer onKey) {
      ScreenKeyboardEvents.beforeKeyPress(screen).register((screen2, key, scancode, modifiers) -> onKey.accept(key));
   }
}
*///? }