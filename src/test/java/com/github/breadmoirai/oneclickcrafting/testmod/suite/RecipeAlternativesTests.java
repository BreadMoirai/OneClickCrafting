package com.github.breadmoirai.oneclickcrafting.testmod.suite;

import com.github.breadmoirai.oneclickcrafting.testmod.OneClickTests;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Tests for multi-option recipe buttons — where a single cycling button in the
 * recipe book represents several craftable alternatives (e.g. oak planks and
 * birch planks share one grouped button when the player holds both log types).
 *
 * <p>Scenario setup: give the player one oak log and one birch log. Both planks
 * recipes are craftable, so the recipe book shows a single cycling button that
 * alternates between the two. Right-clicking that button opens an overlay submenu
 * with individual buttons for each alternative.
 */
@SuppressWarnings("UnstableApiUsage")
public class RecipeAlternativesTests extends OneClickTests {

   private static final String OAK_LOG     = "minecraft:oak_log";
   private static final String BIRCH_LOG   = "minecraft:birch_log";
   private static final String OAK_PLANKS  = "minecraft:oak_planks";
   private static final String BIRCH_PLANKS = "minecraft:birch_planks";

   public RecipeAlternativesTests(ClientGameTestContext context, TestSingleplayerContext world) {
      super(context, world);
   }

   private void prepare() {
      clearInventory();
      giveItem(OAK_LOG, 1);
      giveItem(BIRCH_LOG, 1);
      wait(1);
      openInventory();
      recipeBook.open();
   }

   public void multiOptionLeftClickDisabledPlacesRecipe() {
      prepare();
      recipeBook.clickMultiOptionButton(LEFT, OAK_PLANKS, BIRCH_PLANKS);
      wait(2);
      assertInventoryCount(OAK_PLANKS, 0);
      assertInventoryCount(BIRCH_PLANKS, 0);
      closeScreen();
      assertInventoryExact(OAK_LOG, 1, BIRCH_LOG, 1);
   }

   public void multiOptionLeftClickEnabledCrafts() {
      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_LEFT_CLICK, true);
      config.saveAndCloseYacl();
      config.closeModsScreen();

      prepare();
      String craftedItem = recipeBook.clickMultiOptionButton(LEFT, OAK_PLANKS, BIRCH_PLANKS);
      wait(2);
      assertInventoryAtLeast(craftedItem, 4); // 1 log → 4 planks
      closeScreen();

      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_LEFT_CLICK, false);
      config.saveAndCloseYacl();
      config.closeModsScreen();
   }

   public void multiOptionOverlayRightClickOakPlanks() {
      prepare();
      recipeBook.clickMultiOptionButton(RIGHT, OAK_PLANKS, BIRCH_PLANKS); // open overlay
      wait(2);
      recipeBook.clickOverlayButton(OAK_PLANKS, RIGHT);
      wait(2);
      assertInventoryAtLeast(OAK_PLANKS, 4);
      closeScreen();
   }

   public void multiOptionOverlayRightClickBirchPlanks() {
      prepare();
      recipeBook.clickMultiOptionButton(RIGHT, OAK_PLANKS, BIRCH_PLANKS); // open overlay
      wait(2);
      recipeBook.clickOverlayButton(BIRCH_PLANKS, RIGHT);
      wait(2);
      assertInventoryAtLeast(BIRCH_PLANKS, 4);
      closeScreen();
   }

   public void multiOptionOverlayLeftClickEnabledCrafts() {
      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_LEFT_CLICK, true);
      config.saveAndCloseYacl();
      config.closeModsScreen();

      prepare();
      recipeBook.clickMultiOptionButton(RIGHT, OAK_PLANKS, BIRCH_PLANKS); // open overlay
      wait(2);
      recipeBook.clickOverlayButton(OAK_PLANKS, LEFT);
      wait(2);
      assertInventoryAtLeast(OAK_PLANKS, 4);
      closeScreen();

      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_LEFT_CLICK, false);
      config.saveAndCloseYacl();
      config.closeModsScreen();
   }

   public void multiOptionOverlayRightClickDisabledNoAction() {
      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_RIGHT_CLICK, false);
      config.saveAndCloseYacl();
      config.closeModsScreen();

      prepare();
      recipeBook.clickMultiOptionButton(RIGHT, OAK_PLANKS, BIRCH_PLANKS); // vanilla opens overlay
      wait(2);
      recipeBook.clickOverlayButton(OAK_PLANKS, RIGHT);
      wait(2);
      assertInventoryCount(OAK_PLANKS, 0);
      assertInventoryCount(BIRCH_PLANKS, 0);
      closeScreen();

      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_RIGHT_CLICK, true);
      config.saveAndCloseYacl();
      config.closeModsScreen();
   }
}
