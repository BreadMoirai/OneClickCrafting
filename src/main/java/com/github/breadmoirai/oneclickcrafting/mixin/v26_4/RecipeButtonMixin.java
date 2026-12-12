//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.mixin.v26_4;

import com.github.breadmoirai.oneclickcrafting.config.OneClickCraftingConfig;
import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import com.github.breadmoirai.oneclickcrafting.recipebook.ref.v21_6.OneClickRecipes;
import com.github.breadmoirai.oneclickcrafting.input.MouseButtons;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MC 26.4 turned recipe book entries into regular {@link AbstractButton}s whose {@code onPress} places the
 * recipe, so clicks are observed there instead of in {@code RecipeBookPage.mouseClicked}.
 */
@Mixin(RecipeButton.class)
public abstract class RecipeButtonMixin extends AbstractButton {
   public RecipeButtonMixin(int x, int y, int width, int height, Component message) {
      super(x, y, width, height, message);
   }

   // Vanilla only accepts left clicks (right click opens the overlay of multi-recipe buttons).
   // Accept right click on single-recipe buttons so it can craft when enabled.
   @Override
   public boolean isValidClickButton(MouseButtonInfo buttonInfo) {
      if (buttonInfo.button() == MouseButtons.RIGHT
         && OneClickCraftingConfig.getInstance().isEnableRightClick()
         && ((RecipeButton) (Object) this).isOnlyOption()) {
         return true;
      }
      return super.isValidClickButton(buttonInfo);
   }

   @Inject(method = "onPress(Lnet/minecraft/client/input/InputWithModifiers;)V", at = @At("TAIL"))
   private void oneclick$onPress(InputWithModifiers input, CallbackInfo ci) {
      if (!(input instanceof MouseButtonEvent click)) return;
      RecipeButton self = (RecipeButton) (Object) this;
      OneClickEvents.RECIPE_CLICK.invoker().onRecipeClick(OneClickRecipes.of(self.getCurrentRecipe()), MouseButtons.toInternal(click.button()));
   }
}
//?}
