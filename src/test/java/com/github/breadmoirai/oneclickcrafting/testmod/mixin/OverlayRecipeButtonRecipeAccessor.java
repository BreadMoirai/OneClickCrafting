package com.github.breadmoirai.oneclickcrafting.testmod.mixin;

import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * @since 26.1
 */
@Mixin(targets = "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$OverlayRecipeButton")
public interface OverlayRecipeButtonRecipeAccessor {
   @Accessor
   RecipeDisplayId getRecipe();
}
