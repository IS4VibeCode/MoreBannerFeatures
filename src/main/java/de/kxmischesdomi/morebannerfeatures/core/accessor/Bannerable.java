package de.kxmischesdomi.morebannerfeatures.core.accessor;

import net.minecraft.world.item.ItemStack;

/**
 * @author KxmischesDomi | https://github.com/kxmischesdomi
 * @since 1.0
 */
public interface Bannerable {

	ItemStack getBannerItem();

	/**
	 * Clears/replaces the carried banner. Default no-op: only entities whose banner can be removed
	 * externally (currently just Boat, via VehicleEntityMixin's destroy-on-damage hook) need this;
	 * every existing implementor's own "public void setBannerItem(ItemStack)" method already matches
	 * this signature and overrides it automatically, no changes needed there.
	 */
	default void setBannerItem(ItemStack itemStack) {
	}

}
    