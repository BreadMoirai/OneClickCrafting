//? >=1.21.2 {
package com.github.breadmoirai.oneclickcrafting.recipebook.ref.v21_6;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipe;
import net.minecraft.client.Minecraft;
import com.github.breadmoirai.oneclickcrafting.mixin.ClientRecipeBookAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

import java.util.Map;

/** Resolves a recipe the way the recipe book holds it: as a display id looked up in the client's known recipes. */
public final class OneClickRecipes {
   private OneClickRecipes() {
   }

   public static OneClickRecipe of(Object nativeRef) {
      RecipeDisplayId id = (RecipeDisplayId) nativeRef;
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (minecraft.level == null || player == null) return new OneClickRecipe(id.index(), OneClickItemStack.EMPTY);
      Map<RecipeDisplayId, RecipeDisplayEntry> recipes = ((ClientRecipeBookAccessor) player.getRecipeBook()).getKnown();
      RecipeDisplayEntry entry = recipes.get(id);
      if (entry == null) return new OneClickRecipe(id.index(), OneClickItemStack.EMPTY);
      ContextMap context = SlotDisplayContext.fromLevel(minecraft.level);
      return new OneClickRecipe(id.index(), new OneClickItemStack(entry.display().result().resolveForFirstStack(context)));
   }
}
//?}