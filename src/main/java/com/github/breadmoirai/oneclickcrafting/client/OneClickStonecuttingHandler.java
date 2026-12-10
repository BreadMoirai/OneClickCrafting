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

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

public class OneClickStonecuttingHandler extends OneClickHandler implements OneClickEvents.StonecutterClick, OneClickEvents.ResultSlotUpdate {

   private int lastSelected;
   private OneClickStonecutterRecipe lastRecipe;

   public OneClickStonecuttingHandler(OneClickCraftingMod mod) {
      super(mod);
   }

   @Override
   public void onInitialize() {
      OneClickEvents.STONECUTTER_CLICK.register(this);
      OneClickEvents.RESULT_SLOT_UPDATE.register(this);
      ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
         if (screen instanceof StonecutterScreen) {
            ScreenEvents.afterTick(screen).register(screen2 -> tick());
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

   @Override
   protected void fireRepeatCraft() {
      if (hasOp()) return;
      debug("fireRepeatCraft(stonecutter): repeating recipe=" + lastSelected);
      mod.stonecutter.selectRecipe(lastSelected);
   }

   @Override
   public void onResultSlotUpdate(OneClickItemStack stack) {
      if (!hasOp()) {
         debug("onResultSlotUpdate(stonecutter): no active operation, ignoring " + stack.count() + " " + stack.stack()
            .getItemName().getString(), () -> {
            Screen screen = Minecraft.getInstance().gui.screen();
            return screen instanceof StonecutterScreen;
         });
         return;
      }
      if (!op.checkOutput(stack)) {
         debug(
            "onResultSlotUpdate(stonecutter): output mismatch (expected=" + op.getResult() + " got=" + stack + "), ignoring");
         return;
      }
      debug("onResultSlotUpdate(stonecutter): output matched " + stack + ", executing craft");
      if (op.craft()) {
         debug("onResultSlotUpdate(stonecutter): craft complete");
         onCraftComplete();
      } else {
         debug("onResultSlotUpdate(stonecutter): craft deferred, waiting for next update");
      }
   }

   @Override
   public void onStonecutterClick(int selectedRecipe, int button) {
      if (hasOp()) {
         debug("onStonecutterClick: operation in progress, ignoring re-entrant selectRecipe call");
         return;
      }
      debug("onStonecutterClick: recipe=" + selectedRecipe + " button=" + button);
      OneClickStonecutterRecipe recipe = mod.stonecutter.getRecipe(selectedRecipe);
      setOp(OneClickStonecuttingOperation.create(mod, selectedRecipe, recipe, button));
      if (op.notValid()) {
         debug("onStonecutterClick: operation invalid, discarding");
         if (recipe == OneClickStonecutterRecipe.EMPTY) {
            // The recipe list was empty: record what the client holds, to tell "out of material" from "input not confirmed yet".
            debug("onStonecutterClick: empty recipe list: slot0=" + mod.inventory.getSlot(0).count() + " "
               + mod.inventory.getSlot(0).stack().getItem() + " slot1=" + mod.inventory.getSlot(1).count()
               + " materialInInventory=" + (lastRecipe != null && mod.inventory.findMatchingSlot(lastRecipe.ingredient()) != -1)
               + " isRepeating=" + isRepeating);
         }
         clearOp();
         return;
      }
      debug("onStonecutterClick: operation valid, waiting for result slot update");
      lastSelected = selectedRecipe;
      lastRecipe = recipe;
   }
}
