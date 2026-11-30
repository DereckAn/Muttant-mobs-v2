package com.alexander.mutantmore.mixin;

import com.alexander.mutantmore.entities.MutantShulker;
import com.alexander.mutantmore.init.EntityTypeInit;
import com.alexander.mutantmore.mutations.MutationType;
import com.alexander.mutantmore.mutations.MutationTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.structures.EndCityPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * End City sentry spots may get a Mutant Shulker instead of a shulker, when the shulker mutation type has
 * "spawnsNaturally" (off by default; a datapack turns it on). The chance is 1 in "naturalSpawnChance".
 */
@Mixin(EndCityPieces.EndCityPiece.class)
public abstract class EndCityPieceMixin {
   @Inject(method = "handleDataMarker", at = @At("HEAD"), cancellable = true)
   private void mutantmore$mutantSentry(String markerId, BlockPos position, ServerLevelAccessor level, RandomSource random, BoundingBox chunkBB, CallbackInfo ci) {
      if (!markerId.startsWith("Sentry") || !chunkBB.isInside(position) || !Level.isInSpawnableBounds(position)) {
         return;
      }

      // a throwaway shulker, only to ask whether this spot meets the shulker mutation's conditions
      Shulker probe = EntityTypes.SHULKER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
      if (probe == null) {
         return;
      }

      probe.setPos(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
      MutationType type = MutationTypes.forMob(probe);
      if (type == null || !type.spawnsNaturally() || random.nextInt(Math.max(1, type.naturalSpawnChance())) != 0) {
         return;
      }

      MutantShulker mutant = EntityTypeInit.MUTANT_SHULKER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
      if (mutant != null) {
         mutant.setPos(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
         mutant.setSpawnedInStructure(true);
         level.addFreshEntity(mutant);
         ci.cancel();
      }
   }
}
