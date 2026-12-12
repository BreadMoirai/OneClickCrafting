package com.github.breadmoirai.oneclickcrafting.client;

import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.operation.OneClickStonecuttingOperation;
import com.github.breadmoirai.oneclickcrafting.stonecutter.OneClickStonecutterRecipe;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

public class OneClickStonecuttingHandler extends OneClickHandler implements OneClickEvents.StonecutterClick, OneClickEvents.SlotUpdate, OneClickEvents.ContainerResync {

   /** Give up on a result the server never sent (e.g. it rejected the click) after this many ticks. */
   private static final int RESULT_TIMEOUT_TICKS = 40;

   private int lastSelected;
   private OneClickStonecutterRecipe lastRecipe;
   private int resultWaitTicks;
   /** The current operation has not seen its first matching result from the server yet. */
   private boolean awaitingFirstResult;

   public OneClickStonecuttingHandler(OneClickCraftingMod mod) {
      super(mod);
   }

   @Override
   public void onInitialize() {
      OneClickEvents.STONECUTTER_CLICK.register(this);
      OneClickEvents.SLOT_UPDATE.register(this);
      OneClickEvents.CONTAINER_RESYNC.register(this);
      ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
         if (screen instanceof StonecutterScreen) {
            ScreenEvents.afterTick(screen).register(screen2 -> {
               tickResultWait();
               tick();
            });
            ScreenKeyboardEvents.beforeKeyPress(screen)
               //$ if >= 1.21.9 '.register((screen2, key) -> {' else '.register((screen2, key, _, _) -> {'
               .register((screen2, key) -> {
                  //~ if >=1.21.9 'key' -> 'key.key()'
                  if (mod.input.repeatLast.guard(key.key())) return;
                  onRepeatKeyPressed();
               });
            ScreenEvents.remove(screen).register(screen2 -> clearOp());
         }
      });
   }

   /**
    * Repeats the last recipe, but only once the client can see it. Right after a craft the server walks the
    * client through intermediate container states (input slot empty, then refilled), and in between the
    * client's recipe list is empty although material is left. Sending the click then would only be dropped
    * (the client would not take the server's answer), so wait for the list instead of sending anything.
    */
   @Override
   protected RepeatAttempt tryRepeat() {
      if (lastRecipe == null) return RepeatAttempt.EXHAUSTED;
      OneClickStonecutterRecipe current = mod.stonecutter.getRecipe(lastSelected);
      if (current == null) return RepeatAttempt.EXHAUSTED;
      if (current == OneClickStonecutterRecipe.EMPTY) {
         boolean materialLeft = isMaterialLeft();
         debug("tryRepeat(stonecutter): recipe list empty, materialLeft=" + materialLeft);
         return materialLeft ? RepeatAttempt.NOT_READY : RepeatAttempt.EXHAUSTED;
      }
      debug("fireRepeatCraft(stonecutter): repeating recipe=" + lastSelected);
      mod.stonecutter.selectRecipe(lastSelected);
      startOperation(lastSelected, mod.config.isEnableRightClick() ? 1 : 0);
      return hasOp() ? RepeatAttempt.FIRED : RepeatAttempt.EXHAUSTED;
   }

   @Override
   protected boolean canResumeRepeat() {
      return lastRecipe != null && isMaterialLeft();
   }

   /** The input slot is empty once the material ran out; put the new material in so the recipe list comes back. */
   @Override
   protected void onRepeatResume() {
      if (lastRecipe == null) return;
      if (mod.inventory.getSlot(0).count() > 0) return;
      OneClickStonecuttingOperation.fillInput(mod, lastRecipe);
   }

   /** Whether any of the recipe's input is on the client: in the input slot, the inventory, or on the cursor. */
   private boolean isMaterialLeft() {
      if (lastRecipe.ingredient().test(mod.inventory.getSlot(0))) return true;
      if (mod.inventory.findMatchingSlot(lastRecipe.ingredient()) != -1) return true;
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) return false;
      ItemStack carried = minecraft.player.containerMenu.getCarried();
      return !carried.isEmpty() && lastRecipe.ingredient().test(new OneClickItemStack(carried));
   }

   private void tickResultWait() {
      if (!hasOp()) return;
      if (awaitingFirstResult && !isMaterialLeft()) {
         // The repeat fired from a stale recipe list after the last material was used: the server has nothing
         // to cut, so no result is coming. This is the end of the repeat, not something to wait out.
         debug("tickResultWait(stonecutter): no material left, nothing to wait for");
         clearOp();
         if (isRepeating) fireRepeatCraft();
         return;
      }
      if (++resultWaitTicks < RESULT_TIMEOUT_TICKS) return;
      debug("tickResultWait(stonecutter): no result from the server after " + resultWaitTicks + " ticks, giving up");
      clearOp();
   }

   @Override
   public void onContainerResync() {
      if (Minecraft.getInstance().gui.screen() instanceof StonecutterScreen) wakeRepeat();
   }

   @Override
   public void onSlotUpdate(int slot, OneClickItemStack stack) {
      if (!(Minecraft.getInstance().gui.screen() instanceof StonecutterScreen)) return;
      if (slot == StonecutterMenu.INPUT_SLOT) {
         // The client rebuilds its recipe list when the input changes, so a repeat that found it empty can retry.
         debug("stonecutter input slot set by server: " + stack.count() + " " + stack.stack().getItem());
         wakeRepeat();
      } else if (slot == StonecutterMenu.RESULT_SLOT && !stack.isEmpty()) {
         onResultSlotUpdate(stack);
      }
   }

   private void onResultSlotUpdate(OneClickItemStack stack) {
      if (!hasOp()) {
         debug("onResultSlotUpdate(stonecutter): no active operation, ignoring " + stack.count() + " " + stack.stack()
            .getItemName().getString());
         wakeRepeat();
         return;
      }
      if (!op.checkOutput(stack)) {
         debug(
            "onResultSlotUpdate(stonecutter): output mismatch (expected=" + op.getResult() + " got=" + stack + "), ignoring");
         return;
      }
      debug("onResultSlotUpdate(stonecutter): output matched " + stack + ", executing craft");
      awaitingFirstResult = false;
      if (op.craft()) {
         debug("onResultSlotUpdate(stonecutter): craft complete");
         onCraftComplete();
      } else {
         debug("onResultSlotUpdate(stonecutter): craft deferred, waiting for next update");
      }
   }

   @Override
   public void onStonecutterClick(int selectedRecipe, int button) {
      startOperation(selectedRecipe, button);
   }

   private void startOperation(int selectedRecipe, int button) {
      if (hasOp()) {
         debug("onStonecutterClick: operation in progress, ignoring");
         return;
      }
      debug("onStonecutterClick: recipe=" + selectedRecipe + " button=" + button);
      OneClickStonecutterRecipe recipe = mod.stonecutter.getRecipe(selectedRecipe);
      setOp(OneClickStonecuttingOperation.create(mod, selectedRecipe, recipe, button));
      if (op.notValid()) {
         debug("onStonecutterClick: operation invalid, discarding");
         clearOp();
         return;
      }
      debug("onStonecutterClick: operation valid, waiting for result slot update");
      resultWaitTicks = 0;
      awaitingFirstResult = true;
      lastSelected = selectedRecipe;
      lastRecipe = recipe;
   }
}
