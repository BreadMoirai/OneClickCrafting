package com.github.breadmoirai.oneclickcrafting.recipebook.placer;

import com.github.breadmoirai.oneclickcrafting.mixin.v26_4.RecipePlacementAccessor;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

/**
 * @since 26.4
 */
public final class RecipePlacer {
   private RecipePlacer() {
   }

   public static boolean place(RecipeBookComponent<?> component, RecipeCollection collection, RecipeDisplayId id, boolean shift) {
      RecipePlacementAccessor accessor = (RecipePlacementAccessor) component;
      // MC 26.4 made tryPlaceRecipe void; mirror its early-out guard to know whether a placement happens.
      if (!collection.isCraftable(id) && id.equals(accessor.getLastPlacedRecipe())) return false;
      accessor.callTryPlaceRecipe(collection, id, shift);
      return true;
   }
}
