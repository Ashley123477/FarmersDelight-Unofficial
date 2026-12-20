package vectorwing.farmersdelight.client.recipebook;

import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.neoforged.neoforge.client.event.RegisterRecipeBookSearchCategoriesEvent;
import vectorwing.farmersdelight.common.registry.ModRecipeBookCategories;

public class RecipeCategories
{
	public static final ExtendedRecipeBookCategory COOKING_SEARCH = new ExtendedRecipeBookCategory() {};
	public static final RecipeBookCategory COOKING_MEALS = ModRecipeBookCategories.COOKING_MEALS.get();
	public static final RecipeBookCategory COOKING_DRINKS = ModRecipeBookCategories.COOKING_DRINKS.get();
	public static final RecipeBookCategory COOKING_MISC = ModRecipeBookCategories.COOKING_MISC.get();

	public static void init(RegisterRecipeBookSearchCategoriesEvent event) {
		event.register(COOKING_SEARCH, COOKING_MEALS, COOKING_DRINKS, COOKING_MISC);
	}
}