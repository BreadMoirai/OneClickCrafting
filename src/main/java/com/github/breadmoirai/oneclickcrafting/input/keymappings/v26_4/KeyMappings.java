//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.input.keymappings.v26_4;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.minecraft.resources.Identifier;

public final class KeyMappings {
   private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("oneclickcrafting", "keybindings"));

   private KeyMappings() {
   }

   /** Registers an unbound key mapping, listed under the mod's own category in the controls screen. */
   public static KeyMapping register(String id) {
      // only used with a crafting screen open: no conflicts with in-game keys
      return KeyMappingHelper.registerKeyMapping(new KeyMapping(id, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY), KeyMappingContext.IN_SCREEN);
   }
}
//?}