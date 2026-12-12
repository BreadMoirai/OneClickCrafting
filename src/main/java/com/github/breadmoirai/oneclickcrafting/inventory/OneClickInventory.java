package com.github.breadmoirai.oneclickcrafting.inventory;

import com.github.breadmoirai.oneclickcrafting.client.screen.v26_2.Screens;
import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.mixin.AbstractContainerMenuAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.function.Predicate;

public class OneClickInventory {

   public static OneClickInventory getInstance() {
      return new OneClickInventory();
   }

   private static AbstractContainerMenu getMenu() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!(Screens.current() instanceof AbstractContainerScreen<? extends AbstractContainerMenu> containerScreen))
         return null;
      return containerScreen.getMenu();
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
   public void clickSlot(int slotNum,
                         int mouseButton,
                         OneClickInventoryAction action,
                         boolean forceResync) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player == null) return;
      if (minecraft.gameMode == null) return;
      AbstractContainerMenu menu = getMenu();
      if (menu == null) return;
      int stateId = menu.getStateId();
      // Server state ids are 15-bit, so -1 never matches and the server always answers with a full sync.
      if (forceResync) ((AbstractContainerMenuAccessor) menu).oneclick$setStateId(-1);
      minecraft.gameMode.handleContainerInput(menu.containerId, slotNum, mouseButton, action.mapping(), player);
      if (forceResync) ((AbstractContainerMenuAccessor) menu).oneclick$setStateId(stateId);
   }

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

   public OneClickItemStack getSlot(int slotNum) {
      AbstractContainerMenu menu = getMenu();
      if (menu == null) return null;
      Slot slot = menu.getSlot(slotNum);
      return new OneClickItemStack(slot.getItem());
   }

   public int findMatchingSlot(Predicate<OneClickItemStack> predicate) {
      AbstractContainerMenu menu = getMenu();
      if (menu == null) return -1;
      NonNullList<Slot> slots = menu.slots;
      for (int i = 0; i < slots.size(); i++) {
         Slot slot = menu.getSlot(i);
         if (!(slot.container instanceof Inventory)) continue;
         if (!predicate.test(new OneClickItemStack(slot.getItem()))) continue;
         return slot.index;
      }
      return -1;
   }
}
