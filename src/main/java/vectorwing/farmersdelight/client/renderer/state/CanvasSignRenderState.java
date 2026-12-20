package vectorwing.farmersdelight.client.renderer.state;

import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingSignBlock;
import net.minecraft.world.level.block.PlainSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class CanvasSignRenderState extends SignRenderState
{
	public BlockState blockState = Blocks.AIR.defaultBlockState();
	public float angle;
	@Nullable
	public DyeColor dye;
	public PlainSignBlock.Attachment attachmentType = PlainSignBlock.Attachment.GROUND;
	public HangingSignBlock.Attachment hangingAttachmentType = HangingSignBlock.Attachment.CEILING;
}
