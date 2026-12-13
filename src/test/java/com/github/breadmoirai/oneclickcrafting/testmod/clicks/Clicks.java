package com.github.breadmoirai.oneclickcrafting.testmod.clicks;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

/**
 * @since 1.21.9
 */
public final class Clicks {
   private Clicks() {
   }

   public static void click(GuiEventListener target, double x, double y, int button) {
      target.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0)), false);
   }
}
