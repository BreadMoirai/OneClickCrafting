package com.github.breadmoirai.oneclickcrafting.testmod.recipebookhelper;

import com.github.breadmoirai.oneclickcrafting.testmod.inputhelper.InputHelper;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import com.github.breadmoirai.oneclickcrafting.testmod.recipebookhelper.v26_1.RecipeBookHelperImpl;

@SuppressWarnings("UnstableApiUsage")
public abstract class RecipeBookHelper {

   protected final ClientGameTestContext context;
   protected final InputHelper input;

   protected RecipeBookHelper(ClientGameTestContext context) {
      this.context = context;
      this.input = InputHelper.getInstance(context);
   }

   public static RecipeBookHelper create(ClientGameTestContext context) {
      return new RecipeBookHelperImpl(context);
   }

   /** No-op if the recipe book is already open. */
   public abstract void open();

   public abstract void clickRecipeButton(String targetItemId, int mouseButton);

   /**
    * What vanilla does on SPACE with the recipe book focused, which the test framework does not replicate.
    * No-op outside a recipe-book screen.
    */
   public abstract void placeLastRecipe();

   /** @return the item ID the cycling button displayed at the moment of the click */
   public abstract String clickMultiOptionButton(int mouseButton, String... possibleItems);

   /** The overlay must already be open (right-click a multi-option button first). */
   public abstract void clickOverlayButton(String targetItemId, int mouseButton);
}
