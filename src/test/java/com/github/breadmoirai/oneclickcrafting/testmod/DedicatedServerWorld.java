package com.github.breadmoirai.oneclickcrafting.testmod;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Presents a dedicated server and the client's connection to it as a {@link TestSingleplayerContext},
 * so the existing suites can run unchanged against a real network connection.
 *
 * @since 26.3
 */
@SuppressWarnings("UnstableApiUsage")
public final class DedicatedServerWorld implements TestSingleplayerContext {
   private final TestDedicatedServerContext server;
   private final TestDedicatedServerConnection connection;

   private DedicatedServerWorld(TestDedicatedServerContext server, TestDedicatedServerConnection connection) {
      this.server = server;
      this.connection = connection;
   }

   /**
    * The dedicated server only starts once its EULA is accepted in the run directory's eula.txt, which
    * is the tester's call to make.
    */
   public static boolean isEulaAccepted() {
      try {
         return Files.readAllLines(Path.of("eula.txt")).stream().anyMatch(line -> line.trim().equals("eula=true"));
      } catch (IOException e) {
         return false;
      }
   }

   private static int freePort() {
      try (java.net.ServerSocket socket = new java.net.ServerSocket(0)) {
         return socket.getLocalPort();
      } catch (IOException e) {
         throw new IllegalStateException("No free port for the dedicated test server", e);
      }
   }

   public static DedicatedServerWorld connect(ClientGameTestContext context) {
      // A flat world without structures keeps startup inside the API's fixed start timeout.
      Properties properties = new Properties();
      properties.setProperty("level-type", "minecraft:flat");
      properties.setProperty("generate-structures", "false");
      properties.setProperty("server-port", String.valueOf(freePort()));
      TestDedicatedServerContext server = context.worldBuilder().setUseConsistentSettings(true).createServer(properties);
      return new DedicatedServerWorld(server, server.connect());
   }

   @Override
   public TestWorldSave getWorldSave() {
      throw new UnsupportedOperationException("A dedicated server has no singleplayer save");
   }

   @Override
   public TestServerConnection getConnection() {
      return connection;
   }

   @Override
   public TestServerContext getServer() {
      return server;
   }

   @Override
   public void close() {
      OutgoingPackets.setDelay(0);
      connection.close();
      server.close();
   }
}
