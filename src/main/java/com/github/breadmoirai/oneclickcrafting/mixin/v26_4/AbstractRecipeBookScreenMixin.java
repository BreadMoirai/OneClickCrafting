//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.mixin.v26_4;

import com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MC 26.4 added vanilla keyboard handling that also places recipes: a "repeat last recipe" key (default R)
 * and keyboard activation (Space/Enter) of the focused recipe button. The mod already repeats the recipe from
 * its own "repeat last" key in a Fabric before-key-press callback, so swallow that key here instead of letting
 * vanilla place the recipe a second time (which crafts twice per key press).
 */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenMixin {
   @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
   private void oneclick$swallowRepeatKey(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
      Object self = this;
      if (!(self instanceof InventoryScreen || self instanceof CraftingScreen)) return;
      OneClickCraftingMod mod = OneClickCraftingMod.getInstance();
      if (mod != null
         && event.key() != InputConstants.UNKNOWN.getValue()
         && !((AbstractRecipeBookScreen<?>) self).isInputCaptured()
         && mod.input.repeatLast.matches(event.key())) {
         cir.setReturnValue(true);
      }
   }
}
//?}
