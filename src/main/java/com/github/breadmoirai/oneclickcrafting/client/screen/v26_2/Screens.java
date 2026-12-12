//? >=26.2 {
package com.github.breadmoirai.oneclickcrafting.client.screen.v26_2;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class Screens {
   private Screens() {
   }

   /** The screen the player has open, or null. */
   public static Screen current() {
      return Minecraft.getInstance().gui.screen();
   }
}
//?}