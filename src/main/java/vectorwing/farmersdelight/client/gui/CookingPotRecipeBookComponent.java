package vectorwing.farmersdelight.client.gui;

import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.client.recipebook.RecipeCategories;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipeDisplay;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.utility.TextUtils;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;

public class CookingPotRecipeBookComponent extends RecipeBookComponent<CookingPotMenu>
{
	protected static final WidgetSprites RECIPE_BOOK_BUTTONS = new WidgetSprites(
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_enabled"),
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_disabled"),
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_enabled_highlighted"),
			Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "recipe_book/cooking_pot_disabled_highlighted"));

	private static final List<RecipeBookComponent.TabInfo> TAB_INFOS = List.of(
			new RecipeBookComponent.TabInfo(new ItemStack(Items.COMPASS), Optional.empty(), RecipeCategories.COOKING_SEARCH),
			new RecipeBookComponent.TabInfo(ModItems.VEGETABLE_NOODLES.get(), RecipeCategories.COOKING_MEALS),
			new RecipeBookComponent.TabInfo(ModItems.APPLE_CIDER.get(), RecipeCategories.COOKING_DRINKS),
			new RecipeBookComponent.TabInfo(ModItems.DUMPLINGS.get(), ModItems.TOMATO_SAUCE.get(), RecipeCategories.COOKING_MISC));

	public CookingPotRecipeBookComponent(CookingPotMenu menu) {
		super(menu, TAB_INFOS);
	}

	@Override
	protected WidgetSprites getFilterButtonTextures() {
		return RECIPE_BOOK_BUTTONS;
	}

	@Override
	protected boolean isCraftingSlot(Slot slot) {
		return slot.index < CookingPotRecipe.INPUT_SLOTS;
	}

	@Override
	protected void selectMatchingRecipes(RecipeCollection collection, StackedItemContents stackedContents) {
		collection.selectRecipes(stackedContents, display -> display instanceof CookingPotRecipeDisplay);
	}

	@Override
	@Nonnull
	protected Component getRecipeFilterName() {
		return TextUtils.container("recipe_book.cookable");
	}

	@Override
	protected void fillGhostRecipe(GhostSlots ghostSlots, RecipeDisplay recipe, ContextMap context) {
		if (recipe instanceof CookingPotRecipeDisplay cookingDisplay) {
			List<Slot> slots = this.menu.slots;
			Slot mealSlot = slots.get(CookingPotMenu.INDEX_MEAL);
			if (mealSlot.getItem().isEmpty()) {
				ghostSlots.setResult(mealSlot, context, cookingDisplay.result());
			}

			for (int i = 0; i < Math.min(cookingDisplay.ingredients().size(), CookingPotRecipe.INPUT_SLOTS); ++i) {
				ghostSlots.setInput(slots.get(i), context, cookingDisplay.ingredients().get(i));
			}

			ghostSlots.setInput(slots.get(CookingPotMenu.INDEX_CONTAINER), context, cookingDisplay.container());
		}
	}

	public void hide() {
		this.setVisible(false);
	}
}