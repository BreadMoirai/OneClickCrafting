//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.mixin.v26_4;

import com.github.breadmoirai.oneclickcrafting.config.OneClickCraftingConfig;
import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import com.github.breadmoirai.oneclickcrafting.recipebook.ref.v21_6.OneClickRecipes;
import com.github.breadmoirai.oneclickcrafting.input.MouseButtons;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$OverlayRecipeButton")
public abstract class OverlayRecipeButtonMixin extends AbstractWidget {
   @Shadow
   @Final
   private RecipeDisplayId recipe;

   public OverlayRecipeButtonMixin(int x, int y, int width, int height, Component message) {
      super(x, y, width, height, message);
   }

   @Override
   public boolean isValidClickButton(MouseButtonInfo buttonInfo) {
      if (buttonInfo.button() == MouseButtons.RIGHT && OneClickCraftingConfig.getInstance().isEnableRightClick()) {
         return true;
      }
      return super.isValidClickButton(buttonInfo);
   }

   @Inject(method = "onPress(Lnet/minecraft/client/input/InputWithModifiers;)V", at = @At("TAIL"))
   private void oneclick$onPress(InputWithModifiers input, CallbackInfo ci) {
      if (!(input instanceof MouseButtonEvent click)) return;
      OneClickEvents.RECIPE_CLICK.invoker().onRecipeClick(OneClickRecipes.of(this.recipe), MouseButtons.toInternal(click.button()));
   }
}
//?}
