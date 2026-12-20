package vectorwing.farmersdelight.client.renderer.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec2;

import java.util.Collections;
import java.util.List;

public class StoveRenderState extends BlockEntityRenderState
{
	public List<ItemStackRenderState> items = Collections.emptyList();
	public List<Vec2> itemOffsets = Collections.emptyList();
	public Direction direction = Direction.NORTH;
}
