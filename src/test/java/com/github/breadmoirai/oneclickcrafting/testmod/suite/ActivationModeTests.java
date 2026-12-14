package com.github.breadmoirai.oneclickcrafting.testmod.suite;

import com.github.breadmoirai.oneclickcrafting.testmod.context.*;
import com.github.breadmoirai.oneclickcrafting.testmod.OneClickTests;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public class ActivationModeTests extends OneClickTests {

   public ActivationModeTests(ClientGameTestContext context, TestSingleplayerContext world) {
      super(context, world);
   }

   public void alwaysOffNoModifierNoAction() {
      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_ALWAYS_ON, false);
      config.saveAndCloseYacl();
      config.closeModsScreen();

      for (CraftContext ctx : contexts) {
         ctx.prepare();
         ctx.click(RIGHT);
         wait(2);
         assertInventoryCount(ctx.outputItem, 0);
         ctx.close();
      }

      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_ALWAYS_ON, true);
      config.saveAndCloseYacl();
      config.closeModsScreen();
   }

   public void alwaysOffCtrlHoldEnables() {
      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_ALWAYS_ON, false);
      config.saveAndCloseYacl();
      config.closeModsScreen();

      for (CraftContext ctx : contexts) {
         ctx.prepare();
         input.holdControl();
         ctx.click(RIGHT);
         wait(2);
         input.releaseControl();
         assertInventoryAtLeast(ctx.outputItem, ctx.outputCount);
         ctx.close();
      }

      config.openConfigViaModMenu();
      config.setYaclToggle(LABEL_ALWAYS_ON, true);
      config.saveAndCloseYacl();
      config.closeModsScreen();
   }

   public void alwaysOnCtrlHoldDisables() {
      for (CraftContext ctx : contexts) {
         ctx.prepare();
         input.holdControl();
         ctx.click(RIGHT);
         wait(2);
         input.releaseControl();
         assertInventoryCount(ctx.outputItem, 0);
         ctx.close();
      }
   }

   public void alwaysOnAltHoldDisables() {
      for (CraftContext ctx : contexts) {
         ctx.prepare();
         context.getInput().holdAlt();
         ctx.click(RIGHT);
         wait(2);
         context.getInput().releaseAlt();
         assertInventoryCount(ctx.outputItem, 0);
         ctx.close();
      }
   }
}
