package com.github.breadmoirai.oneclickcrafting.testmod.suite;

import com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod;
import com.github.breadmoirai.oneclickcrafting.testmod.inputhelper.VirtualKeyState;
import com.github.breadmoirai.oneclickcrafting.testmod.context.CraftContext;
import com.github.breadmoirai.oneclickcrafting.testmod.OneClickTests;
import com.github.breadmoirai.oneclickcrafting.testmod.OutgoingPackets;
import com.github.breadmoirai.oneclickcrafting.testmod.context.StonecutterContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import com.github.breadmoirai.oneclickcrafting.stonecutter.OneClickStonecutterRecipe;

import java.util.ArrayList;
import java.util.List;


/**
 * Repeat-last-key tests for the recipe-book (inventory), crafting table, and stonecutter.
 */
@SuppressWarnings("UnstableApiUsage")
public class RepeatLastTests extends OneClickTests {

   public static int REPEAT_KEY_CODE = InputConstants.KEY_R;

   /** Upper bound for holding the repeat key until all crafts are done (slow CI machines need far more
    * ticks than a desktop, so the hold waits on the result instead of a fixed tick count). */
   private static final int REPEAT_TIMEOUT_TICKS = 400;
   /** Keep holding briefly after the last craft: releasing mid-attempt can leave the client inventory
    * out of sync with the server until the next repeat attempt resyncs it. */
   private static final int REPEAT_SETTLE_TICKS = 20;
   /** Recipe placements allowed while repeat-crafting 9 stacks (576 items) with shift. A shift placement
    * does not always fill the grid with full stacks, so a few dozen are normal; one per crafted item is the
    * bug this guards against. */
   private static final int MAX_FULL_INVENTORY_PLACEMENTS = 100;

   public RepeatLastTests(ClientGameTestContext context, TestSingleplayerContext world) {
      super(context, world);
   }

   private void setRepeatDelay(int delay) {
      context.runOnClient(mc ->
         OneClickCraftingMod.getInstance().config.setRepeatDelay(delay));
   }

   // -------------------------------------------------------------------------
   // Tests
   // -------------------------------------------------------------------------

   public void repeatLastReCrafts() {
      input.bindRepeatKey();

      for (CraftContext ctx : contexts) {
         ctx.prepare(3);

         ctx.click(RIGHT);
         wait(2);
         if (ctx instanceof StonecutterContext) {
            assertInventoryExact(ctx.outputItem, ctx.outputCount, ctx.inputItem, ctx.inputCount);
         } else {
            assertInventoryExact(ctx.outputItem, ctx.outputCount, ctx.inputItem, ctx.inputCount * 2);
         }

         input.pressRepeatKey();
         wait(2);

         if (ctx instanceof StonecutterContext) {
            assertInventoryExact(ctx.outputItem, ctx.outputCount * 2);
         } else {
            assertInventoryExact(ctx.outputItem, ctx.outputCount * 2, ctx.inputItem, ctx.inputCount);
         }
         ctx.close();
         wait(2);
         if (ctx instanceof StonecutterContext) {
            assertInventoryExact(ctx.outputItem, ctx.outputCount * 2, ctx.inputItem, ctx.inputCount);
         }
      }

      input.unbindRepeatKey();
   }

   public void repeatLastStack() {
      for (CraftContext ctx : contexts) {
         input.bindRepeatKey();
         setRepeatDelay(0);

         ctx.prepare(64);
         ctx.click(RIGHT);
         wait(2);

         input.holdRepeatKey();
         waitUntil(mc -> inventoryCount(mc, ctx.outputItem) >= ctx.outputCount * 64, REPEAT_TIMEOUT_TICKS);
         wait(REPEAT_SETTLE_TICKS);
         input.releaseRepeatKey();

         ctx.close();
         assertInventoryExact(ctx.outputItem, ctx.outputCount * 64);

         input.unbindRepeatKey();
         setRepeatDelay(6);
      }
   }

