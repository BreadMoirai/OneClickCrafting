package com.github.breadmoirai.oneclickcrafting.item;

import net.minecraft.world.item.ItemStack;

/**
 * @since 26.1
 */
public final class ItemNames {
   private ItemNames() {
   }

   public static String of(ItemStack stack) {
      return stack.getItemName().getString();
   }
}
