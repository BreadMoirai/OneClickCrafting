//? >=1.21.2 <=1.21.8 {
/*package com.github.breadmoirai.oneclickcrafting.recipebook.placer.v26_4;

import com.github.breadmoirai.oneclickcrafting.mixin.v21_2.RecipePlacementAccessor;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

// Before 1.21.9, tryPlaceRecipe has no shift parameter.
public final class RecipePlacer {
   private RecipePlacer() {
   }

   public static boolean place(RecipeBookComponent<?> component, RecipeCollection collection, RecipeDisplayId id, boolean shift) {
      ((RecipePlacementAccessor) component).callTryPlaceRecipe(collection, id);
      return true;
   }
}
*///?}