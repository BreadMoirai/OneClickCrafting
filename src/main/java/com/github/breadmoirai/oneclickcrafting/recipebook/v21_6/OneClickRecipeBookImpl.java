//? >=1.21.2 {
package com.github.breadmoirai.oneclickcrafting.recipebook.v21_6;

import com.github.breadmoirai.oneclickcrafting.client.screen.v26_2.Screens;
import com.github.breadmoirai.oneclickcrafting.mixin.AbstractRecipeBookScreenAccessor;
import com.github.breadmoirai.oneclickcrafting.mixin.ClientRecipeBookAccessor;
import com.github.breadmoirai.oneclickcrafting.mixin.RecipeBookComponentAccessor;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipe;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipeBook;
import com.github.breadmoirai.oneclickcrafting.recipebook.placer.v26_4.RecipePlacer;
import com.github.breadmoirai.oneclickcrafting.recipebook.ref.v21_6.OneClickRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

import java.util.Map;

public class OneClickRecipeBookImpl implements OneClickRecipeBook {
   @Override
   public OneClickRecipe selectLast(boolean isShift) {
      Minecraft minecraft = Minecraft.getInstance();
      RecipeBookComponent<?> component = getComponent(minecraft);
      if (component == null) return null;
      RecipeBookComponentAccessor accessor = (RecipeBookComponentAccessor) component;
      RecipeDisplayId lastRecipe = accessor.getLastRecipe();
      RecipeCollection lastCollection = accessor.getLastRecipeCollection();
      if (lastRecipe == null || lastCollection == null) return null;
      AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
      if (!RecipePlacer.place(component, lastCollection, lastRecipe, isShift)) return null;
      return OneClickRecipes.of(lastRecipe);
   }

   @Override
   public boolean canCraftLast() {
      RecipeBookComponent<?> component = getComponent(Minecraft.getInstance());
      if (component == null) return false;
      RecipeBookComponentAccessor accessor = (RecipeBookComponentAccessor) component;
      if (accessor.getLastRecipeCollection() == null || accessor.getLastRecipe() == null) return false;
      return accessor.getLastRecipeCollection().isCraftable(accessor.getLastRecipe());
   }

   @Override
   public boolean canCraftMore(OneClickRecipe recipe) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) return false;
      Map<RecipeDisplayId, RecipeDisplayEntry> recipes = ((ClientRecipeBookAccessor) player.getRecipeBook()).getKnown();
      RecipeDisplayEntry entry = recipes.get(new RecipeDisplayId(recipe.id()));
      StackedItemContents contents = new StackedItemContents();
      player.getInventory().fillStackedContents(contents);
      return !entry.canCraft(contents);
   }

   @Override
   public boolean waitsForResult() {
      return true;
   }

   private static RecipeBookComponent<?> getComponent(Minecraft minecraft) {
      if (minecraft.player == null) return null;
      if (!(Screens.current() instanceof AbstractRecipeBookScreen<? extends RecipeBookMenu> screen)) return null;
      return ((AbstractRecipeBookScreenAccessor) screen).getRecipeBookComponent();
   }
}
//?}