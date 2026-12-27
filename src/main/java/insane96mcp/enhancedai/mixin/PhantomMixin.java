package insane96mcp.enhancedai.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import insane96mcp.enhancedai.module.phantom.GrabbingPhantoms;
import insane96mcp.enhancedai.module.phantom.PhasingPhantoms;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Phantom.class)
public abstract class PhantomMixin extends FlyingMob {
	protected PhantomMixin(EntityType<? extends FlyingMob> entityType, Level level) {
		super(entityType, level);
	}

	/// Grabbed entities hang below the phantom, with the top of the head touching the phantom's bottom.
	/// Eyes must stay outside the phantom's hitbox, otherwise the passenger would hit it whatever they look at.
	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
		if (!GrabbingPhantoms.shouldHangBelow((Phantom) (Object) this))
			return super.getPassengerAttachmentPoint(entity, dimensions, partialTick);
		double y = entity.getVehicleAttachmentPoint(this).y - entity.getBbHeight();
		return new Vec3(0d, y, 0d);
	}

	@Override
	public boolean shouldRiderSit() {
		if (!GrabbingPhantoms.shouldHangBelow((Phantom) (Object) this))
			return super.shouldRiderSit();
		return false;
	}

	/// Like Vexes, no collisions with blocks (and no suffocation) during the tick
	@WrapMethod(method = "tick")
	private void enhancedai$phaseThroughBlocks(Operation<Void> original) {
		if (!PhasingPhantoms.shouldPhase((Phantom) (Object) this)) {
			original.call();
			return;
		}
		this.noPhysics = true;
		try {
			original.call();
		}
		finally {
			this.noPhysics = false;
		}
	}

	/// With noPhysics, Entity#move skips the inside blocks check (portals, cobwebs, etc.), so it's done here, like Vexes do
	@Override
	public void move(MoverType type, Vec3 pos) {
		boolean phasing = this.noPhysics;
		super.move(type, pos);
		if (phasing)
			this.checkInsideBlocks();
	}
}
