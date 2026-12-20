package vectorwing.farmersdelight.client.renderer.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

public class SkilletRenderState extends BlockEntityRenderState
{
	public final ItemStackRenderState item = new ItemStackRenderState();
	public Direction direction = Direction.NORTH;
	public int itemRenderCount;
	public int seed;
}
