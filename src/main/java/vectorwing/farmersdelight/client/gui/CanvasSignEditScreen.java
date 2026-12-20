package vectorwing.farmersdelight.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.blockentity.StandingSignRenderer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PlainSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.block.state.CanvasSign;
import vectorwing.farmersdelight.common.registry.ModAtlases;

public class CanvasSignEditScreen extends SignEditScreen
{
	protected Model.@Nullable Simple signModel;
	@Nullable
	protected DyeColor dye;
	protected final boolean isFrontText;

	public CanvasSignEditScreen(SignBlockEntity signBlockEntity, boolean isFront, boolean isTextFilteringEnabled) {
		super(signBlockEntity, isFront, isTextFilteringEnabled);
		Block block = signBlockEntity.getBlockState().getBlock();
		if (block instanceof CanvasSign canvasSign) {
			this.dye = canvasSign.getBackgroundColor();
		}
		this.isFrontText = isFront;
	}

	@Override
	protected void init() {
		super.init();
		boolean flag = this.sign.getBlockState().getBlock() instanceof StandingSignBlock;
		this.signModel = StandingSignRenderer.createSignModel(this.minecraft.getEntityModels(), this.woodType, flag ? PlainSignBlock.Attachment.GROUND : PlainSignBlock.Attachment.WALL);
	}

	@Override
	protected void extractSignBackground(GuiGraphicsExtractor guiGraphics) {
		if (this.signModel != null) {
			int centerX = this.width / 2;
			guiGraphics.submitPictureInPictureRenderState(new CanvasSignGuiRenderer.State(this.signModel, ModAtlases.getCanvasSignMaterial(dye), isFrontText,
					centerX - 48, 66, centerX + 48, 168, MAGIC_SCALE_NUMBER, guiGraphics.peekScissorStack()));
		}
	}
}
