package insane96mcp.enhancedai.module.mobs;

import insane96mcp.enhancedai.EnhancedAI;
import insane96mcp.enhancedai.data.EAIData;
import insane96mcp.enhancedai.module.EAIModules;
import insane96mcp.insanelib.core.feature.Feature;
import insane96mcp.insanelib.core.feature.LoadFeature;
import insane96mcp.insanelib.core.feature.Module;
import insane96mcp.insanelib.module.base.Wetness;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@LoadFeature(module = EAIModules.MOBS, description = "Makes mobs wet the entities they hit, both in melee and with projectiles. How long entities stay wet can be changed in InsaneLib's config. Being wet does nothing on its own, but other mods and data packs can use it (e.g. Insane's Survival Overhaul). Only entity types in the enhancedai:mobs/wetting_attacks tag are affected by this feature.")
public class WettingAttacks extends Feature {
    public static final TagKey<EntityType<?>> AFFECTED_ENTITY_TYPES = TagKey.create(Registries.ENTITY_TYPE, EnhancedAI.id("mobs/wetting_attacks"));

    public static EAIData<Boolean> WETTING_ATTACKS;

    @Override
    public void init(Module module, boolean enabledByDefault, boolean canBeDisabled) {
        super.init(module, enabledByDefault, canBeDisabled);
        WETTING_ATTACKS = EAIData.ofBool(this.createDataKey("wetting_attacks"));
    }

    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!this.isEnabled()
                || Spawning.isUnaffectedByFeatures(event.getEntity())
                || event.getLevel().isClientSide
                || !(event.getEntity() instanceof Mob mob)
                || !mob.getType().is(AFFECTED_ENTITY_TYPES))
            return;

        WETTING_ATTACKS.applyIfAbsent(mob, true);
    }

    @SubscribeEvent
    public void onAttack(LivingDamageEvent.Post event) {
        if (!this.isEnabled()
                || event.getEntity().level().isClientSide
                || !(event.getSource().getEntity() instanceof Mob attacker)
                || !WETTING_ATTACKS.get(attacker))
            return;

        Wetness.wet(event.getEntity());
    }
}
