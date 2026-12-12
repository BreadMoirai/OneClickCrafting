package com.github.breadmoirai.oneclickcrafting.stonecutter;

import com.github.breadmoirai.oneclickcrafting.client.screen.v26_2.Screens;
import com.github.breadmoirai.oneclickcrafting.stonecutter.v26_1.StonecutterRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.world.inventory.StonecutterMenu;

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

public class OneClickStonecutter {
   public static OneClickStonecutter getInstance() {
      return new OneClickStonecutter();
   }

   /** Presses the recipe's button in the open stonecutter screen, as if the player had clicked it. */
   public void selectRecipe(int recipeId) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) return;
      if (minecraft.gameMode == null) return;
      if (!(Screens.current() instanceof StonecutterScreen screen)) return;
      StonecutterMenu menu = screen.getMenu();
      menu.clickMenuButton(minecraft.player, recipeId);
      StonecutterRecipes.playSelectSound(minecraft);
      minecraft.gameMode.handleInventoryButtonClick(menu.containerId, recipeId);
   }

   /** The recipe at that index of the open stonecutter's list, or {@link OneClickStonecutterRecipe#EMPTY}. */
   public OneClickStonecutterRecipe getRecipe(int recipeId) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) return OneClickStonecutterRecipe.EMPTY;
      if (!(Screens.current() instanceof StonecutterScreen screen)) return OneClickStonecutterRecipe.EMPTY;
      StonecutterMenu menu = screen.getMenu();
      int count = StonecutterRecipes.count(menu);
      if (count == 0) {
         debug("getRecipe(stonecutter): the client's recipe list is empty");
         return OneClickStonecutterRecipe.EMPTY;
      }
      if (recipeId < 0 || recipeId >= count) {
         debug("getRecipe(stonecutter): recipe index " + recipeId + " out of bounds (" + count + " recipes)");
         return OneClickStonecutterRecipe.EMPTY;
      }
      return StonecutterRecipes.get(minecraft, menu, recipeId);
   }
}