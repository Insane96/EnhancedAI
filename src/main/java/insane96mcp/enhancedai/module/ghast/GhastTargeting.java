package insane96mcp.enhancedai.module.ghast;

import insane96mcp.enhancedai.EnhancedAI;
import insane96mcp.enhancedai.data.EAIData;
import insane96mcp.enhancedai.module.EAIModules;
import insane96mcp.enhancedai.module.mobs.Spawning;
import insane96mcp.enhancedai.module.mobs.targeting.EAINearestAttackableTarget;
import insane96mcp.insanelib.core.feature.Feature;
import insane96mcp.insanelib.core.feature.LoadFeature;
import insane96mcp.insanelib.core.feature.Module;
import insane96mcp.insanelib.core.feature.config.Config;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.function.Predicate;

@LoadFeature(module = EAIModules.GHAST, description = "Lets ghasts target players at a different height. Only ghasts in enhancedai:ghast/change_targeting entity type tag are affected by this feature.")
public class GhastTargeting extends Feature {
    public static final TagKey<EntityType<?>> CHANGE_GHAST_TARGETING = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("ghast/change_targeting"));

    @Config(min = 0d, max = 512d, description = "How many blocks above or below them can ghasts find players. The follow range still applies. Vanilla is 4")
    public static Double verticalRange = 32d;

    public static EAIData<Double> VERTICAL_RANGE;

    public void init(Module module, boolean enabledByDefault, boolean canBeDisabled) {
        super.init(module, enabledByDefault, canBeDisabled);
        VERTICAL_RANGE = EAIData.ofDouble(this.createDataKey("vertical_range"));
    }

    //Runs after Targeting (high priority), which replaces the vanilla target goal but keeps its conditions
    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!this.isEnabled()
                || event.getLevel().isClientSide
                || Spawning.isUnaffectedByFeatures(event.getEntity())
                || !(event.getEntity() instanceof Ghast ghast)
                || !ghast.getType().is(CHANGE_GHAST_TARGETING))
            return;

        VERTICAL_RANGE.applyIfAbsent(ghast, verticalRange);

        //Replaces vanilla's selector, which only checks that the player is at most 4 blocks above or below the ghast
        Predicate<LivingEntity> selector = target -> Math.abs(target.getY() - ghast.getY()) <= VERTICAL_RANGE.get(ghast);
        ghast.targetSelector.getAvailableGoals().forEach(prioritizedGoal -> {
            if (prioritizedGoal.getGoal() instanceof EAINearestAttackableTarget<?> goal && goal.isPlayerTargetClass()) {
                goal.targetEntitySelector.selector(selector);
                goal.targetEntitySelectorXRay.selector(selector);
            }
            else if (prioritizedGoal.getGoal() instanceof NearestAttackableTargetGoal<?> goal && goal.targetType == Player.class)
                goal.targetConditions.selector(selector);
        });
    }
}
