package com.github.breadmoirai.oneclickcrafting.mixin;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * @since 26.4
 */
@Mixin(RecipeBookComponent.class)
public interface RecipePlacementAccessor {
   @Accessor
   RecipeDisplayId getLastPlacedRecipe();

   @Invoker
   void callTryPlaceRecipe(RecipeCollection collection, RecipeDisplayId recipeDisplayId, boolean shift);
}
