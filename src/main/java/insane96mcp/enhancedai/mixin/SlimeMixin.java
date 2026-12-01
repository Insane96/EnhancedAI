package insane96mcp.enhancedai.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import insane96mcp.enhancedai.module.slime.SlimeAttackFix;
import insane96mcp.enhancedai.module.slime.SlimeJumpDelay;
import insane96mcp.enhancedai.module.slime.SlimeSize;
import insane96mcp.insanelib.core.feature.Feature;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Slime.class)
public abstract class SlimeMixin extends Mob {

    @Shadow public abstract EntityType<? extends Slime> getType();

    @Shadow
    protected abstract boolean isDealsDamage();

    @Shadow
    protected abstract void dealDamage(LivingEntity pLivingEntity);

    @Shadow
    private boolean wasOnGround;

    protected SlimeMixin(EntityType<? extends Mob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @ModifyArg(method = "finalizeSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Slime;setSize(IZ)V", ordinal = 0))
    public int onFinalizeSpawnSetSize(int size) {
        if (!SlimeSize.shouldOverrideSpawnSize((Slime) (Object) this)
                || !this.getType().is(SlimeSize.AFFECTED_ENTITY_TYPES))
            return size;

        return 1 + this.getRandom().nextInt(SlimeSize.maxSpawnSize);
    }

    @ModifyReturnValue(method = "getJumpDelay", at = @At("RETURN"))
    public int onJumpDelay(int original) {
        if (!Feature.isEnabled(SlimeJumpDelay.class)
                || !this.getType().is(SlimeJumpDelay.AFFECTED_ENTITY_TYPES)
                || !SlimeJumpDelay.JUMP_DELAY_MIN.has(this)
                || !SlimeJumpDelay.JUMP_DELAY_MAX.has(this))
            return original;

        return Mth.nextInt(this.random, SlimeJumpDelay.JUMP_DELAY_MIN.get(this), SlimeJumpDelay.JUMP_DELAY_MAX.get(this));
    }

    @WrapWithCondition(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Slime;dealDamage(Lnet/minecraft/world/entity/LivingEntity;)V"))
    public boolean onPlayerTouchDealDamage(Slime instance, LivingEntity livingEntity) {
        return !Feature.isEnabled(SlimeAttackFix.class);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;tick()V"))
    public void onTick(Slime instance, Operation<Void> original) {
        original.call(instance);
        if (!Feature.isEnabled(SlimeAttackFix.class)
                || this.getTarget() == null
                || !this.isWithinMeleeAttackRange(this.getTarget())
                || !this.isDealsDamage()
                || this.onGround() == this.wasOnGround)
            return;

        this.dealDamage(this.getTarget());
    }
}
