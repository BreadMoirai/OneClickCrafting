package com.github.breadmoirai.oneclickcrafting.input.keystate;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * @since 26.3
 */
public final class KeyState {
   private KeyState() {
   }

   // MC 26.3 (SDL) dropped the window argument.
   public static boolean isDown(int keycode) {
      return InputConstants.isKeyDown(keycode);
   }
}
