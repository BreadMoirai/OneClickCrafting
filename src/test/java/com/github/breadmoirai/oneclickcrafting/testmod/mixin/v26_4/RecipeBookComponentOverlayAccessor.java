//? >=26.4 {
package com.github.breadmoirai.oneclickcrafting.testmod.mixin.v26_4;

import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// MC 26.4 moved the overlay from RecipeBookPage up into RecipeBookComponent.
@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentOverlayAccessor {
   @Accessor
   OverlayRecipeComponent getOverlay();
}
//?}
