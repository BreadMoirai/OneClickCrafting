//? >=26.3 {
package com.github.breadmoirai.oneclickcrafting.input.keystate.v26_3;

import com.mojang.blaze3d.platform.InputConstants;

public final class KeyState {
   private KeyState() {
   }

   // MC 26.3 (SDL) dropped the window argument.
   public static boolean isDown(int keycode) {
      return InputConstants.isKeyDown(keycode);
   }
}
//?}