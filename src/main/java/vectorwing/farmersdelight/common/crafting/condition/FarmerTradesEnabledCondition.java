package vectorwing.farmersdelight.common.crafting.condition;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.Configuration;

public class FarmerTradesEnabledCondition implements ICondition
{

	public static final MapCodec<FarmerTradesEnabledCondition> CODEC = MapCodec.unit(new FarmerTradesEnabledCondition());
	public static final FarmerTradesEnabledCondition INSTANCE = new FarmerTradesEnabledCondition();

	public FarmerTradesEnabledCondition() {
	}

	@Override
	public boolean test(@NotNull IContext context) {
		return Configuration.ENABLE_FARMERS_BUY_FD_CROPS.get();
	}

	@Override
	public @NotNull MapCodec<? extends ICondition> codec() {
		return CODEC;
	}

}