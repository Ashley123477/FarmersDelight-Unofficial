package vectorwing.farmersdelight.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.List;

public record CookingPotRecipeDisplay(List<SlotDisplay> ingredients, SlotDisplay result, SlotDisplay container, SlotDisplay craftingStation, int duration, float experience)
		implements RecipeDisplay
{
	public static final MapCodec<CookingPotRecipeDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
			SlotDisplay.CODEC.listOf().fieldOf("ingredients").forGetter(CookingPotRecipeDisplay::ingredients),
			SlotDisplay.CODEC.fieldOf("result").forGetter(CookingPotRecipeDisplay::result),
			SlotDisplay.CODEC.fieldOf("container").forGetter(CookingPotRecipeDisplay::container),
			SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(CookingPotRecipeDisplay::craftingStation),
			Codec.INT.fieldOf("duration").forGetter(CookingPotRecipeDisplay::duration),
			Codec.FLOAT.fieldOf("experience").forGetter(CookingPotRecipeDisplay::experience)
	).apply(inst, CookingPotRecipeDisplay::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, CookingPotRecipeDisplay> STREAM_CODEC = StreamCodec.composite(
			SlotDisplay.STREAM_CODEC.apply(ByteBufCodecs.list()),
			CookingPotRecipeDisplay::ingredients,
			SlotDisplay.STREAM_CODEC,
			CookingPotRecipeDisplay::result,
			SlotDisplay.STREAM_CODEC,
			CookingPotRecipeDisplay::container,
			SlotDisplay.STREAM_CODEC,
			CookingPotRecipeDisplay::craftingStation,
			ByteBufCodecs.VAR_INT,
			CookingPotRecipeDisplay::duration,
			ByteBufCodecs.FLOAT,
			CookingPotRecipeDisplay::experience,
			CookingPotRecipeDisplay::new);
	public static final RecipeDisplay.Type<CookingPotRecipeDisplay> TYPE = new RecipeDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public RecipeDisplay.Type<? extends RecipeDisplay> type() {
		return TYPE;
	}
}