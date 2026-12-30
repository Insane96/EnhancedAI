package insane96mcp.enhancedai.module.mobs.targeting;

import insane96mcp.enhancedai.EnhancedAI;
import insane96mcp.enhancedai.ai.EAIHurtByTargetGoal;
import insane96mcp.enhancedai.data.EAIData;
import insane96mcp.enhancedai.module.EAIModules;
import insane96mcp.enhancedai.module.mobs.Spawning;
import insane96mcp.enhancedai.setup.EAIAttributes;
import insane96mcp.enhancedai.setup.NBTUtils;
import insane96mcp.enhancedai.utils.GoalHelper;
import insane96mcp.insanelib.core.ModNBTData;
import insane96mcp.insanelib.core.feature.Feature;
import insane96mcp.insanelib.core.feature.LoadFeature;
import insane96mcp.insanelib.core.feature.Module;
import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.core.feature.config.DifficultyBasedConfig;
import insane96mcp.insanelib.core.feature.config.MinMaxConfig;
import insane96mcp.insanelib.util.MCUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableWitchTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestHealableRaiderTargetGoal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@LoadFeature(module = EAIModules.MOBS, description = "Change how mobs target players. Check the config options below for entity type tags.")
public class Targeting extends Feature {
	public static final TagKey<EntityType<?>> CHANGE_FOLLOW_RANGE = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/targeting/follow_range_override"));
	public static final TagKey<EntityType<?>> BETTER_HURT_BY = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/targeting/better_hurt_by"));
	public static final TagKey<EntityType<?>> BETTER_NEARBY_TARGETING = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/targeting/better_nearby_targeting"));
	public static final TagKey<EntityType<?>> ALLOW_TARGET_SWITCH = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/targeting/allow_target_switch"));
	public static final TagKey<EntityType<?>> APPLY_XRAY = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/targeting/apply_xray"));
	public static final TagKey<EntityType<?>> VISITED_NODES_MULTIPLIER = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/targeting/visited_nodes_multiplier"));
	public static final TagKey<EntityType<?>> ALERT_NEARBY = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/targeting/alert_nearby"));

	@Config(min = 0d, max = 128d, description = "How far away can the mobs see targets. This overrides the vanilla value (16 for most mobs). Setting 'Max' to 0 will leave the follow range as vanilla. Use mods like Mobs Properties Randomness to have more control over the attribute. Only mobs in the entity type tag `enhancedai:mobs/targeting/follow_range_override` will be affected by this override")
	public static MinMaxConfig followRangeOverride = new MinMaxConfig(32, 48);
    @Config(min = 0d, max = 128d, description = "How far away can the mobs see targets even through walls. This only works with 'Better Nearby Targeting' enabled. Setting 'Max' to 0 will make mobs not able to see through walls. Use mods like Mobs Properties Randomness to have more control over the attribute; the attribute name is 'enhancedai:xray_follow_range'. Only mobs in the entity type tag `enhancedai:mobs/targeting/apply_xray` will be affected by this override.")
    public static MinMaxConfig xrayRangeOverride = new MinMaxConfig(4, 12);
    @Config(min = 0d, max = 1d, description = "Chance for a mob the get the xray range override.")
    public static Double xrayRangeOverrideChance = 0.5d;

    @Config
    public static Boolean seeGlowingEntities = true;

	@Config(min = 0, max = 1, description = "Chance for a mob to have to sense the target to keep targeting it. If the mob must sense the target might stop following it if can't sense it (through seeing, xray or glowing)")
	public static Double mustSenseTarget = 0.5d;
	@Config(description = "After how many ticks a mob will forget about the target if can't sense it anymore")
	public static Integer unsensedForgetTick = 300;

