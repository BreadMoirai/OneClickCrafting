package com.github.breadmoirai.oneclickcrafting.testmod.suite;

import com.github.breadmoirai.oneclickcrafting.testmod.context.CraftContext;
import com.github.breadmoirai.oneclickcrafting.testmod.OneClickTests;
import com.github.breadmoirai.oneclickcrafting.testmod.inputhelper.VirtualKeyState;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.mojang.blaze3d.platform.InputConstants;


@SuppressWarnings("UnstableApiUsage")
public class StackAndSequenceTests extends OneClickTests {

   public StackAndSequenceTests(ClientGameTestContext context, TestSingleplayerContext world) {
      super(context, world);
   }

   public void rightClickPartialStack() {
      for (CraftContext ctx : contexts) {
         ctx.prepare(3);

         ctx.click(RIGHT);
         wait(2);
         ctx.click(RIGHT);
         wait(2);
         ctx.click(RIGHT);
         wait(2);

         // Close only once the last result has reached the client: closing first lets the server move
         // items under a container id the client has already dropped, leaving its inventory stale.
         assertInventoryAtLeast(ctx.outputItem, ctx.outputCount * 3);
         ctx.close();
         assertInventoryExact(ctx.outputItem, ctx.outputCount * 3);
      }
   }

   public void rightClickManyTimes() {
      final int CRAFTS = 16;
      for (CraftContext ctx : contexts) {
         ctx.prepare(CRAFTS);

         for (int i = 0; i < CRAFTS; i++) {
            ctx.click(RIGHT);
            wait(2);
         }

         assertInventoryAtLeast(ctx.outputItem, ctx.outputCount * CRAFTS);
         ctx.close();
         assertInventoryExact(ctx.outputItem, ctx.outputCount * CRAFTS);
      }
   }

   public void stackAccumulation() {
      for (CraftContext ctx : craftingContexts) {
         ctx.prepare(64 - ctx.inputCount);

         input.holdShift();
         System.out.println("VirtualKeyState.isHeld(InputConstants.KEY_LSHIFT) = " + VirtualKeyState.isHeld(InputConstants.KEY_LSHIFT));
         ctx.click(LEFT);
         wait(2);
         input.releaseShift();
         giveItem(ctx.inputItem, ctx.inputCount);
         ctx.click(RIGHT);
         wait(2);
         assertInventoryExact(ctx.outputItem, 64 * ctx.outputCount);

         ctx.close();
      }
   }

   public void stackAccumulated() {
      for (CraftContext ctx : craftingContexts) {
         ctx.prepare(64);

         input.holdShift();
         ctx.click(LEFT);
         input.releaseShift();
         wait(2);

         ctx.click(RIGHT);
         wait(2);
         assertInventoryExact(ctx.outputItem, 64 * ctx.outputCount);

         ctx.close();
      }
   }

   public void stackAccumulationPartial() {
      for (CraftContext ctx : craftingContexts) {
         ctx.prepare(32 - ctx.inputCount);

         input.holdShift();
         ctx.click(LEFT);
         input.releaseShift();
         wait(2);
         giveItem(ctx.inputItem, ctx.inputCount);
         ctx.click(RIGHT);
         wait(2);
         assertInventoryExact(ctx.outputItem, 32 * ctx.outputCount);

         ctx.close();
      }
   }

   public void stackAccumulatedPartial() {
      for (CraftContext ctx : craftingContexts) {
         ctx.prepare(32);

         input.holdShift();
         ctx.click(LEFT);
         input.releaseShift();
         wait(2);
         ctx.click(RIGHT);
         wait(2);
         assertInventoryExact(ctx.outputItem, 32 * ctx.outputCount);

         ctx.close();
      }
   }

   public void leftThenRightSequence() {
      for (CraftContext ctx : craftingContexts) {
         ctx.prepare(2);
         ctx.click(LEFT);
         wait(2);
         ctx.click(RIGHT);
         wait(2);
         ctx.close();
         assertInventoryExact(ctx.outputItem, ctx.outputCount * 2);
      }
   }

   public void leftLeftLeftRightSequence() {
      for (CraftContext ctx : craftingContexts) {
         ctx.prepare(4);
         ctx.click(LEFT);
         wait(2);
         ctx.click(LEFT);
         wait(2);
         ctx.click(LEFT);
         wait(2);
         ctx.click(RIGHT);
         wait(2);
         ctx.close();
         assertInventoryExact(ctx.outputItem, ctx.outputCount * 4);
      }
   }
}
