package com.github.breadmoirai.oneclickcrafting.event;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import com.github.breadmoirai.oneclickcrafting.recipebook.OneClickRecipe;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public interface OneClickEvents {
   Event<RecipeClick> RECIPE_CLICK = EventFactory.createArrayBacked(RecipeClick.class,
      (listeners) -> (recipe, button) -> {
         for (RecipeClick listener : listeners) {
            listener.onRecipeClick(recipe, button);
         }
      });
   Event<SlotUpdate> SLOT_UPDATE = EventFactory.createArrayBacked(SlotUpdate.class,
      (listeners) -> (slot, stack) -> {
         for (SlotUpdate listener : listeners) {
            listener.onSlotUpdate(slot, stack);
         }
      });
   Event<ContainerResync> CONTAINER_RESYNC = EventFactory.createArrayBacked(ContainerResync.class,
      (listeners) -> () -> {
         for (ContainerResync listener : listeners) {
            listener.onContainerResync();
         }
      });
   Event<StonecutterClick> STONECUTTER_CLICK = EventFactory.createArrayBacked(StonecutterClick.class,
      (listeners) -> (selectedRecipe, button) -> {
         for (StonecutterClick listener : listeners) {
            listener.onStonecutterClick(selectedRecipe, button);
         }
      });

   interface RecipeClick {
      void onRecipeClick(OneClickRecipe recipe, int button);
   }

   /**
    * The server set a slot of the open container. Fired after the client applied it, so the menu already reflects
    * the new stack. {@code slot} is the menu slot index; the receiver decides which slots it cares about.
    */
   interface SlotUpdate {
      void onSlotUpdate(int slot, OneClickItemStack stack);
   }

   /**
    * The server replaced the contents of the open container in one full sync.
    */
   interface ContainerResync {
      void onContainerResync();
   }

   interface StonecutterClick {
      void onStonecutterClick(int selectedRecipe, int button);
   }
}
