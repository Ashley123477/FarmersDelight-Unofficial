package vectorwing.farmersdelight.client.renderer;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.item.SkilletItem;
import vectorwing.farmersdelight.common.item.component.ItemStackWrapper;
import vectorwing.farmersdelight.common.registry.ModDataComponents;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class SkilletItemRenderer implements ItemModel
{
	private final SkilletModel model;
	private final SkilletModel cookingModel;
	private final Matrix4fc transformation;
	private final IngredientRenderer ingredientRenderer = new IngredientRenderer();

	public SkilletItemRenderer(SkilletModel model, SkilletModel cookingModel, Matrix4fc transformation) {
		this.model = model;
		this.cookingModel = cookingModel;
		this.transformation = transformation;
	}

	@Override
	public void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
		output.appendModelIdentityElement(this);

		ItemStackWrapper stackWrapper = stack.getOrDefault(ModDataComponents.SKILLET_INGREDIENT.get(), ItemStackWrapper.EMPTY);
		ItemStack ingredientStack = stackWrapper.getStack();

		if (ingredientStack.isEmpty()) {
			this.addSkilletLayer(output, stack, displayContext, this.model, this.transformation);
			return;
		}

		output.appendModelIdentityElement(this.cookingModel);
		output.ensureCapacity(2);

		Minecraft mc = Minecraft.getInstance();
		ClientLevel clientLevel = level != null ? level : mc.level;

		float animation = 0;

		Matrix4f ingredientTransform = new Matrix4f(this.transformation);
		ingredientTransform.translate(0.5F, 1 / 16f, 0.5F);

		if (stack.has(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get()) && displayContext != ItemDisplayContext.GUI && clientLevel != null) {
			long gameTime = clientLevel.getGameTime();
			long time = stack.get(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get());
			float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			animation = ((gameTime - time) + partialTicks) / SkilletItem.FLIP_TIME;
			animation = Mth.clamp(animation, 0, 1);
			float maxH = 0.4F;
			ingredientTransform.translate(0, maxH * Mth.sin(animation * Mth.PI), 0);
			float rotationAnimation = stack.getOrDefault(ModDataComponents.SKILLET_FLIPPED.get(), false) ? animation + 1.0F : animation;
			ingredientTransform.rotateX(180 * rotationAnimation * Mth.DEG_TO_RAD);
			output.setAnimated();
		} else {
			ingredientTransform.rotateX((stack.getOrDefault(ModDataComponents.SKILLET_FLIPPED.get(), false) ? 180 : 0) * Mth.DEG_TO_RAD);
		}

		ingredientTransform.rotateX(90 * Mth.DEG_TO_RAD);
		ingredientTransform.scale(0.5F, 0.5F, 0.5F);

		if (displayContext != ItemDisplayContext.GUI) {
			ItemStackRenderState ingredientState = new ItemStackRenderState();
			resolver.updateForTopItem(ingredientState, ingredientStack, ItemDisplayContext.FIXED, clientLevel, null, 0);
			if (ingredientState.isAnimated()) {
				output.setAnimated();
			}

			ItemStackRenderState.LayerRenderState layer = output.newLayer();
			this.cookingModel.properties().applyToLayer(layer, displayContext);
			layer.setLocalTransform(ingredientTransform);
			layer.setupSpecialModel(this.ingredientRenderer, ingredientState);
		}

		Matrix4f skilletTransform = new Matrix4f(this.transformation);

		if (animation != 0 && displayContext.firstPerson()) {
			skilletTransform.translate(0, 0, 1);
			skilletTransform.rotateX(-Mth.sin(animation * Mth.TWO_PI) * 15 * Mth.DEG_TO_RAD);
			skilletTransform.translate(0F, 0, -1);
			skilletTransform.translate(0, 0, -Mth.sin(animation * Mth.PI) * 0.2F);
		}

		this.addSkilletLayer(output, stack, displayContext, this.cookingModel, skilletTransform);
	}

	private void addSkilletLayer(ItemStackRenderState output, ItemStack stack, ItemDisplayContext displayContext, SkilletModel skilletModel, Matrix4fc transform) {
		ItemStackRenderState.LayerRenderState layer = output.newLayer();
		if (stack.hasFoil()) {
			layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
			output.setAnimated();
			output.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
		}

		layer.setExtents(skilletModel.extents());
		layer.setLocalTransform(transform);
		skilletModel.properties().applyToLayer(layer, displayContext);
		layer.prepareQuadList().addAll(skilletModel.quads().getAll());
	}

	public record SkilletModel(QuadCollection quads, ModelRenderProperties properties, Supplier<Vector3fc[]> extents)
	{
		public static SkilletModel bake(ItemModel.BakingContext context, Identifier model) {
			ModelBaker baker = context.blockModelBaker();
			ResolvedModel resolvedModel = baker.getModel(model);
			TextureSlots textureSlots = resolvedModel.getTopTextureSlots();
			QuadCollection quads = resolvedModel.bakeTopGeometry(textureSlots, baker, BlockModelRotation.IDENTITY);
			ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolvedModel, textureSlots);
			return new SkilletModel(quads, properties, Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(quads.getAll())));
		}
	}

	public record Unbaked(Identifier model, Identifier cookingModel) implements ItemModel.Unbaked
	{
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Identifier.CODEC.fieldOf("model").forGetter(Unbaked::model),
				Identifier.CODEC.fieldOf("cooking_model").forGetter(Unbaked::cookingModel)
		).apply(instance, Unbaked::new));

		@Override
		public void resolveDependencies(Resolver resolver) {
			resolver.markDependency(this.model);
			resolver.markDependency(this.cookingModel);
		}

		@Override
		public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
			return new SkilletItemRenderer(SkilletModel.bake(context, this.model), SkilletModel.bake(context, this.cookingModel), transformation);
		}

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}
	}

	private static class IngredientRenderer implements SpecialModelRenderer<ItemStackRenderState>
	{
		@Override
		public void submit(@Nullable ItemStackRenderState ingredient, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, int packedOverlay, boolean hasFoil, int outlineColor) {
			if (ingredient != null) {
				ingredient.submit(poseStack, submitNodeCollector, packedLight, packedOverlay, outlineColor);
			}
		}

		@Override
		public void getExtents(Consumer<Vector3fc> output) {
		}

		@Override
		public @Nullable ItemStackRenderState extractArgument(ItemStack stack) {
			return null;
		}
	}

	public static class ArmPoseTransformer implements IArmPoseTransformer {
		@Override
		public void applyTransform(HumanoidModel<?> model, HumanoidRenderState entity, HumanoidArm arm) {
			ItemStack stack = entity.getUseItemStackForArm(arm);
			ClientLevel level = Minecraft.getInstance().level;
			if (level != null && stack.has(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get())) {
				long time = stack.get(ModDataComponents.SKILLET_FLIP_TIMESTAMP.get());
				float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
				float animation = ((level.getGameTime() - time) + partialTicks) / SkilletItem.FLIP_TIME;
				animation = Mth.clamp(animation, 0, 1);

				if (arm == HumanoidArm.LEFT) {
					model.leftArm.xRot = (-Mth.sin(animation * Mth.TWO_PI) * 15 - 20) * (float) (Math.PI / 180.0);
				} else {
					model.rightArm.xRot = (-Mth.sin(animation * Mth.TWO_PI) * 15 - 20) * (float) (Math.PI / 180.0);
				}
            }
		}
	}
}
