package vectorwing.farmersdelight.client.renderer.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public class CuttingBoardRenderState extends BlockEntityRenderState
{
	public final ItemStackRenderState item = new ItemStackRenderState();
	public ItemStack itemStack = ItemStack.EMPTY;
	public Direction direction = Direction.NORTH;
	public int itemRenderCount;
	public int seed;
	public boolean isItemCarvingBoard;
	public boolean isFlatOnBoard;
}
