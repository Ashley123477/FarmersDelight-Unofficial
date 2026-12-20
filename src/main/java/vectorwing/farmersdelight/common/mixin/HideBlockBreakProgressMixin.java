package vectorwing.farmersdelight.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vectorwing.farmersdelight.common.registry.ModBlocks;

@Mixin(LevelRenderer.class)
public abstract class HideBlockBreakProgressMixin
{
	@WrapOperation(method = "submitBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;"))
	private RenderShape hideBlockDamage(BlockState blockState, Operation<RenderShape> original) {
		if (blockState.getBlock() == ModBlocks.CANVAS_RUG.get()) {
			return RenderShape.INVISIBLE;
		}
		return original.call(blockState);
	}
}
