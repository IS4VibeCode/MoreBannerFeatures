package de.kxmischesdomi.morebannerfeatures.mixin.banner;

import com.mojang.blaze3d.vertex.PoseStack;
import de.kxmischesdomi.morebannerfeatures.core.config.MBFOptions;
import de.kxmischesdomi.morebannerfeatures.utils.RendererUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/**
 * @author KxmischesDomi | https://github.com/kxmischesdomi
 * @since 1.0.2
 */
@Mixin(value = BannerRenderer.class, priority = 10000)
public abstract class BannerRendererMixin implements BlockEntityRenderer<BannerBlockEntity>  {

	@Shadow @Final private ModelPart pole;

	@Inject(method = "render(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/blockentity/BannerRenderer;pole:Lnet/minecraft/client/model/geom/ModelPart;"))
	private void render(BannerBlockEntity bannerBlockEntity, float f, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i, int j, CallbackInfo ci) {
		if (!MBFOptions.HANGING_BANNERS.getBooleanValue()) {
			return;
		}

		BlockState blockState = bannerBlockEntity.getBlockState();

		try {
			if (blockState.getBlock() instanceof BannerBlock && blockState.getValue(BlockStateProperties.HANGING)) {
				matrixStack.translate(0.0D, -2.5D, 0.0D);
				this.pole.visible = false;
			}
		} catch (Exception ex) {
			// There is a banner from before the mod was downloaded.
		}

	}

	// renderPatterns' signature changed between 1.20 and 1.21.1: banner patterns are now a real
	// BannerPatternLayers record (see CLAUDE.md's own investigation into this exact class while
	// fixing the world converter's ceiling-banner pattern conversion), and the base color moved from
	// being folded into the old "List" parameter to its own explicit DyeColor parameter. Targets the
	// 10-param overload specifically (PoseStack, MultiBufferSource, int, int, ModelPart, Material,
	// boolean, DyeColor, BannerPatternLayers, boolean) -- confirmed via the real 1.21.1
	// BannerRenderer.java source that this is the overload whose own body contains the
	// Material.buffer(MultiBufferSource, Function, boolean) call this mixin modifies (the other,
	// 9-param overload just delegates to this one with a hardcoded trailing "false").
	@ModifyArgs(method = "renderPatterns(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/resources/model/Material;ZLnet/minecraft/world/item/DyeColor;Lnet/minecraft/world/level/block/entity/BannerPatternLayers;Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/Material;buffer(Lnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Function;Z)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
	private static void modifyArgs(Args args) {
		if (RendererUtils.nextBannerGlint) {
			RendererUtils.nextBannerGlint = false;
			args.set(2, true);
		} else if (!((boolean) args.get(2))) {
			args.set(2, MBFOptions.BANNER_GLINT.getBooleanValue());
		}
	}

}
