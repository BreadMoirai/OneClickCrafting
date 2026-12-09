package com.github.breadmoirai.oneclickcrafting.inventory;

import java.util.function.Predicate;
import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.inventory.v26_1.OneClickInventoryImpl;

public abstract class OneClickInventory {

   public static OneClickInventory getInstance() {
      return new OneClickInventoryImpl();
   }

   public void clickSlot(int slotNum,
                         int mouseButton,
                         OneClickInventoryAction action) {
      clickSlot(slotNum, mouseButton, action, false);
   }

   /**
    * @param forceResync send the click with a state id the server can never match, so once the server has
    *                    processed it, it answers with one full container sync. The client can wait for that
    *                    sync to know the server is done with the click: taking from a crafting result slot
    *                    makes the server send a result slot update for every item it crafts.
    */
   public abstract void clickSlot(int slotNum,
                                  int mouseButton,
                                  OneClickInventoryAction action,
                                  boolean forceResync);

   public void leftClickSlot(int slotNum)
   {
      clickSlot(slotNum, 0, OneClickInventoryAction.PICKUP);
   }

   public void moveMatchingIntoSlot(int slotNum)
   {
      clickSlot(slotNum, 0, OneClickInventoryAction.PICKUP);
      clickSlot(slotNum, 0, OneClickInventoryAction.PICKUP_ALL);
      clickSlot(slotNum, 0, OneClickInventoryAction.PICKUP);
   }

   public void rightClickSlot(int slotNum)
   {
      clickSlot(slotNum, 1, OneClickInventoryAction.PICKUP);
   }

   public void shiftClickSlot(int slotNum)
   {
      clickSlot(slotNum, 0, OneClickInventoryAction.QUICK_MOVE);
   }

   public void dropItemsFromCursor()
   {
      clickSlot(-999, 0, OneClickInventoryAction.PICKUP);
   }

   public void dropItem(int slotNum)
   {
      clickSlot(slotNum, 0, OneClickInventoryAction.THROW);
   }

   public void dropStack(int slotNum)
   {
      clickSlot(slotNum, 1, OneClickInventoryAction.THROW);
   }

   /** Takes the whole crafting result into the inventory, then has the server resync the container. */
   public void shiftClickResult(int slotNum)
   {
      clickSlot(slotNum, 0, OneClickInventoryAction.QUICK_MOVE, true);
   }

   /** Drops one crafting result, then has the server resync the container. */
   public void dropResultItem(int slotNum)
   {
      clickSlot(slotNum, 0, OneClickInventoryAction.THROW, true);
   }

   /** Drops every crafting result, then has the server resync the container. */
   public void dropResultStack(int slotNum)
   {
      clickSlot(slotNum, 1, OneClickInventoryAction.THROW, true);
   }

   public abstract OneClickItemStack getSlot(int slotNum);

   public abstract int findMatchingSlot(Predicate<OneClickItemStack> predicate);
}
