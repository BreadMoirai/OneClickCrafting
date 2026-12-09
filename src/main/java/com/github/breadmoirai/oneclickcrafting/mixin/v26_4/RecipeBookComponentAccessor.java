//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.mixin.v26_4;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
   @Accessor
   RecipeDisplayId getLastRecipe();

   @Accessor
   RecipeCollection getLastRecipeCollection();

   @Accessor
   RecipeDisplayId getLastPlacedRecipe();

   // MC 26.4: tryPlaceRecipe no longer returns a boolean.
   @Invoker
   void callTryPlaceRecipe(RecipeCollection collection, RecipeDisplayId recipeDisplayId, boolean shift);
}
//?}
