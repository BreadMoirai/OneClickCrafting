package com.github.breadmoirai.oneclickcrafting.client;

import net.minecraft.world.item.ItemStack;

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

/**
 * Debug-log lines that narrow down the stonecutter repeat stall (the client's recipe list is empty when a repeat fires
 * even though material is left): they show what the server told the client about the stonecutter's input slot,
 * so the log of a stalled run says whether the slot was reverted, never confirmed, or the client never rebuilt its list.
 */
public final class StonecutterDebug {
   private StonecutterDebug() {
   }

   /** The server set a stonecutter slot (input slot 0), as seen after the client applied it. */
   public static void stonecutterSlotSet(int slot, ItemStack stack) {
      debug("stonecutter slot " + slot + " set by server: " + stack.getCount() + " " + stack.getItem());
   }
}
