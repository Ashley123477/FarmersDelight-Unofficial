package vectorwing.farmersdelight.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.jspecify.annotations.Nullable;

public class CanvasSignGuiRenderer extends PictureInPictureRenderer<CanvasSignGuiRenderer.State>
{
	public CanvasSignGuiRenderer(MultiBufferSource.BufferSource bufferSource) {
		super(bufferSource);
	}

	@Override
	public Class<State> getRenderStateClass() {
		return State.class;
	}

	@Override
	protected void renderToTexture(State renderState, PoseStack poseStack) {
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_FLAT);
		poseStack.translate(0.0F, -0.75F, 0.0F);
		if (!renderState.isFrontText()) {
			poseStack.mulPose(Axis.YP.rotationDegrees(180));
		}
		Model.Simple model = renderState.signModel();
		VertexConsumer buffer = renderState.sprite().buffer(minecraft.getAtlasManager(), this.bufferSource, model.renderType());
		model.renderToBuffer(poseStack, buffer, 15728880, OverlayTexture.NO_OVERLAY);
	}

	@Override
	protected String getTextureLabel() {
		return "canvas_sign";
	}

	public record State(Model.Simple signModel, SpriteId sprite, boolean isFrontText, int x0, int y0, int x1, int y1, float scale,
						@Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState
	{
		public State(Model.Simple signModel, SpriteId sprite, boolean isFrontText, int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea) {
			this(signModel, sprite, isFrontText, x0, y0, x1, y1, scale, scissorArea, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
		}
	}
}
