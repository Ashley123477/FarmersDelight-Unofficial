package vectorwing.farmersdelight.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.PlainSignBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.client.renderer.state.CanvasSignRenderState;
import vectorwing.farmersdelight.common.block.state.CanvasSign;
import vectorwing.farmersdelight.common.registry.ModAtlases;

import java.util.List;

public class CanvasSignRenderer extends AbstractSignRenderer<CanvasSignRenderState>
{
	public static final Vec3 TEXT_OFFSET = new Vec3(0.0D, (double) 0.33333334F, (double) 0.046666667F);
	private static final int OUTLINE_RENDER_DISTANCE = Mth.square(16);

	private final Model.Simple standingSignModel;
	private final Model.Simple wallSignModel;
	private final Font font;
	private final SpriteGetter sprites;

	public CanvasSignRenderer(BlockEntityRendererProvider.Context context) {
		super(context);

		this.standingSignModel = StandingSignRenderer.createSignModel(context.entityModelSet(), WoodType.SPRUCE, PlainSignBlock.Attachment.GROUND);
		this.wallSignModel = StandingSignRenderer.createSignModel(context.entityModelSet(), WoodType.SPRUCE, PlainSignBlock.Attachment.WALL);
		this.font = context.font();
		this.sprites = context.sprites();
	}

	@Override
	public CanvasSignRenderState createRenderState() {
		return new CanvasSignRenderState();
	}

	@Override
	public void extractRenderState(SignBlockEntity sign, CanvasSignRenderState renderState, float partialTick, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(sign, renderState, partialTick, cameraPosition, breakProgress);
		BlockState state = sign.getBlockState();
		SignBlock block = (SignBlock) state.getBlock();
		renderState.blockState = state;
		renderState.angle = -block.getYRotationDegrees(state);

		DyeColor dye = null;
		if (block instanceof CanvasSign canvasSign) {
			dye = canvasSign.getBackgroundColor();
		}
		renderState.dye = dye;

		extractAttachment(renderState, state);
	}

	protected void extractAttachment(CanvasSignRenderState renderState, BlockState state) {
		renderState.attachmentType = state.getBlock() instanceof StandingSignBlock ? PlainSignBlock.Attachment.GROUND : PlainSignBlock.Attachment.WALL;
	}

	@Override
	protected Model.Simple getSignModel(CanvasSignRenderState renderState) {
		return renderState.attachmentType == PlainSignBlock.Attachment.GROUND ? this.standingSignModel : this.wallSignModel;
	}

	@Override
	protected SpriteId getSignSprite(WoodType type) {
		return getCanvasSignMaterial(null);
	}

	@Override
	public void submit(CanvasSignRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		renderSignWithText(renderState, poseStack, submitNodeCollector, this.getSignModel(renderState));
	}

	protected void renderSignWithText(CanvasSignRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, Model.Simple model) {
		poseStack.pushPose();
		translateSign(poseStack, renderState.angle, renderState.blockState);
		renderSign(poseStack, submitNodeCollector, renderState.lightCoords, OverlayTexture.NO_OVERLAY, renderState.dye, model, renderState.breakProgress);
		if (renderState.frontText != null) {
			renderSignText(renderState, renderState.frontText, poseStack, submitNodeCollector, true);
		}
		if (renderState.backText != null) {
			renderSignText(renderState, renderState.backText, poseStack, submitNodeCollector, false);
		}
		poseStack.popPose();
	}

	protected void translateSign(PoseStack poseStack, float angle, BlockState state) {
		poseStack.translate(0.5F, 0.75F * this.getSignModelRenderScale(), 0.5F);
		poseStack.mulPose(Axis.YP.rotationDegrees(angle));
		if (!(state.getBlock() instanceof StandingSignBlock)) {
			poseStack.translate(0.0F, -0.3125F, -0.4375F);
		}
	}

