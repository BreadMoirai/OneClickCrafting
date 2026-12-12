package com.github.breadmoirai.oneclickcrafting.client;

import com.github.breadmoirai.oneclickcrafting.input.screenkeys.v21_9.ScreenKeys;
import com.github.breadmoirai.oneclickcrafting.operation.OneClickOperation;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.Predicate;

import static com.github.breadmoirai.oneclickcrafting.client.OneClickCraftingMod.debug;

public abstract class OneClickHandler {
   /** Give up on a repeat that is still not ready after this many ticks (cf. the crafting handler's resync timeout). */
   private static final int REPEAT_READY_TIMEOUT_TICKS = 40;

   /** What {@link #tryRepeat()} did. */
   protected enum RepeatAttempt {
      /** A craft was started. */
      FIRED,
      /** Nothing was sent: the client does not yet see what it needs. Try again when it changes. */
      NOT_READY,
      /** There is nothing left to repeat. */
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

   /**
    * Hooks this handler into every screen {@code accepts} says it works on: it ticks with the screen, the repeat
    * key reaches it, and it is told when the screen closes.
    */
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

   /** Runs every tick the handler's screen is open. */
   protected abstract void onScreenTick();

   /** The handler's screen was closed: drop whatever was in progress. */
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
    * Starts repeating when the repeat key goes down. If a craft is still waiting on the server, it is not
    * interrupted: marking the handler as repeating is enough for {@link #onCraftComplete()} to continue.
    */
   protected void onRepeatKeyPressed() {
      if (isRepeating) return;
      isRepeating = true;
      if (!hasOp()) fireRepeatCraft();
   }

   /**
    * Called immediately after a craft cycle completes. If the repeat key is held and the
    * initial delay has elapsed, fires the next craft without waiting for the next tick.
    * Otherwise, resets state so {@link #tick()} can fire it once the delay elapses.
    */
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

   /**
    * Attempts one repeat craft using the last-selected recipe. Must not send anything unless it returns
    * {@link RepeatAttempt#FIRED}. Implemented by each handler.
    */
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

   /** Called just before a repeat resumes after running out; a handler can set up what it needs here. */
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

   /** Whether a craft is still in flight (waiting on the server or on the client to catch up). */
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