	@Config(description = "Mobs will actually switch target when attacked unless it's the same or if the current one it's closer. Only entity types in the entity type tag `enhancedai:mobs/targeting/better_hurt_by` tag will be affected by this. Use the entity type tag `enhancedai:mobs/targeting/allow_target_switch` to allow more entity types to switch targets (e.g. creepers in vanilla can't switch targets).")
	public static Boolean betterHurtByTarget$enable = true;
	@Config(description = "Mobs will prefer to attack players instead of other mobs (Note that 'Prevent infighting' should be disabled).")
	public static Boolean betterHurtByTarget$preferPlayers = false;
	@Config(min = 0d, max = 1d, description = "Chance for a mob to not attack other mobs when hit.")
	public static Double betterHurtByTarget$preventInfighting = 0.9d;

	@Config(min = 0, description = "Mobs in the entity type tag `enhancedai:mobs/targeting/alert_nearby` will alert nearby mobs in this range and target the player.")
	public static Integer alert$range = 32;
	@Config(min = 0, max = 1, description = "If a mob can be alerted.")
	public static Double alert$chanceForMobToBeAbleTo = 0.5d;

	@Config(description = "Mobs NearestAttackableTargetGoal will be replaced with mod's one for better configuration and targeting.")
	public static Boolean betterNearbyTargeting$enable = true;
	@Config(description = "Setting this to true allows overriding target AI only for players.")
	public static Boolean betterNearbyTargeting$playerOnly = false;
	@Config(description = "1 in x chance every other tick for a mob to target a nearby entity. Vanilla is 10. Setting to 0 will make the mob instantly target entities. The higher the more time will take mobs to target entities.")
	public static Integer betterNearbyTargeting$targetChance = 7;
	@Config(min = 0d, max = 1d, description = "Chances for a mob to spawn neutral (so will not attack players until provoked)")
	public static DifficultyBasedConfig betterNearbyTargeting$neutralChances = new DifficultyBasedConfig(0.15d, 0.10d, 0.05d);

	@Config(description = "Mobs will be able to find better and longer paths to the target the higher this value is. The higher the more performance heavy. Only entity types in the tag `enhancedai:mobs/targeting/visited_nodes_multiplier` tag will be affected by this. Vanilla is 1.0")
	public static Double maxVisitedNodesMultiplier = 4d;

	public static ResourceLocation FOLLOW_RANGES_PROCESSED;
	public static ResourceLocation NEUTRAL;
	public static EAIData<Double> MAX_VISITED_NODES_MULTIPLIER;
	public static EAIData<Boolean> HURT_BY_PREFER_PLAYERS;
	public static EAIData<Boolean> HURT_BY_PREVENT_INFIGHTING;
	public static EAIData<Integer> TARGET_CHANCE;
	public static EAIData<Boolean> MUST_SENSE_TARGET;
	public static EAIData<Integer> UNSENSED_FORGET_TICKS;
	public static EAIData<Integer> ALERT_RANGE;
	public static EAIData<Boolean> CAN_BE_ALERTED;

	@Override
	public void init(Module module, boolean enabledByDefault, boolean canBeDisabled) {
		super.init(module, enabledByDefault, canBeDisabled);
		FOLLOW_RANGES_PROCESSED = this.createDataKey("follow_ranges_processed");
		NEUTRAL = this.createDataKey("neutral");
		MAX_VISITED_NODES_MULTIPLIER = EAIData.ofDouble(this.createDataKey("max_visited_nodes_multiplier"),
				(mob, multiplier) -> mob.getNavigation().setMaxVisitedNodesMultiplier(multiplier.floatValue()));
		HURT_BY_PREFER_PLAYERS = EAIData.ofBool(this.createDataKey("hurt_by_prefer_players"));
		HURT_BY_PREVENT_INFIGHTING = EAIData.ofBool(this.createDataKey("hurt_by_prevent_infighting"), (mob, preventInfighting) ->
			GoalHelper.getGoal(mob.targetSelector, EAIHurtByTargetGoal.class).ifPresent(goal -> {
				if (preventInfighting) goal.preventInfighting();
				else goal.allowInfighting();
			})
		);
		TARGET_CHANCE = EAIData.ofInt(this.createDataKey("target_chance"));
		MUST_SENSE_TARGET = EAIData.ofBool(this.createDataKey("must_sense_target"));
		UNSENSED_FORGET_TICKS = EAIData.ofInt(this.createDataKey("unsensed_forget_ticks"));
        ALERT_RANGE = EAIData.ofInt(this.createDataKey("alert_range"));
		CAN_BE_ALERTED = EAIData.ofBool(this.createDataKey("can_be_alerted"));
	}

