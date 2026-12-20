package insane96mcp.enhancedai.module.creeper.swell;

import insane96mcp.enhancedai.EnhancedAI;
import insane96mcp.enhancedai.data.EAIData;
import insane96mcp.enhancedai.data.EAIDataEnum;
import insane96mcp.enhancedai.integration.ExplosionTweaksIntegration;
import insane96mcp.enhancedai.mixin.accessors.CreeperAccessor;
import insane96mcp.enhancedai.module.EAIModules;
import insane96mcp.enhancedai.module.mobs.Spawning;
import insane96mcp.enhancedai.setup.EAISounds;
import insane96mcp.enhancedai.utils.GoalHelper;
import insane96mcp.insanelib.core.ModNBTData;
import insane96mcp.insanelib.core.feature.Feature;
import insane96mcp.insanelib.core.feature.LoadFeature;
import insane96mcp.insanelib.core.feature.Module;
import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.module.base.NbtTags;
import insane96mcp.insanelib.util.MCUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;
import java.util.function.Supplier;

@LoadFeature(module = EAIModules.CREEPER, description = "Various changes to Creepers exploding. Ignoring Walls, Walking Fuse and smarter exploding based off explosion size. Only creepers in the enhancedai:creeper/change_swell entity type tag are affected by this feature.")
public class CreeperSwell extends Feature {
	public static final TagKey<EntityType<?>> CHANGE_CREEPER_SWELL = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("creeper/change_swell"));

	private static ResourceLocation BLOW_UP_ON_DEATH_GUARD;
	private static ResourceLocation ANGRY_APPLIED;

	private static final int VANILLA_UNSEEN_MEMORY_TICKS = 60;
	private static final int BREACH_UNSEEN_MEMORY_TICKS = 300;

	@Config(min = 0d, max = 1d, description = "Percentage chance for a Creeper to keep walking while exploding. This is overwritten if the creeper has the beta property.")
	public static Double walkingFuse$chance = 0.1d;
	@Config(min = -1d, max = 64d, description = "Speed modifier when a walking fuse creeper is swelling.")
	public static Double walkingFuse$speedModifier = -0.5d;
	@Config(min = 0d, max = 1d, description = "Percentage chance for a Creeper to ignore walls while targeting a player. This means that a creeper will be able to explode if it's in the correct range from a player even if there's a wall between.")
	public static Double ignoreWallsChance = 0.65d;
	@Config(min = 0d, max = 1d, description = "Breaching creepers will try to open a hole in the wall to let mobs in. Without Mobs > Targeting, creepers must see the target first and breaching range is limited by their follow range (16 in vanilla).")
	public static Double breach$chance = 0.075d;
	@Config(min = 0, description = "How far away (horizontally) from the target breaching creepers can breach.")
	public static Integer breach$horizontalRange = 24;
	@Config(min = 0d, max = 1d, description = "Creepers with beta strafing will walk around the target, like the in pre-1.2. This takes precedence over walking fuse.")
	public static Double betaStrafe$chance = 0.35d;

	//Angry
	@Config(min = 0d, max = 1d, description = "Chance for a creeper to spawn angry")
	public static Double angry$chance = 0.03d;
	@Config(description = "If true, Angry Creeper emits particles")
	public static Boolean angry$particles = true;
	@Config(description = "The special sound effect that the Angry Creeper plays")
	public static FuseExplodeSounds angry$sounds = FuseExplodeSounds.CENA;
	@Config(description = "If true, Angry Creeper will have a name")
	public static Boolean angry$name = true;
	@Config(description = "When ignited, Angry Creeper will not stop swelling")
	public static Boolean angry$forceExplosion = false;
	@Config(description = "Makes angry creepers blow up on death like when they were added back in 0.30")
	public static Boolean angry$explodeOnDeath = true;
	@Config(description = "If true, Angry Creeper explosion will generate fire")
	public static Boolean angry$fire = false;
	@Config(min = 0d, max = 12d, description = "Explosion power of Angry Creeper")
	public static Double angry$explosionPower = 4d;
	@Config(min = 0d, max = 64d, description = "Multiplier for the items dropped by the Angry Creeper's loot table. Decimal parts are a chance for one more item")
	public static Double angry$dropsMultiplier = 4d;
	@Config(description = "Makes creepers blow up on death like when they were added back in 0.30")
	public static BlowUpOnDeath blowUpOnDeath = BlowUpOnDeath.NO;
	@Config(description = "If Explosion Tweaks is installed, Angry creeper will deal more knockback and break more blocks, breaching creepers will break more blocks")
	public static Boolean explosionTweaksIntegration = true;

    public static EAIData<Boolean> WALKING_FUSE;
    public static EAIData<Double> WALKING_FUSE_SPEED_MODIFIER;
    public static EAIData<Boolean> IGNORE_WALLS;
    public static EAIData<Boolean> BREACH;
    public static EAIData<Double> BREACH_HORIZONTAL_RANGE;
    public static EAIData<Boolean> BETA_STRAFE;
    public static EAIData<Boolean> BETA_LEFT_STRAFE;
    public static EAIDataEnum<BlowUpOnDeath> BLOW_UP_ON_DEATH;
    public static EAIData<Boolean> FORCE_EXPLODE;
    public static EAIData<Boolean> ANGRY;
    public static EAIData<String> EXPLOSION_SOUND;

	public void init(Module module, boolean enabledByDefault, boolean canBeDisabled) {
		super.init(module, enabledByDefault, canBeDisabled);
		WALKING_FUSE = EAIData.ofBool(this.createDataKey("walking_fuse"), (mob, walkingFuse) -> {
			GoalHelper.getGoal(mob.goalSelector, EAICreeperSwellGoal.class).ifPresent(eaCreeperSwellGoal -> eaCreeperSwellGoal.setWalkingFuse(walkingFuse));
		});
		WALKING_FUSE_SPEED_MODIFIER = EAIData.ofDouble(this.createDataKey("walking_fuse_speed_modifier"));
		IGNORE_WALLS = EAIData.ofBool(this.createDataKey("ignore_walls"));
		BREACH = EAIData.ofBool(this.createDataKey("breach"), (mob, breach) -> {
			//Vanilla target goal forgets targets not seen for 3 seconds, too few for breaching. Targeting's goal replaces it and doesn't need to see the target
			for (WrappedGoal wrappedGoal : mob.targetSelector.getAvailableGoals()) {
				if (wrappedGoal.getGoal() instanceof NearestAttackableTargetGoal<?> goal)
					goal.setUnseenMemoryTicks(breach ? BREACH_UNSEEN_MEMORY_TICKS : VANILLA_UNSEEN_MEMORY_TICKS);
			}
		});
		BREACH_HORIZONTAL_RANGE = EAIData.ofDouble(this.createDataKey("breach_horizontal_range"));
		BETA_STRAFE = EAIData.ofBool(this.createDataKey("beta_strafe"), (mob, beta) -> {
			GoalHelper.getGoal(mob.goalSelector, EAICreeperSwellGoal.class).ifPresent(eaCreeperSwellGoal -> eaCreeperSwellGoal.setBetaStrafe(beta));
		});
		BETA_LEFT_STRAFE = EAIData.ofBool(this.createDataKey("beta_left_strafe"));
		BLOW_UP_ON_DEATH = EAIDataEnum.of(this.createDataKey("blow_up_on_death"), BlowUpOnDeath.class);
		FORCE_EXPLODE = EAIData.ofBool(this.createDataKey("force_explode"));
		ANGRY = EAIData.ofBool(this.createDataKey("angry"), (mob, angry) -> {
			if (!(mob instanceof Creeper creeper))
				return;
			if (angry == ModNBTData.get(creeper, ANGRY_APPLIED, Boolean.class))
				return;
			ModNBTData.put(creeper, ANGRY_APPLIED, angry);
			CompoundTag compoundNBT = new CompoundTag();
			creeper.addAdditionalSaveData(compoundNBT);
			if (angry) {
				compoundNBT.putShort("Fuse", (short) 36);
				compoundNBT.putByte("ExplosionRadius", angry$explosionPower.byteValue());
				if (angry$name)
					creeper.setCustomName(Component.literal("Angry Creeper"));
				else
					creeper.setCustomName(null);
				NbtTags.setExplosionCausesFire(angry$fire, creeper);
				NbtTags.setDropsMultiplier(angry$dropsMultiplier, creeper);
				if (explosionTweaksIntegration) {
					ExplosionTweaksIntegration.setKnockbackMultiplier(creeper, 2f);
					ExplosionTweaksIntegration.setRayStrengthMultiplier(creeper, 0.01f);
				}
				if (angry$forceExplosion)
					FORCE_EXPLODE.apply(creeper, true);
				EXPLOSION_SOUND.apply(creeper, angry$sounds.name);
				MCUtils.applyModifier(creeper, Attributes.KNOCKBACK_RESISTANCE, EnhancedAI.id("angry_creeper_knockback_resistance"), 0.5d, AttributeModifier.Operation.ADD_VALUE);
			}
			else {
				compoundNBT.putShort("Fuse", (short) 30);
				compoundNBT.putByte("ExplosionRadius", (byte) 3);
				if (angry$name)
					creeper.setCustomName(null);
				if (angry$fire)
					NbtTags.setExplosionCausesFire(false, creeper);
				NbtTags.setDropsMultiplier(1d, creeper);
				if (explosionTweaksIntegration) {
					ExplosionTweaksIntegration.resetKnockbackMultiplier(creeper);
					ExplosionTweaksIntegration.resetRayStrengthMultiplier(creeper);
				}
				if (angry$forceExplosion)
					FORCE_EXPLODE.apply(creeper, false);
				EXPLOSION_SOUND.apply(creeper, FuseExplodeSounds.NONE.name);
			}
			creeper.readAdditionalSaveData(compoundNBT);
		});
		EXPLOSION_SOUND = EAIData.ofString(this.createDataKey("explosion_sound"));

		BLOW_UP_ON_DEATH_GUARD = this.createDataKey("blow_up_on_death_guard");
		ANGRY_APPLIED = this.createDataKey("angry_applied");
	}

	@SubscribeEvent
	public void explosionStartEvent(ExplosionEvent.Detonate event) {
		if (!this.isEnabled())
			return;

		Explosion e = event.getExplosion();

		if (!(e.getDirectSourceEntity() instanceof LivingEntity living))
			return;

		FuseExplodeSounds fuseExplodeSounds = FuseExplodeSounds.get(living);
		if (fuseExplodeSounds != FuseExplodeSounds.NONE)
            //noinspection DataFlowIssue
            living.playSound(fuseExplodeSounds.explode.get(), 4.0f, 1f);
	}

	//Low priority so other mods can set persistent data
	@SubscribeEvent
	public void eventEntityJoinWorld(EntityJoinLevelEvent event) {
		if (!this.isEnabled()
                || Spawning.isUnaffectedByFeatures(event.getEntity())
				|| event.getLevel().isClientSide
				|| !(event.getEntity() instanceof Creeper creeper)
				|| !creeper.getType().is(CHANGE_CREEPER_SWELL))
			return;

		if (!creeper.goalSelector.getAvailableGoals().removeIf(wrappedGoal -> wrappedGoal.getGoal() instanceof SwellGoal))
			return;

		EAICreeperSwellGoal swellGoal = new EAICreeperSwellGoal(creeper);
		creeper.goalSelector.addGoal(2, swellGoal);
		WALKING_FUSE.applyIfAbsent(creeper, creeper.getRandom().nextDouble() < walkingFuse$chance);
		WALKING_FUSE_SPEED_MODIFIER.applyIfAbsent(creeper, walkingFuse$speedModifier);
		IGNORE_WALLS.applyIfAbsent(creeper, creeper.getRandom().nextDouble() < ignoreWallsChance);
		BREACH.applyIfAbsent(creeper, creeper.getRandom().nextDouble() < breach$chance);
		BREACH_HORIZONTAL_RANGE.applyIfAbsent(creeper, breach$horizontalRange.doubleValue());
		BETA_LEFT_STRAFE.applyIfAbsent(creeper, creeper.getRandom().nextBoolean());
		BETA_STRAFE.applyIfAbsent(creeper, creeper.getRandom().nextDouble() < betaStrafe$chance);
		ANGRY.applyIfAbsent(creeper, creeper.getRandom().nextDouble() < angry$chance);
		BLOW_UP_ON_DEATH.applyIfAbsent(creeper, blowUpOnDeath);
	}

	@SubscribeEvent
	public void onCreeperRemoved(EntityLeaveLevelEvent event) {
		if (!this.isEnabled()
				|| !(event.getEntity() instanceof Creeper creeper)
				|| !creeper.isDeadOrDying()
				//Only when the death animation ends. The event also fires when the Creeper's chunk unloads, and exploding there loads chunks while the server is unloading them
				|| creeper.getRemovalReason() != Entity.RemovalReason.KILLED
				|| creeper.level().isClientSide
				|| ModNBTData.get(creeper, BLOW_UP_ON_DEATH_GUARD, Boolean.class))
			return;

		BlowUpOnDeath mode = BLOW_UP_ON_DEATH.get(creeper);
		boolean shouldExplode = mode == BlowUpOnDeath.YES
				|| (mode == BlowUpOnDeath.CHARGED_ONLY && creeper.isPowered())
				|| (ANGRY.get(creeper) && angry$explodeOnDeath);
		if (!shouldExplode)
			return;
		//Prevent stack overflow since Creeper#explode calls #remove
		ModNBTData.put(creeper, BLOW_UP_ON_DEATH_GUARD, true);
		((CreeperAccessor) creeper).invokeExplodeCreeper();
	}

	@SubscribeEvent
	public void onCreeperTick(EntityTickEvent.Pre event) {
		if (!this.isEnabled()
				|| !(event.getEntity() instanceof Creeper creeper)
				|| creeper.level().isClientSide)
			return;

		onCenaCreeperTick(creeper);
	}

	public void onCenaCreeperTick(Creeper creeper) {
		if (creeper.tickCount % 40 != 5
				|| !angry$particles)
			return;
		ServerLevel serverLevel = (ServerLevel) creeper.level();
		if (ANGRY.get(creeper)) {
			for (int j = 0; j < serverLevel.players().size(); ++j) {
				ServerPlayer serverplayer = serverLevel.players().get(j);
				BlockPos blockpos = serverplayer.blockPosition();
				if (!blockpos.closerToCenterThan(new Vec3(creeper.getX(), creeper.getY() + 0.5d, creeper.getZ()), 16))
					continue;
				serverLevel.sendParticles(serverplayer, ParticleTypes.ANGRY_VILLAGER, false, creeper.getX(), creeper.getY() + 1.1d, creeper.getZ(), 1, 0.15, 0.15, 0.15, 0);
			}
		}
	}

	public enum FuseExplodeSounds {
		NONE("none", null, null),
		CENA("cena", EAISounds.CREEPER_CENA_FUSE, EAISounds.CREEPER_CENA_EXPLODE),
		WTF_BOOM("wtf_boom", EAISounds.WTF_BOOM_FUSE, EAISounds.WTF_BOOM_EXPLODE),
		OLD("old", () -> SoundEvents.CREEPER_PRIMED, EAISounds.OLD_EXPLODE);

		public final String name;
		@Nullable
		public final Supplier<SoundEvent> fuse;
		@Nullable
		public final Supplier<SoundEvent> explode;

		FuseExplodeSounds(String name, @Nullable Supplier<SoundEvent> fuse, @Nullable Supplier<SoundEvent> explode) {
			this.name = name;
			this.fuse = fuse;
			this.explode = explode;
		}

		public static FuseExplodeSounds get(LivingEntity living) {
			String sound = CreeperSwell.EXPLOSION_SOUND.get(living);
			if (sound.isEmpty())
				return NONE;
			for (FuseExplodeSounds fuseExplodeSounds : values()) {
				if (fuseExplodeSounds.name.equals(sound))
					return fuseExplodeSounds;
			}
			return NONE;
		}
	}

	public enum BlowUpOnDeath {
		NO,
		CHARGED_ONLY,
		YES
	}
}
