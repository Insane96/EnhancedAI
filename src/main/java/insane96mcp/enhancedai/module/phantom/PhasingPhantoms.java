package insane96mcp.enhancedai.module.phantom;

import insane96mcp.enhancedai.EnhancedAI;
import insane96mcp.enhancedai.module.EAIModules;
import insane96mcp.insanelib.core.feature.Feature;
import insane96mcp.insanelib.core.feature.LoadFeature;
import insane96mcp.insanelib.core.feature.config.Config;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Phantom;

@LoadFeature(module = EAIModules.PHANTOM, description = "Phantoms fly through blocks like Vexes. Only phantoms in the enhancedai:phantom/phasing entity type tag are affected by this feature.")
public class PhasingPhantoms extends Feature {
	public static final TagKey<EntityType<?>> AFFECTED_ENTITY_TYPES = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("phantom/phasing"));

	@Config(description = "If true, phasing phantoms can target and keep attacking players they can't see, e.g. players under a roof")
	public static Boolean ignoreLineOfSight = true;

	private static final TargetingConditions DEFAULT_IGNORE_LINE_OF_SIGHT = TargetingConditions.DEFAULT.copy().ignoreLineOfSight();

	/// True if the phantom should fly through blocks this tick. Used client side too, so it doesn't rely on data attachments.
	/// Phantoms carrying an entity don't phase, otherwise the passenger would be dragged inside blocks and suffocate.
	public static boolean shouldPhase(Phantom phantom) {
		return Feature.isEnabled(PhasingPhantoms.class)
				&& phantom.getType().is(AFFECTED_ENTITY_TYPES)
				&& !phantom.isVehicle();
	}

	public static boolean shouldIgnoreLineOfSight(LivingEntity phantom) {
		return Feature.isEnabled(PhasingPhantoms.class)
				&& ignoreLineOfSight
				&& phantom.getType().is(AFFECTED_ENTITY_TYPES);
	}

	/// Returns the conditions without the line of sight check if the phantom ignores line of sight, otherwise the conditions unchanged
	public static TargetingConditions adjustConditions(LivingEntity phantom, TargetingConditions conditions) {
		if (!shouldIgnoreLineOfSight(phantom))
			return conditions;
		if (conditions == TargetingConditions.DEFAULT)
			return DEFAULT_IGNORE_LINE_OF_SIGHT;
		return conditions.copy().ignoreLineOfSight();
	}
}
