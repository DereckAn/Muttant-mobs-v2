package com.alexander.mutantmore.network;

import com.alexander.mutantmore.entities.Rodling;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Client → server: switch the open Rodling Checker to another of your Rodlings (was RodlingCheckerSwapRodlingPacket). Reopens the menu on it. */
public record OpenRodlingCheckerPayload(int rodlingId) implements CustomPacketPayload {
   public static final Type<OpenRodlingCheckerPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("mutantmore", "open_rodling_checker"));
   public static final StreamCodec<RegistryFriendlyByteBuf, OpenRodlingCheckerPayload> CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, OpenRodlingCheckerPayload::rodlingId, OpenRodlingCheckerPayload::new
   );

   public void apply(ServerPlayer player) {
      if (player.level().getEntity(this.rodlingId) instanceof Rodling rodling && rodling.isAlive() && rodling.isOwnedBy(player) && rodling.distanceTo(player) <= 24.0F) {
         rodling.openCustomInventoryScreen(player);
      }
   }

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
