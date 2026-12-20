package vectorwing.farmersdelight.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.HangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.client.renderer.state.CanvasSignRenderState;
import vectorwing.farmersdelight.common.registry.ModAtlases;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HangingCanvasSignRenderer extends CanvasSignRenderer
{
	private static final Vec3 TEXT_OFFSET = new Vec3(0.0D, (double) -0.32F, (double) 0.073F);
	private final Map<HangingSignBlock.Attachment, Model.Simple> signModels;

	public HangingCanvasSignRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
		this.signModels = Arrays.stream(HangingSignBlock.Attachment.values()).collect(Collectors.toMap(Function.identity(),
				attachment -> HangingSignRenderer.createSignModel(context.entityModelSet(), WoodType.SPRUCE, attachment)));
	}

	@Override
	public float getSignModelRenderScale() {
		return 1.0F;
	}

	@Override
	public float getSignTextRenderScale() {
		return 0.8F;
	}

	@Override
	protected void extractAttachment(CanvasSignRenderState renderState, BlockState state) {
		renderState.hangingAttachmentType = HangingSignBlock.getAttachmentPoint(state);
	}

	@Override
	protected Model.Simple getSignModel(CanvasSignRenderState renderState) {
		return this.signModels.get(renderState.hangingAttachmentType);
	}

	@Override
	protected void translateSign(PoseStack poseStack, float angle, BlockState state) {
		poseStack.translate(0.5D, 0.9375D, 0.5D);
		poseStack.mulPose(Axis.YP.rotationDegrees(angle));
		poseStack.translate(0.0F, -0.3125F, 0.0F);
	}

	@Override
	public SpriteId getCanvasSignMaterial(@Nullable DyeColor dyeColor) {
		return ModAtlases.getHangingCanvasSignMaterial(dyeColor);
	}

	@Override
	public int getCustomVerticalOffset() {
		return 0;
	}

	@Override
	Vec3 getTextOffset() {
		return TEXT_OFFSET;
	}
}
