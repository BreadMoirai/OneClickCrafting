//? >=1.21.9 <26.3 {
/*package com.github.breadmoirai.oneclickcrafting.input.keystate.v26_3;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

public final class KeyState {
   private KeyState() {
   }

   public static boolean isDown(int keycode) {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), keycode);
   }
}
*///?}