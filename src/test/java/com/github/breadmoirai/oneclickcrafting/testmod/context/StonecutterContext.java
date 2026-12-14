package com.github.breadmoirai.oneclickcrafting.testmod.context;

import com.github.breadmoirai.oneclickcrafting.testmod.ConfigHelper;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;


@SuppressWarnings("UnstableApiUsage")
public abstract class StonecutterContext extends CraftContext {

   public StonecutterContext(ClientGameTestContext context,
                             TestSingleplayerContext world,
                             String inputItem,
                             int inputCount,
                             String outputItem,
                             int outputCount) {
      super(context, world, inputItem, inputCount, outputItem, outputCount);
   }

   public static StonecutterContext create(ClientGameTestContext context,
                                           TestSingleplayerContext world,
                                           String inputItem,
                                           int inputCount,
                                           String outputItem,
                                           int outputCount) {
      return new StonecutterContextImpl(context, world, inputItem, inputCount, outputItem, outputCount);
   }

   @Override
   public void prepare(int operations) {
      clearInventory();
      giveItem(inputItem, operations * inputCount);
      wait(2);
      open();
      putOneItemInInputSlot(inputItem);
   }

   @Override
   public void click(int mouseButton) {
      clickRecipeButton(mouseButton, 0);
   }

   @Override
   public String featureToggleLabel() {
      return ConfigHelper.LABEL_STONECUTTER;
   }

   @Override
   public void close() {
      closeScreen();
      // Wait one tick for the server to process the CloseHandledScreenC2SPacket and
      // return any item in the stonecutter input slot to the player's inventory.
      // Without this, a subsequent clearInventory() runs before the server returns
      // the item, leaving a stale cobblestone in the inventory for the next test.
      waitTick();
   }

   public abstract void clickRecipeButton(int mouseButton, int recipeIndex);

   /** Only one item: the rest stays in the inventory for the mod's refill. */
   protected abstract void putOneItemInInputSlot(String itemId);
}
