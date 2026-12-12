//? <1.21.1 {
/*package com.github.breadmoirai.oneclickcrafting.recipebook.ref.v21_6;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.Recipe;

// Resolves a recipe the way 1.20.1 holds it: a recipe object. It has no display id, so the id is always 0.
public final class OneClickRecipes {
   private OneClickRecipes() {
   }

   public static OneClickRecipe of(Object nativeRef) {
      Recipe<?> recipe = (Recipe<?>) nativeRef;
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) return new OneClickRecipe(0, OneClickItemStack.EMPTY);
      return new OneClickRecipe(0, new OneClickItemStack(recipe.getResultItem(minecraft.level.registryAccess())));
   }
}
*///? }