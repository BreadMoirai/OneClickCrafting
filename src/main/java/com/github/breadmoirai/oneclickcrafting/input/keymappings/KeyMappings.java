package com.github.breadmoirai.oneclickcrafting.input.keymappings;

import com.github.breadmoirai.oneclickcrafting.client.Ids;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/**
 * @since 1.21.9
 */
public final class KeyMappings {
   private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Ids.of("keybindings"));

   private KeyMappings() {
   }

   public static KeyMapping register(String id) {
      return KeyRegistrations.register(new KeyMapping(id, KeyTypes.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY));
   }
}