   public void repeatLastStacksFullInventory() {
      for (CraftContext ctx : contexts) {
         input.bindRepeatKey();
         setRepeatDelay(0);

         ctx.prepare(9 * 64);
         ctx.click(RIGHT);
         wait(2);

         OutgoingPackets.takeRecipePlacements();
         input.holdShift();
         input.holdRepeatKey();
         waitUntil(mc -> inventoryCount(mc, ctx.outputItem) >= ctx.outputCount * 9 * 64, REPEAT_TIMEOUT_TICKS);
         wait(REPEAT_SETTLE_TICKS);
         input.releaseShift();
         input.releaseRepeatKey();
         int placements = OutgoingPackets.takeRecipePlacements();

         ctx.close();
         assertInventoryExact(ctx.outputItem, ctx.outputCount * 9 * 64);
         // The server sends a result slot update for every item a shift-click crafts. Taking each of those
         // as a new result placed the recipe again per item and flooded the server.
         if (placements > MAX_FULL_INVENTORY_PLACEMENTS) {
            throw new AssertionError("Repeat placed the recipe " + placements + " times for 9 stacks of input");
         }

         input.unbindRepeatKey();
         setRepeatDelay(6);
      }
   }

   /**
    * Right after a craft the server walks the client through intermediate container states, one of which has
    * the stonecutter input slot empty although material is left. A repeat that lands then must wait for the
    * input instead of being dropped. The test puts the client into exactly that state, presses repeat, and
    * only then restores the contents.
    */
   public void repeatWaitsForStonecutterInput() {
      StonecutterContext ctx = (StonecutterContext) contexts.stream()
         .filter(c -> c instanceof StonecutterContext).findFirst().orElseThrow();
      input.bindRepeatKey();
      setRepeatDelay(6);

      ctx.prepare(3);
      ctx.click(RIGHT);
      wait(2);
      assertInventoryExact(ctx.outputItem, ctx.outputCount, ctx.inputItem, ctx.inputCount);

      // Snapshot what the server last told us, then replay it with the input slot (slot 0) emptied.
      List<ItemStack> full = new ArrayList<>();
      ItemStack[] carried = new ItemStack[1];
      int[] stateId = new int[1];
      context.runOnClient(mc -> {
         assert mc.player != null;
         AbstractContainerMenu menu = mc.player.containerMenu;
         for (var slot : menu.slots) full.add(slot.getItem().copy());
         carried[0] = menu.getCarried().copy();
         stateId[0] = menu.getStateId();
      });
      List<ItemStack> blank = new ArrayList<>(full);
      blank.set(0, ItemStack.EMPTY);
      context.runOnClient(mc -> {
         assert mc.player != null;
         mc.player.containerMenu.initializeContents(stateId[0], blank, carried[0]);
      });
      boolean listEmpty = context.computeOnClient(mc ->
         OneClickCraftingMod.getInstance().stonecutter.getRecipe(0) == OneClickStonecutterRecipe.EMPTY);
      if (!listEmpty) throw new AssertionError("Emptying the input slot did not empty the client's recipe list");

      input.holdRepeatKey();
      wait(5);
      // Nothing may have been crafted or dropped while the client cannot see the input...
      boolean busy = context.computeOnClient(mc -> OneClickCraftingMod.getInstance().stonecuttingHandler.isBusy());
      if (!busy) throw new AssertionError("Repeat was dropped instead of waiting for the stonecutter input");

      // ...and once the input is back, the repeat goes through.
      context.runOnClient(mc -> {
         assert mc.player != null;
         mc.player.containerMenu.initializeContents(stateId[0], full, carried[0]);
      });
      waitUntil(mc -> inventoryCount(mc, ctx.outputItem) >= ctx.outputCount * 2, REPEAT_TIMEOUT_TICKS);
      input.releaseRepeatKey();

      ctx.close();
      assertInventoryExact(ctx.outputItem, ctx.outputCount * 2, ctx.inputItem, ctx.inputCount);
      input.unbindRepeatKey();
   }

