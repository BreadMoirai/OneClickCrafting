package com.github.breadmoirai.oneclickcrafting.input;

import com.github.breadmoirai.oneclickcrafting.input.keymappings.v26_4.KeyMappings;
import com.github.breadmoirai.oneclickcrafting.input.keystate.v26_3.KeyState;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.Arrays;
import java.util.List;

public class OneClickCraftingInput {
   public final DropBinding drop;
   public final InputBindingImpl toggleHold;
   public final InputBindingImpl repeatLast;

   public OneClickCraftingInput() {
      drop = new DropBinding();
      toggleHold = new InputBindingImpl(
         "key.oneclickcrafting.toggle_hold"
      );
      repeatLast = new InputBindingImpl(
         "key.oneclickcrafting.repeat_last"
      );
   }

   public void registerBindings() {
      List<InputBindingImpl> bindings = Arrays.asList(toggleHold, repeatLast);
      for (InputBindingImpl binding : bindings) {
         binding.setBind(KeyMappings.register(binding.getId()));
      }
   }

   public static boolean isKeyDown(int keycode) {
      if (keycode == InputConstants.UNKNOWN.getValue()) return false;
      return KeyState.isDown(keycode);
   }

   public boolean isShiftDown() {
      return isKeyDown(InputConstants.KEY_LSHIFT) || isKeyDown(InputConstants.KEY_RSHIFT);
   }

   public boolean isControlDown() {
      return isKeyDown(InputConstants.KEY_LCONTROL) || isKeyDown(InputConstants.KEY_RCONTROL);
   }

   public boolean isAltDown() {
      return isKeyDown(InputConstants.KEY_LALT) || isKeyDown(InputConstants.KEY_RALT);
   }
}
