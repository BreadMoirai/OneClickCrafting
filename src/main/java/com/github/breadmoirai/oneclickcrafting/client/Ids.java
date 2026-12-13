package com.github.breadmoirai.oneclickcrafting.client;

import net.minecraft.resources.Identifier;

/**
 * @since 1.21.11
 */
public final class Ids {
   private Ids() {
   }

   public static Identifier of(String path) {
      return Identifier.fromNamespaceAndPath("oneclickcrafting", path);
   }
}