	public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
		for (EntityType<? extends LivingEntity> entityType : event.getTypes()) {
			if (!event.has(entityType, EAIAttributes.XRAY_FOLLOW_RANGE))
				event.add(entityType, EAIAttributes.XRAY_FOLLOW_RANGE, 0d);
		}
	}

	//High priority as should run before specific mobs
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onEntityJoinLevel(EntityJoinLevelEvent event) {
		if (!this.isEnabled()
                || Spawning.isUnaffectedByFeatures(event.getEntity())
				|| event.getLevel().isClientSide
				|| !(event.getEntity() instanceof Mob mob))
			return;

		processFollowRanges(mob);
		processTargetGoal(mob);
		processHurtByGoal(mob);
		processMaxTargetingNodes(mob);
        ALERT_RANGE.applyIfAbsent(mob, alert$range);
		CAN_BE_ALERTED.applyIfAbsent(mob, mob.getRandom().nextDouble() < alert$chanceForMobToBeAbleTo);
	}

	private void processFollowRanges(Mob mob) {
		if (!ModNBTData.get(mob, FOLLOW_RANGES_PROCESSED, Boolean.class)) {
			//noinspection ConstantConditions
			if (mob.getType().is(CHANGE_FOLLOW_RANGE)
					&& followRangeOverride.max != 0d
					&& mob.getAttribute(Attributes.FOLLOW_RANGE) != null) {
				MCUtils.setAttributeBaseValue(mob, Attributes.FOLLOW_RANGE, followRangeOverride.getIntRandBetween(mob.getRandom()));
			}

			//noinspection ConstantConditions
			if (mob.getType().is(APPLY_XRAY)
					&& mob.getAttribute(EAIAttributes.XRAY_FOLLOW_RANGE) != null
                    && mob.getRandom().nextFloat() < xrayRangeOverrideChance) {
				MCUtils.setAttributeBaseValue(mob, EAIAttributes.XRAY_FOLLOW_RANGE, xrayRangeOverride.getIntRandBetween(mob.getRandom()));
			}
		}
		ModNBTData.put(mob, FOLLOW_RANGES_PROCESSED, true);
	}

	private void processTargetGoal(Mob mob) {
		if (!betterNearbyTargeting$enable
				|| !mob.getType().is(BETTER_NEARBY_TARGETING))
			return;

		List<NearestAttackableTargetGoal<?>> toRemove = new ArrayList<>();
		List<WrappedGoal> toAdd = new ArrayList<>();
		for (WrappedGoal prioritizedGoal : mob.targetSelector.getAvailableGoals()) {
			if (!(prioritizedGoal.getGoal() instanceof NearestAttackableTargetGoal<?> goal)
					|| isGoalBlacklistedFromReplace(goal))
				continue;

			if (goal.targetType != Player.class && betterNearbyTargeting$playerOnly)
				continue;

			toRemove.add(goal);

			boolean neutral = NBTUtils.getBooleanOrPutDefault(mob, NEUTRAL, mob.getRandom().nextDouble() < betterNearbyTargeting$neutralChances.getByDifficulty(mob.level()));
			if (neutral && goal.targetType == Player.class)
				continue;

            EAINearestAttackableTarget<? extends LivingEntity> newTargetGoal = createTargetGoal(mob, goal);

            toAdd.add(new WrappedGoal(prioritizedGoal.getPriority(), newTargetGoal));
		}
		toRemove.forEach(mob.targetSelector::removeGoal);
		toAdd.forEach(wrappedGoal ->
				mob.targetSelector.addGoal(wrappedGoal.getPriority(), wrappedGoal.getGoal()));
		TARGET_CHANCE.applyIfAbsent(mob, betterNearbyTargeting$targetChance);
		MUST_SENSE_TARGET.applyIfAbsent(mob, mob.getRandom().nextFloat() < mustSenseTarget);
		UNSENSED_FORGET_TICKS.applyIfAbsent(mob, unsensedForgetTick);
	}

    private static EAINearestAttackableTarget<? extends LivingEntity> createTargetGoal(Mob mob, NearestAttackableTargetGoal<?> goal) {
        EAINearestAttackableTarget<? extends LivingEntity> newTargetGoal = new EAINearestAttackableTarget<>(mob, goal.targetType, true, goal.targetConditions);;

        if (mob instanceof Spider spider)
            newTargetGoal = new EAISpiderTargetGoal<>(spider, goal.targetType, true, goal.targetConditions);
        else if (mob instanceof Vindicator vindicator && goal instanceof Vindicator.VindicatorJohnnyAttackGoal)
            newTargetGoal = new EAIVindicatorJohnnyTargetGoal(vindicator, true, goal.targetConditions);
        else if (mob instanceof Shulker shulker) {
            if (goal instanceof Shulker.ShulkerNearestAttackGoal)
                newTargetGoal = new EAIShulkerNearestAttackTargetGoal<>(shulker, goal.targetType, true, goal.targetConditions);
            else if (goal instanceof Shulker.ShulkerDefenseAttackGoal)
                newTargetGoal = new EAIShulkerNearestDefenseTargetGoal<>(shulker, goal.targetType, true, goal.targetConditions);
        }
        else if (mob instanceof PolarBear polarBear && goal instanceof PolarBear.PolarBearAttackPlayersGoal)
            newTargetGoal = new EAIPolarBearAttackPlayersGoal(polarBear, true, goal.targetConditions);
        else if (mob instanceof Bee bee && goal instanceof Bee.BeeBecomeAngryTargetGoal)
            newTargetGoal = new EAIBeeBecomeAngryTargetGoal(bee, true, goal.targetConditions);
        else if (mob instanceof Fox fox && goal instanceof Fox.DefendTrustedTargetGoal)
            newTargetGoal = new EAIFoxDefendTrustedTargetGoal(fox, false, goal.targetConditions);
        else if (mob instanceof Raider raider) {
            if (goal instanceof NearestHealableRaiderTargetGoal<?> healGoal)
                newTargetGoal = new EAINearestHealableRaiderTargetGoal<>(raider, goal.targetType, true, goal.targetConditions, healGoal);
            else if (goal instanceof NearestAttackableWitchTargetGoal<?> witchGoal)
                newTargetGoal = new EAINearestAttackableWitchTargetGoal<>(raider, goal.targetType, true, goal.targetConditions, witchGoal);
        }

        return newTargetGoal;
    }

	/**
	 * Only plain NearestAttackableTargetGoal and the subclasses handled in createTargetGoal are replaced, as other subclasses have custom logic that would be lost
	 */
	private static boolean isGoalBlacklistedFromReplace(NearestAttackableTargetGoal<?> goal) {
		return goal.getClass() != NearestAttackableTargetGoal.class
				&& !(goal instanceof Spider.SpiderTargetGoal<?>)
				&& !(goal instanceof Vindicator.VindicatorJohnnyAttackGoal)
				&& !(goal instanceof Shulker.ShulkerNearestAttackGoal)
				&& !(goal instanceof Shulker.ShulkerDefenseAttackGoal)
				&& !(goal instanceof PolarBear.PolarBearAttackPlayersGoal)
				&& !(goal instanceof Bee.BeeBecomeAngryTargetGoal)
				&& !(goal instanceof Fox.DefendTrustedTargetGoal)
				&& !(goal instanceof NearestHealableRaiderTargetGoal<?>)
				&& !(goal instanceof NearestAttackableWitchTargetGoal<?>);
	}

    private void processHurtByGoal(Mob mob) {
		if (!betterHurtByTarget$enable
				|| !mob.getType().is(BETTER_HURT_BY))
			return;

		//Mobs allowed to switch target get the hurt by goal at the highest priority, so it takes over the other target goals (e.g. creepers have the player target goal before the hurt by one)
		boolean allowTargetSwitch = mob.getType().is(ALLOW_TARGET_SWITCH);
		List<HurtByTargetGoal> toRemove = new ArrayList<>();
		List<WrappedGoal> toAdd = new ArrayList<>();
		for (WrappedGoal prioritizedGoal : mob.targetSelector.getAvailableGoals()) {
			if (!(prioritizedGoal.getGoal() instanceof HurtByTargetGoal goal))
				continue;
			toRemove.add(goal);

			List<Class<?>> toIgnoreDamage = new ArrayList<>(Arrays.asList(goal.toIgnoreDamage));
			EAIHurtByTargetGoal newGoal = new EAIHurtByTargetGoal(mob, toIgnoreDamage.toArray(Class[]::new));
			if (goal.toIgnoreAlert != null)
				newGoal.setAlertOthers(goal.toIgnoreAlert);
			toAdd.add(new WrappedGoal(allowTargetSwitch ? 0 : prioritizedGoal.getPriority(), newGoal));
		}

		toAdd.forEach(wrappedGoal -> mob.targetSelector.addGoal(wrappedGoal.getPriority(), wrappedGoal.getGoal()));
		if (!toRemove.isEmpty())
			toRemove.forEach(mob.targetSelector::removeGoal);
		//If I can't find a hurt by goal, add one to mobs that are now allowed switch target (unless already added, as the same mob can join the level again)
		else if (allowTargetSwitch && GoalHelper.getGoal(mob.targetSelector, EAIHurtByTargetGoal.class).isEmpty()) {
			EAIHurtByTargetGoal newGoal = new EAIHurtByTargetGoal(mob);
			mob.targetSelector.addGoal(0, newGoal);
		}

		HURT_BY_PREFER_PLAYERS.applyIfAbsent(mob, betterHurtByTarget$preferPlayers);
		HURT_BY_PREVENT_INFIGHTING.applyIfAbsent(mob, mob.getRandom().nextFloat() < betterHurtByTarget$preventInfighting);
	}

	private void processMaxTargetingNodes(Mob mob) {
		if (!mob.getType().is(VISITED_NODES_MULTIPLIER))
			return;
		MAX_VISITED_NODES_MULTIPLIER.applyIfAbsent(mob, maxVisitedNodesMultiplier);
	}

    @SubscribeEvent
    public void onEntityHurt(LivingDamageEvent.Post event) {
        if (!this.isEnabled()
                || alert$range <= 0
                || !(event.getEntity() instanceof Mob mob)
                || !mob.getType().is(ALERT_NEARBY)
                || !(event.getSource().getEntity() instanceof ServerPlayer attacker)
                || !attacker.gameMode.isSurvival())
            return;

        event.getEntity().level()
                .getEntities(mob, mob.getBoundingBox().inflate(ALERT_RANGE.get(mob)), entity -> entity.getType() == mob.getType())
                .forEach(entity -> {
                    if (!(entity instanceof Mob nearbyMob)
							|| !CAN_BE_ALERTED.get(nearbyMob))
                        return;
                    //Don't switch target if the current one is closer
                    if (nearbyMob.getTarget() != null && nearbyMob.distanceToSqr(nearbyMob.getTarget()) <= nearbyMob.distanceToSqr(attacker))
                        return;
                    nearbyMob.setTarget(attacker);
                });
    }
}
