//? >=26.1 {
package com.github.breadmoirai.oneclickcrafting.testmod.mixin.v26_1;

import com.github.breadmoirai.oneclickcrafting.testmod.OutgoingPackets;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Routes the packets the client sends through {@link OutgoingPackets}, so tests against a dedicated server
 * can add a real round trip and count what the client sent.
 */
@Mixin(Connection.class)
public abstract class OutgoingPacketsMixin {
   @Shadow @Final private PacketFlow receiving;

   @Shadow public abstract void send(Packet<?> packet, ChannelFutureListener listener, boolean flush);

   @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
      at = @At("HEAD"), cancellable = true)
   private void delaySend(Packet<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
      if (receiving != PacketFlow.CLIENTBOUND) return;
      if (OutgoingPackets.delay(() -> send(packet, listener, flush))) {
         ci.cancel();
         return;
      }
      if (packet instanceof ServerboundPlaceRecipePacket) OutgoingPackets.countRecipePlacement();
   }
}
//?}
