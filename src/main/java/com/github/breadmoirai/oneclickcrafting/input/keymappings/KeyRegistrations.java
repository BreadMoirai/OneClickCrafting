package com.github.breadmoirai.oneclickcrafting.input.keymappings;

import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

/**
 * @since 26.4
 */
public final class KeyRegistrations {
   private KeyRegistrations() {
   }

   public static KeyMapping register(KeyMapping mapping) {
      return KeyMappingHelper.registerKeyMapping(mapping, KeyMappingContext.IN_SCREEN);
   }
}
