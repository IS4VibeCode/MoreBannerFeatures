package de.kxmischesdomi.morebannerfeatures.mixin.boat;

import de.kxmischesdomi.morebannerfeatures.core.accessor.Bannerable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * destroy(DamageSource) -- "drop the carried banner instead of destroying it along with the boat" --
 * is declared on VehicleEntity, not Boat itself. BoatMixin (@Mixin(Boat.class)) can't target it: a bare
 * name or a plain descriptor only searches Boat's own declared/overridden methods (never resolving the
 * inherited method), and Mixin's qualified-owner target syntax only resolves among a mixin's own
 * declared @Mixin targets, not an arbitrary ancestor -- both confirmed by real Mixin-apply crashes.
 * A mixin that targets VehicleEntity.class directly is the correct fix.
 * <p>
 * BoatMixin's own getBannerItem()/setBannerItem() only exist on Boat after runtime merging -- this
 * class can't call them directly at compile time (vanilla's real Boat.class has neither), only through
 * the shared Bannerable interface both this class and BoatMixin can see.
 */
@Mixin(VehicleEntity.class)
public abstract class VehicleEntityMixin extends Entity {

	public VehicleEntityMixin(EntityType<?> type, Level world) {
		super(type, world);
	}

	// VehicleEntity declares two "destroy" overloads (Item and DamageSource) directly on itself -- a
	// bare name is ambiguous here too, but this time the method genuinely IS declared on the @Mixin
	// target class, so a plain parameter descriptor (no owner qualification needed) correctly
	// disambiguates, unlike the failed attempts targeting Boat.class where it was only inherited.
	@Inject(method = "destroy(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At(value = "TAIL"))
	private void morebannerfeatures$dropBannerOnDestroy(DamageSource damageSource, CallbackInfo ci) {
		if (this instanceof Bannerable bannerable) {
			ItemStack bannerItem = bannerable.getBannerItem();
			if (!bannerItem.isEmpty()) {
				spawnAtLocation(bannerItem);
				bannerable.setBannerItem(ItemStack.EMPTY);
			}
		}
	}

}
