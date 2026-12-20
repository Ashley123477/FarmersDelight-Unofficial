package vectorwing.farmersdelight.common.block.entity.inventory;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

public class CookingPotItemHandler extends DelegatingResourceHandler<ItemResource>
{
	private static final int SLOTS_INPUT = 6;
	private static final int SLOT_CONTAINER_INPUT = 7;
	private static final int SLOT_MEAL_OUTPUT = 8;
	private final Direction side;

	public CookingPotItemHandler(ItemStacksResourceHandler itemHandler, @Nullable Direction side) {
		super(itemHandler);
		this.side = side;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (side == null || side.equals(Direction.UP)) {
			return index < SLOTS_INPUT ? super.insert(index, resource, amount, transaction) : 0;
		} else {
			return index == SLOT_CONTAINER_INPUT ? super.insert(index, resource, amount, transaction) : 0;
		}
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (side == null || side.equals(Direction.UP)) {
			return index < SLOTS_INPUT ? super.extract(index, resource, amount, transaction) : 0;
		} else {
			return index == SLOT_MEAL_OUTPUT ? super.extract(index, resource, amount, transaction) : 0;
		}
	}
}