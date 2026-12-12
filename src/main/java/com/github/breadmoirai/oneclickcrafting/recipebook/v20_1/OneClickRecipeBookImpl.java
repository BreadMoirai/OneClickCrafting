//? <1.21.2 {
/*package com.github.breadmoirai.oneclickcrafting.recipebook.v21_6;

import com.github.breadmoirai.oneclickcrafting.client.screen.v26_2.Screens;
import com.github.breadmoirai.oneclickcrafting.mixin.v21_1.RecipeBookComponentAccessor;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipe;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipeBook;
import com.github.breadmoirai.oneclickcrafting.recipebook.ref.v21_6.OneClickRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SimpleSoundInstance;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;

// Before 1.21.2 the recipe book keeps the last clicked recipe in its page, and placing it is a packet the
// server answers, so there is no need to wait for a result slot update before taking the result.
public class OneClickRecipeBookImpl implements OneClickRecipeBook {
   @Override
   public OneClickRecipe selectLast(boolean isShift) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) return null;
      RecipeBookComponent recipeBook;
      int containerId;
      if (Screens.current() instanceof InventoryScreen inv) {
         recipeBook = inv.getRecipeBookComponent();
         containerId = inv.getMenu().containerId;
      } else if (Screens.current() instanceof CraftingScreen craft) {
         recipeBook = craft.getRecipeBookComponent();
         containerId = craft.getMenu().containerId;
      } else {
         return null;
      }
      RecipeBookPage page = ((RecipeBookComponentAccessor) recipeBook).getRecipeBookPage();
      var lastRecipe = page.getLastClickedRecipe();
      if (lastRecipe == null) return null;
      minecraft.gameMode.handlePlaceRecipe(containerId, lastRecipe, isShift);
      minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      return OneClickRecipes.of(lastRecipe);
   }

   @Override
   public boolean canCraftLast() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) return false;
      RecipeBookComponent recipeBook;
      if (Screens.current() instanceof InventoryScreen inv) {
         recipeBook = inv.getRecipeBookComponent();
      } else if (Screens.current() instanceof CraftingScreen craft) {
         recipeBook = craft.getRecipeBookComponent();
      } else {
         return false;
      }
      RecipeBookPage page = ((RecipeBookComponentAccessor) recipeBook).getRecipeBookPage();
      if (page.getLastClickedRecipe() == null || page.getLastClickedRecipeCollection() == null) return false;
      return page.getLastClickedRecipeCollection().isCraftable(page.getLastClickedRecipe());
   }

   @Override
   public boolean canCraftMore(OneClickRecipe recipe) {
      return false;
   }

   @Override
   public boolean waitsForResult() {
      return false;
   }
}
*///? }