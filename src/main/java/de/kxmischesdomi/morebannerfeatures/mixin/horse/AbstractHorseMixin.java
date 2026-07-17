package de.kxmischesdomi.morebannerfeatures.mixin.horse;

import de.kxmischesdomi.morebannerfeatures.core.accessor.InventoryBannerable;
import de.kxmischesdomi.morebannerfeatures.core.accessor.SideBannerable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * @author KxmischesDomi | https://github.com/kxmischesdomi
 * @since 1.0
 */
@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin extends Animal implements SideBannerable, InventoryBannerable {

	@Shadow protected SimpleContainer inventory;

	@Shadow public abstract boolean isSaddled();

	private static final EntityDataAccessor<ItemStack> BANNER_ITEM = SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.ITEM_STACK);

	protected AbstractHorseMixin(EntityType<? extends Animal> entityType, Level world) {
		super(entityType, world);
	}

	// Targeting the instance no-arg getInventorySize() alone isn't enough: on the client,
	// ClientPacketListener.handleHorseScreenOpen builds its own throwaway sync container via
	// AbstractHorse.getInventorySize(int) -- the static overload the instance method delegates to --
	// called directly, never going through this entity instance at all. Patching only the instance
	// method left the client's container one slot short of the server's real (patched) one; for a
	// Camel (0 cargo columns, so the base size has zero slack) that's exactly the "Index 1 out of
	// bounds for length 1" crash confirmed in a real client log. Targeting the static overload instead
	// patches both callers uniformly, since the instance method's own body just returns its result.
	@Inject(method = "getInventorySize(I)I", at = @At(value = "RETURN"), cancellable = true)
	private static void getInventorySize(int columns, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(cir.getReturnValue() + 1);
	}

	@Inject(method = "containerChanged", at = @At(value = "HEAD"), cancellable = true)
	private void onInventoryChanged(Container sender, CallbackInfo ci) {

		ItemStack newStack = sender.getItem(getSlot());
		ItemStack oldStack = this.entityData.get(BANNER_ITEM);
		this.entityData.set(BANNER_ITEM, newStack);

		if (newStack != oldStack && newStack.getItem() instanceof BannerItem) {
			// SoundEvents constants are now Holder<SoundEvent>; Level.playSound still wants a plain
			// SoundEvent, so unwrap via .value() (confirmed against the real 1.21.1 SoundEvents.java).
			this.level().playSound(null, this, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.5F, 1.0F);
		}

	}

	@Override
	public ItemStack getBannerItem() {
		return this.entityData.get(BANNER_ITEM);
	}

	@Override
	public float getYOffset() {
		return isSaddled() ? 0.07F : 0;
	}

	@Override
	public float getXOffset() {
		return isSaddled() ? 0.06F : 0;
	}

	@Inject(method = "defineSynchedData", at = @At(value = "TAIL"))
	private void defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
		builder.define(BANNER_ITEM, ItemStack.EMPTY);
	}

	@Inject(method = "addAdditionalSaveData", at = @At(value = "TAIL"))
	private void write(CompoundTag nbt, CallbackInfo ci) {
		if (!this.inventory.getItem(getSlot()).isEmpty()) {
			nbt.put("BannerItem", this.inventory.getItem(getSlot()).save(this.registryAccess(), new CompoundTag()));
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At(value = "TAIL"))
	private void read(CompoundTag nbt, CallbackInfo ci) {
		if (nbt.contains("BannerItem", 10)) {
			ItemStack itemStack = ItemStack.parseOptional(this.registryAccess(), nbt.getCompound("BannerItem"));
			if (!itemStack.isEmpty() && itemStack.getItem() instanceof BannerItem) {
				this.entityData.set(BANNER_ITEM, itemStack);
				this.inventory.setItem(getSlot(), itemStack);
			}

		}
	}

}
