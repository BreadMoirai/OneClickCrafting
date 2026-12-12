package com.github.breadmoirai.oneclickcrafting.client;

import com.github.breadmoirai.oneclickcrafting.config.OneClickCraftingConfig;
import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import com.github.breadmoirai.oneclickcrafting.input.MouseButtons;
import com.github.breadmoirai.oneclickcrafting.recipebook.ref.v21_6.OneClickRecipes;

/**
 * What the click and key mixins decide the same way on every version. The mixins differ in what they inject into
 * and how the click is represented; they only find the recipe or button that was hit and hand it to these methods.
 * Buttons named {@code guiButton} are platform GUI mouse button codes (compare against {@link MouseButtons}).
 */
public final class OneClickHooks {
   private OneClickHooks() {
   }

   /** A right click, with right click crafting turned on. */
   public static boolean isCraftingRightClick(int guiButton) {
      return guiButton == MouseButtons.RIGHT && OneClickCraftingConfig.getInstance().isEnableRightClick();
   }

   /** A right click on a stonecutter recipe, with right click crafting and the stonecutter turned on. */
   public static boolean isStonecutterRightClick(int guiButton) {
      return isCraftingRightClick(guiButton) && OneClickCraftingConfig.getInstance().isEnableStonecutter();
   }

   /** The button vanilla's recipe overlay should see: a crafting right click counts as a left click. */
   public static int asVanillaButton(int guiButton) {
      return isCraftingRightClick(guiButton) ? MouseButtons.LEFT : guiButton;
   }

   /**
    * What a click on a recipe book entry does for the mod: -1 nothing, 0 a left click craft, 1 a right click craft.
    * A right click only crafts an entry with a single recipe; with several, vanilla opens its overlay instead.
    */
   public static int recipeButtonAction(int guiButton, boolean onlyOption) {
      if (isCraftingRightClick(guiButton) && onlyOption) return 1;
      if (guiButton == MouseButtons.LEFT) return 0;
      return -1;
   }

   /**
    * The recipe was clicked, or placed because of the click.
    *
    * @param nativeRef the recipe as this version's recipe book holds it
    * @param button    0 for a left click, 1 for a right click
    */
   public static void recipeClicked(Object nativeRef, int button) {
      OneClickEvents.RECIPE_CLICK.invoker().onRecipeClick(OneClickRecipes.of(nativeRef), button);
   }

   /** A stonecutter recipe button was clicked; {@code selectedRecipe} is the menu's selected index, -1 for none. */
   public static void stonecutterClicked(int selectedRecipe, int guiButton) {
      if (selectedRecipe == -1) return;
      OneClickEvents.STONECUTTER_CLICK.invoker().onStonecutterClick(selectedRecipe, MouseButtons.toInternal(guiButton));
   }

   /** Whether the key is the mod's repeat key, which the recipe book must not also act on. */
   public static boolean isRepeatKey(int key) {
      OneClickCraftingMod mod = OneClickCraftingMod.getInstance();
      return mod != null && mod.input.repeatLast.matches(key);
   }
}
