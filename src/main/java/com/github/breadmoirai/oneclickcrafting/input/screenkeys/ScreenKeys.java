package com.github.breadmoirai.oneclickcrafting.input.screenkeys;

import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.IntConsumer;

/**
 * @since 1.21.9
 */
public final class ScreenKeys {
   private ScreenKeys() {
   }

   public static void onKeyPress(Screen screen, IntConsumer onKey) {
      ScreenKeyboardEvents.beforeKeyPress(screen).register((screen2, key) -> onKey.accept(key.key()));
   }
}
