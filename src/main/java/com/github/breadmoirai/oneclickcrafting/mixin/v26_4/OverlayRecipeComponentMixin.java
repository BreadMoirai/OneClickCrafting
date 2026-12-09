//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.mixin.v26_4;

import com.github.breadmoirai.oneclickcrafting.config.OneClickCraftingConfig;
import com.github.breadmoirai.oneclickcrafting.input.MouseButtons;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(OverlayRecipeComponent.class)
public abstract class OverlayRecipeComponentMixin {

   @Redirect(
      method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/input/MouseButtonEvent;isLeftMouse()Z"
      )
   )
   private boolean overrideLeftClickCondition(MouseButtonEvent click) {
      // Let right clicks through to the overlay entries when right click crafting is enabled.
      if (click.button() == MouseButtons.RIGHT && OneClickCraftingConfig.getInstance().isEnableRightClick())
         return true;
      return click.isLeftMouse();
   }
}
//?}
