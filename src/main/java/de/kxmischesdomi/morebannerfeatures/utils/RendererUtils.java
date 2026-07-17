package de.kxmischesdomi.morebannerfeatures.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.kxmischesdomi.morebannerfeatures.core.accessor.SideBannerable;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * @author KxmischesDomi | https://github.com/kxmischesdomi
 * @since 1.0
 */
public class RendererUtils {

	public static boolean nextBannerGlint = false;

	public static void modifyMatricesBannerSwing(ModelPart banner, Entity entity, float tickDelta, boolean applyPivotY) {
		modifyMatricesBannerSwing(banner, entity, tickDelta, applyPivotY, aFloat -> aFloat);
	}

	public static void modifyMatricesBannerSwing(ModelPart banner, Entity entity, float tickDelta, boolean applyPivotY, Function<Float, Float> pitchFunction) {

		boolean useStaticSwing = false;
		float staticSwing = 0;
		if (entity instanceof SideBannerable bannerable) {
			useStaticSwing = bannerable.useStaticSwing();
			staticSwing = bannerable.getStaticSwing();
		}

		if (useStaticSwing) {
			banner.xRot = staticSwing;

		} else {
			Vec3 pos = entity.position();
			long m = entity.level().getGameTime();
			float n = ((float)Math.floorMod((long)(pos.x() * 7 + pos.y() * 9 + pos.z() * 13) + m, 100L) + tickDelta) / 100.0F;
			banner.xRot = pitchFunction.apply((-0.0125F + 0.01F * Mth.cos(6.2831855F * n)) * 3.1415927F);
		}

		if (applyPivotY) banner.y = -32.0F;

	}

	public static void modifyMatricesFreezing(PoseStack matrices, Entity entity, boolean freezing) {
		if (freezing) {
			float yaw = (float) (Math.cos((double) entity.tickCount * 3.25D) * 3.141592653589793D * 0.4000000059604645D);
			matrices.mulPose(Axis.YP.rotationDegrees(yaw));
		}
	}

	public static void renderCanvasFromItem(ItemStack itemStack, PoseStack matrixStack, MultiBufferSource vertexConsumers, int light, int overlay, ModelPart canvas) {
		// Banner patterns moved from a List<Pair<Holder<BannerPattern>, DyeColor>> (built via the
		// now-removed BannerBlockEntity.createPatterns/getItemPatterns statics) to a real
		// BannerPatternLayers data component, read directly off the item stack (confirmed against the
		// real 1.21.1 BannerRenderer.java/DataComponents.java sources -- same investigation as the
		// world converter's own ceiling-banner pattern fix).
		if (itemStack.getItem() instanceof BannerItem bannerItem) {
			BannerPatternLayers patterns = itemStack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
			BannerRenderer.renderPatterns(matrixStack, vertexConsumers, light, overlay, canvas, ModelBakery.BANNER_BASE, true, bannerItem.getColor(), patterns, itemStack.hasFoil());
		}

	}

	// The two deprecated-for-removal renderCanvas(..., List<Pair<Holder<BannerPattern>, DyeColor>>, ...)
	// overloads (kept only for an external mod, Waveycapes, which isn't part of this target modpack --
	// confirmed absent from minecraft/mods_neoforge) are removed rather than ported: the List-based
	// shape they took has no real vanilla equivalent left to delegate to at all now that
	// BannerRenderer.renderPatterns itself only accepts a BannerPatternLayers.

}
