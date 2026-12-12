package com.github.breadmoirai.oneclickcrafting.client;

import com.github.breadmoirai.oneclickcrafting.input.screenkeys.v21_9.ScreenKeys;
import com.github.breadmoirai.oneclickcrafting.operation.OneClickOperation;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.Predicate;

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

public abstract class OneClickHandler {
   private static final int REPEAT_READY_TIMEOUT_TICKS = 40;

   protected enum RepeatAttempt {
      FIRED,
      /** Nothing was sent: the client does not yet see what it needs. Try again when it changes. */
      NOT_READY,
      EXHAUSTED
   }

   protected OneClickCraftingMod mod;
   protected boolean isRepeating;
   protected int repeatDelayInitial;
   protected int repeatDelayInterval;
   protected OneClickOperation op;
   /** A repeat is due but the client is not ready for it yet; it is re-checked until it fires or times out. */
   private boolean repeatPending;
   private int repeatPendingTicks;
   /**
    * The repeat ran out of things to repeat while the key is still held. It keeps watching, and picks up again
    * as soon as {@link #canResumeRepeat()} turns true (e.g. new material arrives in the inventory).
    */
   private boolean repeatWatching;
   private boolean watchCanResume;

   public OneClickHandler(OneClickCraftingMod mod) {
      this.mod = mod;
      this.isRepeating = false;
      this.repeatDelayInitial = -1;
      this.repeatDelayInterval = -1;
      this.op = null;
   }

   public abstract void onInitialize();

   protected final void attachToScreens(Predicate<Screen> accepts) {
      ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
         if (!accepts.test(screen)) return;
         ScreenEvents.afterTick(screen).register(screen2 -> onScreenTick());
         ScreenKeys.onKeyPress(screen, key -> {
            if (mod.input.repeatLast.guard(key)) return;
            onRepeatKeyPressed();
         });
         ScreenEvents.remove(screen).register(screen2 -> onScreenClosed());
      });
   }

   protected abstract void onScreenTick();

   protected abstract void onScreenClosed();

   public final void tick() {
      if (!mod.input.repeatLast.isDown()) {
         isRepeating = false;
         repeatDelayInitial = -1;
         repeatDelayInterval = -1;
         repeatPending = false;
         repeatWatching = false;
         return;
      }
      if (repeatPending) tickPendingRepeat();
      if (repeatWatching) tickWatchingRepeat();
      if (repeatDelayInitial > 0) {
         repeatDelayInitial--;
         if (repeatDelayInitial == 0) {
            fireRepeatCraft();
         }
      } else if (repeatDelayInterval > 0) {
         repeatDelayInterval--;
      } else if (repeatDelayInterval == 0) {
         repeatDelayInterval = -1;
         fireRepeatCraft();
      }
   }

   /**
    * A craft still waiting on the server is not interrupted: marking the handler as repeating is enough
    * for {@link #onCraftComplete()} to continue.
    */
   protected void onRepeatKeyPressed() {
      if (isRepeating) return;
      isRepeating = true;
      if (!hasOp()) fireRepeatCraft();
   }

   protected void onCraftComplete() {
      debug("onCraftComplete: clearing op, isRepeating=" + isRepeating);
      debug("onCraftComplete: repeatDelayInitial = " + repeatDelayInitial);
      debug("onCraftComplete: repeatDelayInterval = " + repeatDelayInterval);
      clearOp();
      if (!isRepeating) return;
      if (repeatDelayInitial == -1) {
         repeatDelayInitial = mod.config.getRepeatDelay();
         debug("onCraftComplete: set repeatDelayInitial = " + repeatDelayInitial);
      }
      if (repeatDelayInterval == -1) {
         repeatDelayInterval = mod.config.getRepeatInterval();
         debug("onCraftComplete: set repeatDelayInterval = " + repeatDelayInterval);
      }
      if (repeatDelayInitial == 0 && repeatDelayInterval == 0) {
         repeatDelayInterval = -1;
         fireRepeatCraft();
      }
   }

   /** Must not send anything unless it returns {@link RepeatAttempt#FIRED}. */
   protected abstract RepeatAttempt tryRepeat();

   /**
    * Fires one repeat craft. A repeat that is not ready is kept pending instead of dropped, so a repeat that
    * lands in a window where the client has not caught up with the server still happens.
    */
   protected final void fireRepeatCraft() {
      if (hasOp()) return;
      switch (tryRepeat()) {
         case FIRED -> {
            repeatPending = false;
            repeatWatching = false;
         }
         case EXHAUSTED -> {
            repeatPending = false;
            if (isRepeating && !repeatWatching) {
               repeatWatching = true;
               watchCanResume = canResumeRepeat();
               debug("fireRepeatCraft: nothing left to repeat, watching while the key is held");
            }
         }
         case NOT_READY -> {
            repeatWatching = false;
            if (!repeatPending) {
               repeatPending = true;
               repeatPendingTicks = 0;
               debug("fireRepeatCraft: not ready, waiting");
            }
         }
      }
   }

   /**
    * Whether there is something to repeat again. Must have no side effects: it is checked every tick while
    * the repeat is watching. The repeat resumes when it turns from false to true, so a state that stays true
    * but still cannot be repeated does not retry every tick.
    */
   protected abstract boolean canResumeRepeat();

   protected void onRepeatResume() {
   }

   private void tickWatchingRepeat() {
      if (hasOp()) return;
      boolean can = canResumeRepeat();
      if (can && !watchCanResume) {
         debug("repeat: material is available again, resuming");
         repeatWatching = false;
         onRepeatResume();
         fireRepeatCraft();
         return;
      }
      watchCanResume = can;
   }

   /** Call when the client's view changed in a way that may make a pending repeat ready. */
   protected final void wakeRepeat() {
      if (repeatPending && isRepeating) fireRepeatCraft();
   }

   private void tickPendingRepeat() {
      if (++repeatPendingTicks >= REPEAT_READY_TIMEOUT_TICKS) {
         debug("repeat still not ready after " + REPEAT_READY_TIMEOUT_TICKS + " ticks, giving up");
         repeatPending = false;
         return;
      }
      fireRepeatCraft();
   }

   protected boolean hasOp() {
      return this.op != null;
   }

   public boolean isBusy() {
      return hasOp() || repeatPending;
   }

   protected OneClickOperation getOp() {
      return this.op;
   }

   protected void clearOp() {
      this.op = null;
   }

   protected void setOp(OneClickOperation op) {
      this.op = op;
   }
}
