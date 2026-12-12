package com.github.breadmoirai.oneclickcrafting.operation;

import com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod;
import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

public class OneClickCraftingOperation extends OneClickOperation {
   private final OneClickRecipe recipe;

   public static OneClickCraftingOperation create(OneClickCraftingMod mod, OneClickRecipe recipe, int button) {
      return new OneClickCraftingOperation(mod, recipe, button);
   }

   public OneClickCraftingOperation(OneClickCraftingMod mod, OneClickRecipe recipe, int button) {
      super(mod, recipe.id(), button, recipe.result());
      this.recipe = recipe;
   }

   /**
    * <a href="https://github.com/BreadMoirai/OneClickCrafting/issues/25">Issue #25</a>
    * Edge case handling for when
    * the server's InputSlotFiller.fill() returns early (no inventory changes,
    * no onContentChanged, no ScreenHandlerSlotUpdateS2CPacket for slot 0) only when:
    *     – the grid already matches the clicked recipe AND the player's inventory
    *       has no additional matching ingredients (countCrafts == 1, limited to
    *       whatever is already in the grid).
    * We therefore only take the result without waiting for a slot update for this case, detected by
    * checking that the player's main inventory alone (without grid items) cannot
    * satisfy the recipe's crafting requirements — meaning no extra ingredients exist.
    * <p>
    * This applies to both the 2×2 inventory grid (InventoryScreen, slots 1–4) and
    * the 3×3 crafting table grid (CraftingScreen, slots 1–9).
    * @return false if we should move the output item immediately
    */
   @Override
   public boolean shouldWaitForResultSlotUpdate() {
      return getMod().recipeBook.waitsForResult() && !(canCraftMore() || anySlotMax());
   }

   /** @return true if clicking on a recipe would add more items into the input slots */
   public boolean canCraftMore() {
      return getMod().recipeBook.canCraftMore(recipe);
   }

   /**
    * The slot is already at max stack size, so nothing more can be added regardless of inventory contents.
    * @return true if any input slot is at max stack size
    */
   public boolean anySlotMax() {
      Screen screen = Minecraft.getInstance().gui.screen();
      int maxGridSlot = screen instanceof InventoryScreen ? 4 : screen instanceof CraftingScreen ? 9 : 0;
      for (int slotIdx = 1; slotIdx <= maxGridSlot; slotIdx++) {
         OneClickItemStack s = getMod().inventory.getSlot(slotIdx);
         if (!s.isEmpty() && s.count() >= s.stack().getMaxStackSize()) {
            return true;
         }
      }
      return false;
   }

   @Override
   public boolean craft() {
      Screen screen = Minecraft.getInstance().gui.screen();
      if (!(screen instanceof InventoryScreen || screen instanceof CraftingScreen)) return false;
      if (isDrop()) {
         if (isShift()) {
            debug("craft: drop stack (slot 0)");
            getMod().inventory.dropResultStack(0);
         } else {
            debug("craft: drop item (slot 0)");
            getMod().inventory.dropResultItem(0);
         }
      } else {
         debug("craft: shift-click (slot 0)");
         getMod().inventory.shiftClickResult(0);
      }
      return true;
   }
}
