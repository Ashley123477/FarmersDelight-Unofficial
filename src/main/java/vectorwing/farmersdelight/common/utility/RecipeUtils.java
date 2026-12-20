package vectorwing.farmersdelight.common.utility;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import vectorwing.farmersdelight.FarmersDelight;

public class RecipeUtils
{
	// Copyright (c) 2014-2015 mezz
	public static ItemStack getResultItem(Recipe<?> recipe) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null) {
			throw new NullPointerException("level must not be null.");
		}
		ContextMap context = SlotDisplayContext.fromLevel(level);
		return recipe.display().stream()
				.map(display -> display.result().resolveForFirstStack(context))
				.filter(stack -> !stack.isEmpty())
				.findFirst()
				.orElse(ItemStack.EMPTY);
	}

	public static Identifier FDLocation(String name) {
		return Identifier.fromNamespaceAndPath(FarmersDelight.MODID, name);
	}

	public static ResourceKey<Recipe<?>> FDKey(String path) {
		return ResourceKey.create(Registries.RECIPE, RecipeUtils.FDLocation(path));
	}
}
