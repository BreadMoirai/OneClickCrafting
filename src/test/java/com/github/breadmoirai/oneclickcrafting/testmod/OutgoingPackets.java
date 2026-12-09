package com.github.breadmoirai.oneclickcrafting.testmod;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Test-only hooks on the packets the client sends: an optional one-way delay (a single scheduler thread
 * with a fixed delay keeps them in order) and a count of recipe placements.
 */
public final class OutgoingPackets {
   private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread thread = new Thread(r, "OCC simulated latency");
      thread.setDaemon(true);
      return thread;
   });
   private static final ThreadLocal<Boolean> SENDING = ThreadLocal.withInitial(() -> false);
   private static final AtomicInteger RECIPE_PLACEMENTS = new AtomicInteger();
   private static volatile int delayMillis = 0;

   private OutgoingPackets() {
   }

   public static void setDelay(int millis) {
      delayMillis = millis;
   }

   /**
    * @return true if {@code send} was scheduled for later (the caller should not send now)
    */
   public static boolean delay(Runnable send) {
      if (delayMillis <= 0 || SENDING.get()) return false;
      SCHEDULER.schedule(() -> {
         SENDING.set(true);
         try {
            send.run();
         } finally {
            SENDING.set(false);
         }
      }, delayMillis, TimeUnit.MILLISECONDS);
      return true;
   }

   public static void countRecipePlacement() {
      RECIPE_PLACEMENTS.incrementAndGet();
   }

   /** Recipe placements sent since the last call. */
   public static int takeRecipePlacements() {
      return RECIPE_PLACEMENTS.getAndSet(0);
   }
}
