package com.github.breadmoirai.oneclickcrafting.recipebook;

import com.github.breadmoirai.oneclickcrafting.recipebook.v21_6.OneClickRecipeBookImpl;

public interface OneClickRecipeBook {
   static OneClickRecipeBook getInstance() {
      return new OneClickRecipeBookImpl();
   }

   /** Places the recipe the player clicked last. Returns it, or null if nothing was placed. */
   OneClickRecipe selectLast(boolean isShift);

   /**
    * Whether the last recipe the player clicked can be crafted from what is in the inventory now. Has no side
    * effects (unlike {@link #selectLast}, which places the recipe and plays a sound).
    */
   boolean canCraftLast();

   /**
    * Whether clicking this recipe would put more items into the crafting grid than are already in it, which
    * is when the server answers with a result slot update.
    */
   boolean canCraftMore(OneClickRecipe recipe);

   /** Whether the result has to be taken after the server's result slot update rather than right away. */
   boolean waitsForResult();

}