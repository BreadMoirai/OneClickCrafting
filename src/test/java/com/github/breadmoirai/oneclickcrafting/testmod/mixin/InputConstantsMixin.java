package com.github.breadmoirai.oneclickcrafting.testmod.mixin;

import com.github.breadmoirai.oneclickcrafting.testmod.inputhelper.VirtualKeyState;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes keys the test holds down with {@link VirtualKeyState} read as pressed. Which parameters
 * {@code isKeyDown} takes depends on the version (a raw window handle, a Window, none from 26.3 on), so the key
 * is read as a captured argument and the injection does not depend on the signature.
 */
@Mixin(InputConstants.class)
public class InputConstantsMixin {
   @ModifyReturnValue(method = "isKeyDown", at = @At("RETURN"))
   private static boolean oneclick$isKeyDown(boolean original, @Local(argsOnly = true) int key) {
      return original || VirtualKeyState.isHeld(key);
   }
}
