package com.github.breadmoirai.oneclickcrafting.testmod.context;

import com.github.breadmoirai.oneclickcrafting.client.screen.Screens;
import com.github.breadmoirai.oneclickcrafting.inventory.ContainerClicks;
import com.github.breadmoirai.oneclickcrafting.inventory.OneClickInventoryAction;
import com.github.breadmoirai.oneclickcrafting.stonecutter.VisibleRecipes;
import com.github.breadmoirai.oneclickcrafting.testmod.clicks.Clicks;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;

public class StonecutterContextImpl extends StonecutterContext {

   public StonecutterContextImpl(ClientGameTestContext context,
                                  TestSingleplayerContext world,
                                  String inputItem,
                                  int inputCount,
                                  String outputItem,
                                  int outputCount) {
      super(context, world, inputItem, inputCount, outputItem, outputCount);
   }

   @Override
   public void open() {
      openBlock("minecraft:stonecutter", StonecutterScreen.class);
   }

   @Override
   public void clickRecipeButton(int mouseButton, int recipeIndex) {
      // Wait for the server to process any previous craft before clicking again.
      wait(3);
      context.runOnClient(mc -> {
         if (!(Screens.current() instanceof StonecutterScreen screen)) {
            throw new AssertionError("clickRecipeButton: not in a StonecutterScreen");
         }
         StonecutterMenu menu = screen.getMenu();
         if (VisibleRecipes.count(menu) == 0) {
            throw new AssertionError("clickRecipeButton: no available recipes (input slot empty?)");
         }
         if (recipeIndex >= VisibleRecipes.count(menu)) {
            throw new AssertionError(
               "clickRecipeButton: recipeIndex " + recipeIndex
                  + " out of range, available=" + VisibleRecipes.count(menu));
         }
         // StonecutterScreen draws recipe buttons at (x+52, y+14), 16×18 px each, 4 columns.
         // x = (screenWidth - 176) / 2,  y = (screenHeight - 166) / 2.
         int guiLeft = (screen.width - 176) / 2;
         int guiTop  = (screen.height - 166) / 2;
         double cx = guiLeft + 52 + (recipeIndex % 4) * 16 + 8;
         double cy = guiTop  + 14 + (recipeIndex / 4) * 18 + 9;
         Clicks.click(screen, cx, cy, mouseButton);
      });
   }

   @Override
   protected void putOneItemInInputSlot(String itemId) {
      context.runOnClient(mc -> {
         if (!(Screens.current() instanceof StonecutterScreen screen)) {
            throw new AssertionError("putOneItemInInputSlot: not in a StonecutterScreen");
         }
         StonecutterMenu menu = screen.getMenu();
         Slot sourceSlot = null;
         for (var slot : menu.slots) {
            if (!(slot.container instanceof Inventory)) continue;
            if (BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString().equals(itemId)) {
               sourceSlot = slot;
               break;
            }
         }
         if (sourceSlot == null) {
            throw new AssertionError(
               "putOneItemInInputSlot: item not found in player inventory: " + itemId);
         }
         ContainerClicks.click(mc.gameMode, menu, sourceSlot.index, 0, OneClickInventoryAction.PICKUP, mc.player);
         ContainerClicks.click(mc.gameMode, menu, 0, 1, OneClickInventoryAction.PICKUP, mc.player);
         ContainerClicks.click(mc.gameMode, menu, sourceSlot.index, 0, OneClickInventoryAction.PICKUP, mc.player);
      });
      wait(2);
   }
}