	protected void renderSign(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, int packedOverlay, @Nullable DyeColor dye, Model.Simple model, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		poseStack.pushPose();
		float rootScale = getSignModelRenderScale();
		poseStack.scale(rootScale, -rootScale, -rootScale);
		SpriteId material = getCanvasSignMaterial(dye);
		submitNodeCollector.submitModel(model, Unit.INSTANCE, poseStack, packedLight, packedOverlay, -1, material, this.sprites, 0, breakProgress);
		poseStack.popPose();
	}

	protected void renderSignText(CanvasSignRenderState renderState, SignText text, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, boolean isFrontText) {
		poseStack.pushPose();
		translateSignText(poseStack, isFrontText, this.getTextOffset());

		FormattedCharSequence[] formattedCharSequenceList = text.getRenderMessages(renderState.isTextFilteringEnabled, (component) -> {
			List<FormattedCharSequence> list = this.font.split(component, renderState.maxTextLineWidth);
			return list.isEmpty() ? FormattedCharSequence.EMPTY : list.get(0);
		});

		int darkColor;
		int baseColor;
		boolean hasOutline;
		int light;
		if (text.hasGlowingText()) {
			darkColor = getDarkColor(text, true);
			baseColor = text.getColor().getTextColor();
			hasOutline = baseColor == DyeColor.BLACK.getTextColor() || renderState.drawOutline;
			light = 15728880;
		} else {
			darkColor = getDarkColor(text, false);
			baseColor = darkColor;
			hasOutline = false;
			light = renderState.lightCoords;
		}

		int verticalOffset = 2 * renderState.textLineHeight + this.getCustomVerticalOffset();

		for (int i = 0; i < 4; ++i) {
			FormattedCharSequence formattedCharSequence = formattedCharSequenceList[i];
			float x = (float) (-this.font.width(formattedCharSequence) / 2);
			float y = i * renderState.textLineHeight - verticalOffset;
			submitNodeCollector.submitText(poseStack, x, y, formattedCharSequence, false, Font.DisplayMode.POLYGON_OFFSET, light, baseColor, 0, hasOutline ? darkColor : 0);
		}

		poseStack.popPose();
	}

	private void translateSignText(PoseStack poseStack, boolean isFrontText, Vec3 pos) {
		if (!isFrontText) {
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
		}

		float textScale = 0.015625F * this.getSignTextRenderScale();
		poseStack.translate(pos.x, pos.y, pos.z);
		poseStack.scale(textScale, -textScale, textScale);
	}

	public static boolean isOutlineVisible(BlockPos pos, int textColor) {
		if (textColor == DyeColor.BLACK.getTextColor()) {
			return true;
		} else {
			Minecraft minecraft = Minecraft.getInstance();
			LocalPlayer localPlayer = minecraft.player;
			if (localPlayer != null && minecraft.options.getCameraType().isFirstPerson() && localPlayer.isScoping()) {
				return true;
			} else {
				Entity entity = minecraft.getCameraEntity();
				return entity != null && entity.distanceToSqr(Vec3.atCenterOf(pos)) < (double) OUTLINE_RENDER_DISTANCE;
			}
		}
	}

	protected static int getDarkColor(SignText text, boolean isOutlineVisible) {
		int textColor = text.getColor().getTextColor();
		if (textColor == DyeColor.BLACK.getTextColor() && text.hasGlowingText()) {
			return -988212;
		} else {
			float brightness = isOutlineVisible ? 0.4F : 0.6F;
			return ARGB.scaleRGB(textColor, brightness);
		}
	}

	public float getSignModelRenderScale() {
		return 0.6666667F;
	}

	public float getSignTextRenderScale() {
		return 0.6666667F;
	}

	Vec3 getTextOffset() {
		return TEXT_OFFSET;
	}

	public int getCustomVerticalOffset() {
		return -1;
	}

	public SpriteId getCanvasSignMaterial(@Nullable DyeColor dyeColor) {
		return ModAtlases.getCanvasSignMaterial(dyeColor);
	}
}
