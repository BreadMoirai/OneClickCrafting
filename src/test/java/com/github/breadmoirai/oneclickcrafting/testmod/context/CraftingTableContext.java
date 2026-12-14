package com.github.breadmoirai.oneclickcrafting.testmod.context;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.client.gui.screens.inventory.CraftingScreen;

@SuppressWarnings("UnstableApiUsage")
public class CraftingTableContext extends InventoryContext {

   public CraftingTableContext(ClientGameTestContext context,
                               TestSingleplayerContext world,
                               String inputItem,
                               int inputCount,
                               String outputItem,
                               int outputCount) {
      super(context, world, inputItem, inputCount, outputItem, outputCount);
   }

   @Override
   public void open() {
      openBlock("minecraft:crafting_table", CraftingScreen.class);
      recipeBook.open();
   }
}
