package com.github.breadmoirai.oneclickcrafting.client;

import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.operation.OneClickCraftingOperation;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipe;

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.CraftingMenu;

public class OneClickCraftingHandler extends OneClickHandler implements OneClickEvents.RecipeClick, OneClickEvents.SlotUpdate, OneClickEvents.ContainerResync {

   /** Give up on a resync the server never sent (e.g. it rejected the click) after this many ticks. */
   private static final int RESYNC_TIMEOUT_TICKS = 40;

   /**
    * Crafts sent to the server whose full container resync has not arrived yet. While the server crafts,
    * it sends a result slot update for every item it makes; those updates are not a fresh result, so the
    * handler ignores result updates until the resync shows the server is done.
    */
   private int pendingResyncs;
   private int resyncWaitTicks;
   /**
    * The current operation has not yet decided whether to wait for a result update or take the result
    * right away. The decision waits for the next tick, so the recipe placement (which a click on the recipe
    * book sends after this handler runs) always reaches the server before the craft, and for any pending
    * resync, so it is made from an up-to-date client inventory.
    */
   private boolean awaitingDecision;

   public OneClickCraftingHandler(OneClickCraftingMod mod) {
      super(mod);
   }

   @Override
   public void onInitialize() {
      OneClickEvents.RECIPE_CLICK.register(this);
      OneClickEvents.SLOT_UPDATE.register(this);
      OneClickEvents.CONTAINER_RESYNC.register(this);
      ScreenEvents.BEFORE_INIT.register((_, screen, _, _) -> {
         if (screen instanceof InventoryScreen || screen instanceof CraftingScreen) {
            ScreenEvents.afterTick(screen).register(_ -> {
               tickResync();
               if (hasOp() && awaitingDecision && pendingResyncs == 0) decide();
               tick();
            });
            ScreenKeyboardEvents.beforeKeyPress(screen)
               //$ if >= 1.21.9 '.register((screen2, key) -> {' else '.register((screen2, key, _, _) -> {'
               .register((screen2, key) -> {
                  //~ if >=1.21.9 'key' -> 'key.key()'
                  if (mod.input.repeatLast.guard(key.key())) return;
                  onRepeatKeyPressed();
               });
            ScreenEvents.remove(screen).register(_ -> {
               clearOp();
               pendingResyncs = 0;
               awaitingDecision = false;
            });
         }
      });
   }

   @Override
   public boolean isBusy() {
      return super.isBusy() || awaitingDecision || pendingResyncs > 0;
   }

   @Override
   public void onRecipeClick(OneClickRecipe recipe, int button) {
      debug("onRecipeClick: recipe=" + recipe.id() + " button=" + button);
      setOp(OneClickCraftingOperation.create(mod, recipe, button));
      if (op.notValid()) {
         debug("onRecipeClick: operation invalid, discarding");
         clearOp();
         return;
      }
      awaitingDecision = true;
   }

   /**
    * Decides, from an up-to-date client inventory, whether the server will send a result slot update for
    * the current operation or the result has to be taken right away.
    */
   private void decide() {
      awaitingDecision = false;
      if (op.shouldWaitForResultSlotUpdate()) {
         debug("decide: waiting for result slot update");
         return;
      }
      debug("decide: crafting immediately (no slot update needed)");
      craftAndComplete();
   }

   private void craftAndComplete() {
      if (op.craft()) {
         pendingResyncs++;
         resyncWaitTicks = 0;
      }
      onCraftComplete();
   }

   @Override
   public void onContainerResync() {
      if (pendingResyncs == 0) return;
      pendingResyncs--;
      debug("onContainerResync: pendingResyncs=" + pendingResyncs);
   }

   private void tickResync() {
      if (pendingResyncs == 0) return;
      if (++resyncWaitTicks < RESYNC_TIMEOUT_TICKS) return;
      debug("tickResync: no resync from the server after " + resyncWaitTicks + " ticks, continuing");
      pendingResyncs = 0;
   }

   @Override
   protected boolean canResumeRepeat() {
      return mod.recipeBook.canCraftLast();
   }

   @Override
   protected RepeatAttempt tryRepeat() {
      if (!mod.recipeBook.canCraftLast()) {
         debug("tryRepeat(crafting): last recipe is not craftable");
         return RepeatAttempt.EXHAUSTED;
      }
      OneClickRecipe recipe = mod.recipeBook.selectLast(mod.input.isShiftDown());
      debug("fireRepeatCraft: recipe=" + (recipe == null ? null : recipe.id()));
      if (recipe == null) return RepeatAttempt.EXHAUSTED;
      OneClickEvents.RECIPE_CLICK.invoker().onRecipeClick(recipe, mod.config.isEnableLeftClick() ? 0 : 1);
      return RepeatAttempt.FIRED;
   }

   @Override
   public void onSlotUpdate(int slot, OneClickItemStack stack) {
      if (slot != CraftingMenu.RESULT_SLOT || stack.isEmpty()) return;
      Screen screen = Minecraft.getInstance().gui.screen();
      if (!(screen instanceof InventoryScreen || screen instanceof CraftingScreen)) return;
      onResultSlotUpdate(stack);
   }

   private void onResultSlotUpdate(OneClickItemStack stack) {
      if (!hasOp()) {
         debug("onResultSlotUpdate(crafting): no active operation, ignoring " + stack.count() + " " + stack.stack()
            .getItemName().getString());
         return;
      }
      if (pendingResyncs > 0) {
         debug("onResultSlotUpdate(crafting): server is still finishing the last craft, ignoring " + stack);
         return;
      }
      if (!op.checkOutput(stack)) {
         debug(
            "onResultSlotUpdate(crafting): output mismatch (expected=" + op.getResult() + " got=" + stack + "), ignoring");
         return;
      }
      debug("onResultSlotUpdate(crafting): output matched " + stack + ", executing craft");
      awaitingDecision = false;
      craftAndComplete();
   }
}
