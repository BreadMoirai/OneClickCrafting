//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.mixin.v26_4;

import com.github.breadmoirai.oneclickcrafting.config.OneClickCraftingConfig;
import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import com.github.breadmoirai.oneclickcrafting.input.MouseButtons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;

/**
 * MC 26.4 turned the stonecutter recipe entries into {@link IconRadioButton}s (the screen no longer
 * handles mouse clicks itself), so stonecutter clicks are observed on the button.
 */
@Mixin(IconRadioButton.class)
public abstract class IconRadioButtonMixin extends Button {
   protected IconRadioButtonMixin(int x, int y, int width, int height, Component message, Button.OnPress onPress, Button.CreateNarration createNarration) {
      super(x, y, width, height, message, onPress, createNarration);
   }

   @Override
   public boolean isValidClickButton(MouseButtonInfo buttonInfo) {
      OneClickCraftingConfig config = OneClickCraftingConfig.getInstance();
      if (buttonInfo.button() == MouseButtons.RIGHT
         && config.isEnableRightClick()
         && config.isEnableStonecutter()
         && Minecraft.getInstance().gui.screen() instanceof StonecutterScreen) {
         return true;
      }
      return super.isValidClickButton(buttonInfo);
   }

   @Override
   public void onPress(InputWithModifiers input) {
      StonecutterScreen screen = Minecraft.getInstance().gui.screen() instanceof StonecutterScreen s ? s : null;
      int prevSelected = screen != null ? screen.getMenu().getSelectedRecipeIndex() : -1;
      super.onPress(input);
      if (screen == null || !(input instanceof MouseButtonEvent click)) return;
      int selectedRecipe = screen.getMenu().getSelectedRecipeIndex();
      if (selectedRecipe != -1 && selectedRecipe != prevSelected) {
         OneClickEvents.STONECUTTER_CLICK.invoker().onStonecutterClick(selectedRecipe, MouseButtons.toInternal(click.button()));
      }
   }
}
//?}
