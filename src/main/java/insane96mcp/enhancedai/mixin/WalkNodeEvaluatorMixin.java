package insane96mcp.enhancedai.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import insane96mcp.enhancedai.module.mobs.Pathfinding;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin extends NodeEvaluator {
    @ModifyExpressionValue(method = "getPathTypeFromState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0))
    private static boolean enhancedai$preventWalkingOnOpenTrapdoor(boolean original, @Local BlockState blockstate) {
        if (!Pathfinding.shouldFixWalkingOverOpenTrapdoors()
                || !original)
            return original;
        return !blockstate.getValue(TrapDoorBlock.OPEN);
    }

    @ModifyExpressionValue(method = "getPathTypeWithinMobBB", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/WalkNodeEvaluator;getPathType(Lnet/minecraft/world/level/pathfinder/PathfindingContext;III)Lnet/minecraft/world/level/pathfinder/PathType;", ordinal = 2))
    private PathType enhancedai$allowWalkingOnRails(PathType original) {
        if (!Pathfinding.shouldMobsWalkOnRails()
                || this.mob.getTarget() == null)
            return original;
        return PathType.RAIL;
    }

    /**
     * Vanilla marks pointed dripstone as DAMAGE_CAUTIOUS (malus 0) without checking if it's pathfindable, so mobs try to walk through stalagmites and get stuck.
     * Only the block itself becomes BLOCKED, the position above (and the neighbours) is still DAMAGE_CAUTIOUS so mobs can still jump on top of them.
     */
    @ModifyExpressionValue(method = "getPathTypeStatic(Lnet/minecraft/world/level/pathfinder/PathfindingContext;Lnet/minecraft/core/BlockPos$MutableBlockPos;)Lnet/minecraft/world/level/pathfinder/PathType;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/PathfindingContext;getPathTypeFromState(III)Lnet/minecraft/world/level/pathfinder/PathType;", ordinal = 0))
    private static PathType enhancedai$blockUnpathfindableCautiousBlocks(PathType original, PathfindingContext context, BlockPos.MutableBlockPos pos) {
        if (original != PathType.DAMAGE_CAUTIOUS
                || !Pathfinding.shouldPreventWalkingThroughPointedDripstone())
            return original;
        return context.getBlockState(pos).isPathfindable(PathComputationType.LAND) ? original : PathType.BLOCKED;
    }
}
