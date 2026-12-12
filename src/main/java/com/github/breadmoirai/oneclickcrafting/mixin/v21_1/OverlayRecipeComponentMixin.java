//? 1.21.1 {
/*package com.github.breadmoirai.oneclickcrafting.mixin.v21_1;

import com.github.breadmoirai.oneclickcrafting.client.OneClickHooks;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OverlayRecipeComponent.class)
public abstract class OverlayRecipeComponentMixin {

   @Shadow
   private RecipeHolder<?> lastRecipeClicked;

   @Unique
   private int oneclick$originalButton;

   @ModifyVariable(method = "mouseClicked(DDI)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private int overrideLeftClickCondition(int button) {
      this.oneclick$originalButton = button;
      return OneClickHooks.asVanillaButton(button);
   }

   @Inject(method = "mouseClicked(DDI)Z", at = @At(value = "RETURN", ordinal = 1))
   private void mouseClickedLeft(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
      if (this.lastRecipeClicked == null) return;
      OneClickHooks.recipeClicked(this.lastRecipeClicked, this.oneclick$originalButton);
   }
}
*///? }
