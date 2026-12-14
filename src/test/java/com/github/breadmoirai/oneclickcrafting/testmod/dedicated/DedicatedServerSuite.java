package com.github.breadmoirai.oneclickcrafting.testmod.dedicated;

import com.github.breadmoirai.oneclickcrafting.testmod.DedicatedServerWorld;
import com.github.breadmoirai.oneclickcrafting.testmod.OutgoingPackets;
import com.github.breadmoirai.oneclickcrafting.testmod.suite.RepeatLastTests;
import com.github.breadmoirai.oneclickcrafting.testmod.suite.TestSuite;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import org.slf4j.LoggerFactory;

/**
 * @since 26.3
 */
@SuppressWarnings("UnstableApiUsage")
public final class DedicatedServerSuite {
   private DedicatedServerSuite() {
   }

   public static void run(ClientGameTestContext context) {
      if (!DedicatedServerWorld.isEulaAccepted()) {
         LoggerFactory.getLogger("one-click-crafting-testmod")
            .warn("Skipping the dedicated server suite: set eula=true in the run directory's eula.txt to run it");
         return;
      }
      try (DedicatedServerWorld server = DedicatedServerWorld.connect(context)) {
         TestSuite.prepareWorld(context, server);
         OutgoingPackets.setDelay(100);
         RepeatLastTests repeatLastTests = new RepeatLastTests(context, server);
         repeatLastTests.repeatLastReCrafts();
         repeatLastTests.repeatLastStack();
         repeatLastTests.repeatLastStacksFullInventory();
         repeatLastTests.repeatLastDropKeyDropsManyItems();
      }
   }
}
