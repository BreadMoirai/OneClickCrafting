package com.github.breadmoirai.oneclickcrafting.mixin;

import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Only a full container sync from the server ({@code ClientboundContainerSetContentPacket}) calls
 * {@code initializeContents} on the client.
 */
@Mixin(AbstractContainerMenu.class)
public class AbstractContainerMenuMixin {
   @Inject(method = "initializeContents", at = @At("TAIL"))
   private void oneclick$onInitializeContents(int stateId, List<ItemStack> items, ItemStack carried, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.player.containerMenu != (Object) this) return;
      OneClickEvents.CONTAINER_RESYNC.invoker().onContainerResync();
   }
}
