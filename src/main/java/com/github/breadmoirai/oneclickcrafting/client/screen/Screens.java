package com.github.breadmoirai.oneclickcrafting.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * @since 26.2
 */
public final class Screens {
   private Screens() {
   }

   public static Screen current() {
      return Minecraft.getInstance().gui.screen();
   }
}
