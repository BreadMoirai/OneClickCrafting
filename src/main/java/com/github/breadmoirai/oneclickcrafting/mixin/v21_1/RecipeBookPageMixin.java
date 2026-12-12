//? 1.21.1 {
/*package com.github.breadmoirai.oneclickcrafting.mixin.v21_1;

import com.github.breadmoirai.oneclickcrafting.client.OneClickHooks;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.RecipeHolder;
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
   @Shadow @Nullable private RecipeHolder<?> lastClickedRecipe;
   @Shadow @Nullable private RecipeCollection lastClickedRecipeCollection;

   @Inject(method = "mouseClicked(DDIIIII)Z", at = @At(value = "RETURN", ordinal = 3))
   private void onButtonClicked(double mouseX, double mouseY, int btn, int left, int top, int width, int height, CallbackInfoReturnable<Boolean> cir) {
      for (RecipeButton button : this.buttons) {
         if (!button.isMouseOver(mouseX, mouseY)) continue;
         RecipeHolder<?> recipe = button.getRecipe();
         if (recipe == null) return;
         int action = OneClickHooks.recipeButtonAction(btn, button.isOnlyOption());
         // a right click on the only option has the book place it once this returns
         if (action == 1) {
            this.lastClickedRecipe = recipe;
            this.lastClickedRecipeCollection = button.getCollection();
         }
         if (action >= 0) OneClickHooks.recipeClicked(recipe, action);
         return;
      }
   }
}
*///? }
