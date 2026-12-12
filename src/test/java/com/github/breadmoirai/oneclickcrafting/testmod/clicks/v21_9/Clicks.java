//? >=1.21.9 {
package com.github.breadmoirai.oneclickcrafting.testmod.clicks.v21_9;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

public final class Clicks {
   private Clicks() {
   }

   /** Clicks the target at GUI coordinates, as a mouse click would deliver it. */
   public static void click(GuiEventListener target, double x, double y, int button) {
      target.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0)), false);
   }
}
//?}