   /**
    * Running out of material is the end of the repeat, not a wait: with the key still held, nothing may stay
    * pending once the last craft is done.
    */
   public void repeatEndsWhenMaterialRunsOut() {
      StonecutterContext ctx = (StonecutterContext) contexts.stream()
         .filter(c -> c instanceof StonecutterContext).findFirst().orElseThrow();
      input.bindRepeatKey();
      setRepeatDelay(0);

      ctx.prepare(2);
      ctx.click(RIGHT);
      wait(2);
      input.holdRepeatKey();
      waitUntil(mc -> inventoryCount(mc, ctx.outputItem) >= ctx.outputCount * 2, REPEAT_TIMEOUT_TICKS);
      // Still holding the key: the repeat must settle well before its own give-up timeout.
      waitUntil(mc -> !OneClickCraftingMod.getInstance().stonecuttingHandler.isBusy(), 20);
      boolean busy = context.computeOnClient(mc -> OneClickCraftingMod.getInstance().stonecuttingHandler.isBusy());
      input.releaseRepeatKey();
      if (busy) throw new AssertionError("Repeat is still waiting after the material ran out");

      ctx.close();
      assertInventoryExact(ctx.outputItem, ctx.outputCount * 2);
      input.unbindRepeatKey();
      setRepeatDelay(6);
   }

   /**
    * Running out of material does not end the repeat while the key is still held: when material shows up in
    * the inventory later (here: given by command, standing in for a pickup), the repeat carries on.
    */
   public void repeatResumesWhenMaterialAppears() {
      for (CraftContext ctx : contexts) {
         input.bindRepeatKey();
         setRepeatDelay(0);

         ctx.prepare(1);
         ctx.click(RIGHT);
         wait(2);
         assertInventoryExact(ctx.outputItem, ctx.outputCount);

         input.holdRepeatKey();
         wait(10);
         // Out of material: nothing happens, and the key is still held.
         assertInventoryExact(ctx.outputItem, ctx.outputCount);

         giveItem(ctx.inputItem, ctx.inputCount * 2);
         waitUntil(mc -> inventoryCount(mc, ctx.outputItem) >= ctx.outputCount * 3, REPEAT_TIMEOUT_TICKS);
         wait(REPEAT_SETTLE_TICKS);
         input.releaseRepeatKey();

         ctx.close();
         assertInventoryExact(ctx.outputItem, ctx.outputCount * 3);

         input.unbindRepeatKey();
         setRepeatDelay(6);
      }
   }

   /** The same material arriving after the key was released must not start anything. */
   public void repeatDoesNotResumeAfterKeyRelease() {
      for (CraftContext ctx : contexts) {
         input.bindRepeatKey();
         setRepeatDelay(0);

         ctx.prepare(1);
         ctx.click(RIGHT);
         wait(2);
         input.holdRepeatKey();
         wait(10);
         input.releaseRepeatKey();
         wait(2);

         giveItem(ctx.inputItem, ctx.inputCount * 2);
         wait(20);
         assertInventoryExact(ctx.outputItem, ctx.outputCount, ctx.inputItem, ctx.inputCount * 2);

         ctx.close();
         input.unbindRepeatKey();
         setRepeatDelay(6);
      }
   }

   public void repeatLastDropKeyDropsManyItems() {
      for (CraftContext ctx : contexts) {
         input.bindRepeatKey();
         setRepeatDelay(0);

         clearGroundItems();
         ctx.prepare(64);

         input.holdDrop();
         ctx.click(RIGHT);
         wait(2);

         input.holdRepeatKey();
         waitUntil(mc -> groundCount(mc, ctx.outputItem) >= ctx.outputCount * 64, REPEAT_TIMEOUT_TICKS);
         wait(REPEAT_SETTLE_TICKS);
         input.releaseRepeatKey();
         input.releaseDrop();

         ctx.close();
         assertInventoryEmpty();
         assertItemOnGround(ctx.outputItem);

         input.unbindRepeatKey();
         setRepeatDelay(6);
      }
   }
}
