package com.github.breadmoirai.oneclickcrafting.stonecutter;

import net.minecraft.world.inventory.StonecutterMenu;

/**
 * @since 26.4
 */
public final class VisibleRecipes {
   private VisibleRecipes() {
   }

   public static int count(StonecutterMenu menu) {
      return menu.getVisibleRecipes().size();
   }
}
