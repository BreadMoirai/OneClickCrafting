package com.github.breadmoirai.oneclickcrafting.event;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public interface OneClickEvents {
   Event<RecipeClick> RECIPE_CLICK = EventFactory.createArrayBacked(RecipeClick.class,
      (listeners) -> (recipeId, button) -> {
         for (RecipeClick listener : listeners) {
            listener.onRecipeClick(recipeId, button);
         }
      });
   Event<ResultSlotUpdate> RESULT_SLOT_UPDATE = EventFactory.createArrayBacked(ResultSlotUpdate.class,
      (listeners) -> (stack) -> {
         for (ResultSlotUpdate listener : listeners) {
            listener.onResultSlotUpdate(stack);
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
      void onRecipeClick(int recipeId, int button);
   }

   interface ResultSlotUpdate {
      void onResultSlotUpdate(OneClickItemStack stack);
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
