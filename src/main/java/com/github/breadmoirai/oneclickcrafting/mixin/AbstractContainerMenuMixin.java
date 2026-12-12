package com.github.breadmoirai.oneclickcrafting.mixin;

import com.github.breadmoirai.oneclickcrafting.event.OneClickEvents;
import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * The client only learns a slot's content from the server through two entry points: a single slot update
 * ({@code ClientboundContainerSetSlotPacket}, which calls {@code setItem}) and a full container sync
 * ({@code ClientboundContainerSetContentPacket}, which calls {@code initializeContents}).
 */
@Mixin(AbstractContainerMenu.class)
public class AbstractContainerMenuMixin {
   @Inject(method = "setItem(IILnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
   private void oneclick$onSetItem(int slot, int stateId, ItemStack stack, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.player.containerMenu != (Object) this) return;
      OneClickEvents.SLOT_UPDATE.invoker().onSlotUpdate(slot, new OneClickItemStack(stack));
   }

   @Inject(method = "initializeContents", at = @At("TAIL"))
   private void oneclick$onInitializeContents(int stateId, List<ItemStack> items, ItemStack carried, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.player.containerMenu != (Object) this) return;
      OneClickEvents.CONTAINER_RESYNC.invoker().onContainerResync();
   }
}
