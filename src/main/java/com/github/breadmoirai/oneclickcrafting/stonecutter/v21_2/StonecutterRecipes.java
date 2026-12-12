//? >=1.21.2 <=1.21.11 {
/*package com.github.breadmoirai.oneclickcrafting.stonecutter.v26_1;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.stonecutter.OneClickStonecutterRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

// How the stonecutter menu exposes its recipe list: a visible recipe set of single-input entries.
public final class StonecutterRecipes {
   private StonecutterRecipes() {
   }

   public static int count(StonecutterMenu menu) {
      return menu.getVisibleRecipes().size();
   }

   // index is valid; returns EMPTY when the entry has no result to show
   public static OneClickStonecutterRecipe get(Minecraft minecraft, StonecutterMenu menu, int index) {
      SelectableRecipe.SingleInputEntry<StonecutterRecipe> entry = menu.getVisibleRecipes().entries().get(index);
      ContextMap context = SlotDisplayContext.fromLevel(minecraft.level);
      ItemStack result = entry.recipe().optionDisplay().resolveForFirstStack(context);
      if (result.isEmpty()) return OneClickStonecutterRecipe.EMPTY;
      return new OneClickStonecutterRecipe(new OneClickItemStack(result), ingredient -> entry.input().test(ingredient.stack()));
   }

   public static void playSelectSound(Minecraft minecraft) {
      minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
   }
}
*///?}