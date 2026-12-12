//? >=1.21.9 <26.4 {
/*package com.github.breadmoirai.oneclickcrafting.recipebook.placer.v26_4;

import com.github.breadmoirai.oneclickcrafting.mixin.v21_9.RecipePlacementAccessor;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

public final class RecipePlacer {
   private RecipePlacer() {
   }

   public static boolean place(RecipeBookComponent<?> component, RecipeCollection collection, RecipeDisplayId id, boolean shift) {
      return ((RecipePlacementAccessor) component).callTryPlaceRecipe(collection, id, shift);
   }
}
*///?}