//? if >=1.21.2 {
package com.github.breadmoirai.oneclickcrafting.mixin;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
   @Accessor
   RecipeDisplayId getLastRecipe();

   @Accessor
   RecipeCollection getLastRecipeCollection();
}
//? } else {
/*package com.github.breadmoirai.oneclickcrafting.mixin;

public interface RecipeBookComponentAccessor {}
*///? }