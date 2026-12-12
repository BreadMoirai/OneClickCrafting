//? 1.21.1 {
/*package com.github.breadmoirai.oneclickcrafting.stonecutter.v26_1;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.stonecutter.OneClickStonecutterRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;

// How the stonecutter menu exposes its recipe list: a list of recipe holders.
public final class StonecutterRecipes {
   private StonecutterRecipes() {
   }

   public static int count(StonecutterMenu menu) {
      return menu.getRecipes().size();
   }

   // index is valid; returns EMPTY when the recipe has no result to show
   public static OneClickStonecutterRecipe get(Minecraft minecraft, StonecutterMenu menu, int index) {
      RecipeHolder<StonecutterRecipe> holder = menu.getRecipes().get(index);
      StonecutterRecipe recipe = holder.value();
      ItemStack result = recipe.getResultItem(minecraft.level.registryAccess());
      if (result.isEmpty()) return OneClickStonecutterRecipe.EMPTY;
      return new OneClickStonecutterRecipe(
         new OneClickItemStack(result),
         ingredient -> recipe.getIngredients().get(0).test(ingredient.stack())
      );
   }

   public static void playSelectSound(Minecraft minecraft) {
      minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
   }
}
*///? }