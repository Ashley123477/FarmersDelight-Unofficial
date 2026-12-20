package vectorwing.farmersdelight.common.utility;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

/**
 * Util for helping with rendering elements across the mod.
 */
public class ClientRenderUtils
{
	public static boolean isCursorInsideBounds(int iconX, int iconY, int iconWidth, int iconHeight, double cursorX, double cursorY) {
		return iconX <= cursorX && cursorX < iconX + iconWidth && iconY <= cursorY && cursorY < iconY + iconHeight;
	}

	// Necessary to make sure that the server won't load this value whilst it is in a server loaded class.
	public static Player getClientPlayerHack() {
		return Minecraft.getInstance().player;
	}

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
}
