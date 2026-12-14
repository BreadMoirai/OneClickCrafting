package com.github.breadmoirai.oneclickcrafting.inventory;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;

/**
 * @since 26.1
 */
public final class ContainerClicks {
   private ContainerClicks() {
   }

   public static void click(MultiPlayerGameMode gameMode, AbstractContainerMenu menu, int slot, int button, OneClickInventoryAction action, Player player) {
      gameMode.handleContainerInput(menu.containerId, slot, button, ContainerInput.valueOf(action.name()), player);
   }
}
