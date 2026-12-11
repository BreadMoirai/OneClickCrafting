package com.github.breadmoirai.oneclickcrafting.recipebook;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.recipebook.v26_4.OneClickRecipeBookImpl;

public interface OneClickRecipeBook {
   static OneClickRecipeBook getInstance() {
      return new OneClickRecipeBookImpl();
   }

   int selectLast(boolean isShift);

   /**
    * Whether the last recipe the player clicked can be crafted from what is in the inventory now. Has no side
    * effects (unlike {@link #selectLast}, which places the recipe and plays a sound).
    */
   boolean canCraftLast();

   OneClickItemStack recipeResult(int recipeId);

}