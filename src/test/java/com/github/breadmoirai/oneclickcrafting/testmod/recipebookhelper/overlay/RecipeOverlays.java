package com.github.breadmoirai.oneclickcrafting.testmod.recipebookhelper.overlay;

import com.github.breadmoirai.oneclickcrafting.testmod.mixin.v26_4.RecipeBookComponentOverlayAccessor;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;

/**
 * @since 26.4
 */
public final class RecipeOverlays {
   private RecipeOverlays() {
   }

   // MC 26.4 moved the overlay from RecipeBookPage up into RecipeBookComponent.
   public static OverlayRecipeComponent of(RecipeBookComponent<?> component, RecipeBookPage page) {
      return ((RecipeBookComponentOverlayAccessor) component).getOverlay();
   }
}
