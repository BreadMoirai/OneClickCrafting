//? >=26.1 <26.4 {
/*package com.github.breadmoirai.oneclickcrafting.testmod.recipebookhelper.overlay.v26_4;

import com.github.breadmoirai.oneclickcrafting.testmod.mixin.v26_1.RecipeBookPageOverlayAccessor;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;

public final class RecipeOverlays {
   private RecipeOverlays() {
   }

   // Before 26.4 the overlay lives in the RecipeBookPage.
   public static OverlayRecipeComponent of(RecipeBookComponent<?> component, RecipeBookPage page) {
      return ((RecipeBookPageOverlayAccessor) page).getOverlay();
   }
}
*///?}