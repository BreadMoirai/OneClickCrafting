package com.github.breadmoirai.oneclickcrafting.stonecutter;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.stonecutter.OneClickStonecutterRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

/**
 * @since 26.1
 */
public final class StonecutterRecipes {
   private StonecutterRecipes() {
   }

   public static int count(StonecutterMenu menu) {
      return menu.getVisibleRecipes().size();
   }

   public static OneClickStonecutterRecipe get(Minecraft minecraft, StonecutterMenu menu, int index) {
      SelectableRecipe.SingleInputEntry<StonecutterRecipe> entry = menu.getVisibleRecipes().entries().get(index);
      ContextMap context = SlotDisplayContext.fromLevel(minecraft.level);
      SelectableRecipe<StonecutterRecipe> selectableRecipe = entry.recipe();
      ItemStack result = selectableRecipe.optionDisplay().resolveForFirstStack(context);
      if (result.isEmpty()) return OneClickStonecutterRecipe.EMPTY;
      // recipe() is empty for client-side display recipes.
      if (selectableRecipe.recipe().isPresent()) {
         StonecutterRecipe recipe = selectableRecipe.recipe().get().value();
         return new OneClickStonecutterRecipe(new OneClickItemStack(result), ingredient -> recipe.input().test(ingredient.stack()));
      }
      return new OneClickStonecutterRecipe(new OneClickItemStack(result), ingredient -> entry.input().test(ingredient.stack()));
   }

   /** The menu button click plays its own sound from 26.1 on. */
   public static void playSelectSound(Minecraft minecraft) {
   }
}
