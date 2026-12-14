package com.github.breadmoirai.oneclickcrafting.testmod.suite;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * @since 26.3
 */
public final class ChunkWait {
   private ChunkWait() {
   }

   public static void forDownload(TestSingleplayerContext world) {
      world.getConnection().waitForChunksDownload();
   }
}
