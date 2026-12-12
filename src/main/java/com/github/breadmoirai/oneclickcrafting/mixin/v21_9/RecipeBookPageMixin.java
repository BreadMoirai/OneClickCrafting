//? >=1.21.9 <26.4 {
/*package com.github.breadmoirai.oneclickcrafting.mixin.v21_9;

import com.github.breadmoirai.oneclickcrafting.client.OneClickHooks;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(RecipeBookPage.class)
public abstract class RecipeBookPageMixin {

   @Shadow @Final private List<RecipeButton> buttons;
   @Shadow @Nullable private RecipeDisplayId lastClickedRecipe;
   @Shadow @Nullable private RecipeCollection lastClickedRecipeCollection;

   // Ordinal 3: a RecipeButton was clicked (returns true). The 5 returns are:
   //   0 — overlay handled or dismissed, 1/2 — arrow buttons, 3 — button hit, 4 — miss.
   // lastClickedRecipe is set by normal code for left-click only; find the button
   // by mouse position to handle both left-click (fire) and right-click (single-option only).
   // For right-click on single-option: set lastClickedRecipe/lastClickedRecipeCollection so
   // that RecipeBookComponent.mouseClicked calls tryPlaceRecipe after we return.
   @Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;IIIIZ)Z", at = @At(value = "RETURN", ordinal = 3))
   private void onButtonClicked(MouseButtonEvent click, int left, int top, int width, int height, boolean filtering, CallbackInfoReturnable<Boolean> cir) {
      for (RecipeButton button : this.buttons) {
         if (!button.isMouseOver(click.x(), click.y())) continue;
         int action = OneClickHooks.recipeButtonAction(click.button(), button.isOnlyOption());
         // a right click on the only option has the book place it once this returns
         if (action == 1) {
            this.lastClickedRecipe = button.getCurrentRecipe();
            this.lastClickedRecipeCollection = button.getCollection();
         }
         if (action >= 0) OneClickHooks.recipeClicked(button.getCurrentRecipe(), action);
         return;
      }
   }
}
*///?}
