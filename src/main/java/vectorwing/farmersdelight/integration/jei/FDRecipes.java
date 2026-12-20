package vectorwing.farmersdelight.integration.jei;

import com.google.common.collect.Lists;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.utility.RecipeUtils;

import java.util.List;

@EventBusSubscriber(modid = FarmersDelight.MODID, value = Dist.CLIENT)
public class FDRecipes
{
	private static RecipeMap syncedRecipes = RecipeMap.EMPTY;

	@SubscribeEvent
	public static void onRecipesReceived(RecipesReceivedEvent event) {
		syncedRecipes = event.getRecipeMap();
	}

	public List<RecipeHolder<CookingPotRecipe>> getCookingPotRecipes() {
		return Lists.newArrayList(syncedRecipes.byType(ModRecipeTypes.COOKING.get()));
	}

	public List<RecipeHolder<CuttingBoardRecipe>> getCuttingBoardRecipes() {
		return Lists.newArrayList(syncedRecipes.byType(ModRecipeTypes.CUTTING.get()));
	}

	public List<RecipeHolder<CraftingRecipe>> getSpecialCraftingRecipes() {
		List<RecipeHolder<CraftingRecipe>> recipes = Lists.newArrayList();

		addValidatedSpecialRecipe(recipes, "wheat_dough_from_water", "fd_dough",
				NonNullList.of(
						Ingredient.of(Items.WHEAT),
						Ingredient.of(Items.WATER_BUCKET)
				),
				ModItems.WHEAT_DOUGH.get()
		);

		return recipes;
	}

	public void addValidatedSpecialRecipe(List<RecipeHolder<CraftingRecipe>> recipeList, String recipeId, String group, NonNullList<Ingredient> inputs, ItemLike output) {
		RecipeHolder<?> specialRecipe = syncedRecipes.byKey(RecipeUtils.FDKey(recipeId));

		if (specialRecipe != null) {
			recipeList.add(new RecipeHolder<>(specialRecipe.id(),
					new ShapelessRecipe(new Recipe.CommonInfo(false),
							new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, group),
							new ItemStackTemplate(output.asItem()),
							List.copyOf(inputs))));
		}
	}
}