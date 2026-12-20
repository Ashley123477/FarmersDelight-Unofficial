package vectorwing.farmersdelight.data;

import com.google.common.collect.Sets;
import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.*;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.*;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class BlockStates extends ModelProvider
{
	private static final int DEFAULT_ANGLE_OFFSET = 180;

	private static final TextureSlot HANDLE = TextureSlot.create("handle");
	private static final TextureSlot INNER = TextureSlot.create("inner");
	private static final TextureSlot ROPE_SIDE = TextureSlot.create("rope_side");
	private static final TextureSlot ROPE_TOP = TextureSlot.create("rope_top");

	private final Set<Identifier> createdModels = new HashSet<>();
	private Consumer<BlockModelDefinitionGenerator> blockStateOutput;
	private BiConsumer<Identifier, ModelInstance> modelOutput;

	public BlockStates(PackOutput output) {
		super(output, FarmersDelight.MODID);
	}

	@Override
	protected Stream<Holder<Item>> getKnownItems() {
		return Stream.empty();
	}

	@Override
	public String getName() {
		return "Block States - " + FarmersDelight.MODID;
	}

	@Override
	protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
		this.createdModels.clear();
		this.blockStateOutput = blockModels.blockStateOutput;
		this.modelOutput = blockModels.modelOutput;

		simpleBlock(ModBlocks.SAFETY_NET.get());
		simpleBlock(ModBlocks.CANVAS_RUG.get());

		riceBagBlock(ModBlocks.RICE_BAG.get());
		customDirectionalBlock(ModBlocks.WOODEN_BASKET.get(), basketModel(ModBlocks.WOODEN_BASKET.get()));
		customDirectionalBlock(ModBlocks.BAMBOO_BASKET.get(), basketModel(ModBlocks.BAMBOO_BASKET.get()));
		customDirectionalBlock(ModBlocks.RICE_BALE.get(), cubeBottomTopModel(blockName(ModBlocks.RICE_BALE.get()),
				blockName(ModBlocks.RICE_BALE.get()) + "_bottom", blockName(ModBlocks.RICE_BALE.get()) + "_side", blockName(ModBlocks.RICE_BALE.get()) + "_top"));
		horizontalBlock(ModBlocks.CUTTING_BOARD.get(), blockLocation(ModBlocks.CUTTING_BOARD.get()));

		horizontalBlock(ModBlocks.HALF_TATAMI_MAT.get(), resourceFDBlock("tatami_mat_half"));

		stageBlock(ModBlocks.BROWN_MUSHROOM_COLONY.get(), MushroomColonyBlock.COLONY_AGE);
		stageBlock(ModBlocks.RED_MUSHROOM_COLONY.get(), MushroomColonyBlock.COLONY_AGE);

		customStageBlock(ModBlocks.CABBAGE_CROP.get(), cropCrossTemplate(), TextureSlot.CROSS, CabbageBlock.AGE, List.of());
		customStageBlock(ModBlocks.ONION_CROP.get(), ModelTemplates.CROP, TextureSlot.CROP, OnionBlock.AGE, List.of(0, 0, 1, 1, 2, 2, 2, 3));
		customStageBlock(ModBlocks.BUDDING_TOMATO_CROP.get(), cropCrossTemplate(), TextureSlot.CROSS, BuddingTomatoBlock.AGE, List.of(0, 1, 2, 3, 3));
		tomatoBlock(ModBlocks.TOMATO_CROP.get(), TomatoBlock.VINE_AGE, TomatoBlock.ROPELOGGED);
		ropedTomatoBlock(ModBlocks.TOMATO_CROP_ON_ROPE.get(), TomatoBlock.VINE_AGE);
		riceRootBlock(ModBlocks.RICE_CROP.get());
		stageBlock(ModBlocks.RICE_CROP_PANICLES.get(), RicePaniclesBlock.RICE_AGE);

		crateBlock(ModBlocks.CARROT_CRATE.get(), "carrot");
		crateBlock(ModBlocks.POTATO_CRATE.get(), "potato");
		crateBlock(ModBlocks.BEETROOT_CRATE.get(), "beetroot");
		crateBlock(ModBlocks.CABBAGE_CRATE.get(), "cabbage");
		crateBlock(ModBlocks.TOMATO_CRATE.get(), "tomato");
		crateBlock(ModBlocks.ONION_CRATE.get(), "onion");

		axisBlock((RotatedPillarBlock) ModBlocks.STRAW_BALE.get());

		organicCompostBlock(ModBlocks.ORGANIC_COMPOST.get());
		cubeRandomRotation(ModBlocks.RICH_SOIL.get());
		farmlandBlock(ModBlocks.RICH_SOIL_FARMLAND.get(), ModBlocks.RICH_SOIL.get());

		ropeBlock(ModBlocks.ROPE.get());
		ropeFenceBlock(ModBlocks.ROPE_FENCE.get());

		ropeFenceGateBlock(ModBlocks.ROPE_FENCE_GATE.get());
		fullTatamiMatBlock(ModBlocks.FULL_TATAMI_MAT.get());
		tatamiBlock(ModBlocks.TATAMI.get());

		cabinetBlock(ModBlocks.OAK_CABINET.get(), "oak");
		cabinetBlock(ModBlocks.BIRCH_CABINET.get(), "birch");
		cabinetBlock(ModBlocks.SPRUCE_CABINET.get(), "spruce");
		cabinetBlock(ModBlocks.JUNGLE_CABINET.get(), "jungle");
		cabinetBlock(ModBlocks.ACACIA_CABINET.get(), "acacia");
		cabinetBlock(ModBlocks.DARK_OAK_CABINET.get(), "dark_oak");
		cabinetBlock(ModBlocks.MANGROVE_CABINET.get(), "mangrove");
		cabinetBlock(ModBlocks.CHERRY_CABINET.get(), "cherry");
		cabinetBlock(ModBlocks.BAMBOO_CABINET.get(), "bamboo");
		cabinetBlock(ModBlocks.CRIMSON_CABINET.get(), "crimson");
		cabinetBlock(ModBlocks.WARPED_CABINET.get(), "warped");

		pieBlock(ModBlocks.APPLE_PIE.get());
		customPieBlock(ModBlocks.CHOCOLATE_PIE.get());
		pieBlock(ModBlocks.SWEET_BERRY_CHEESECAKE.get());
		pieBlock(ModBlocks.PUMPKIN_PIE.get());

		feastBlock((FeastBlock) ModBlocks.STUFFED_PUMPKIN_BLOCK.get());
		feastBlock((FeastBlock) ModBlocks.ROAST_CHICKEN_BLOCK.get());
		feastBlock((FeastBlock) ModBlocks.HONEY_GLAZED_HAM_BLOCK.get());
		feastBlock((FeastBlock) ModBlocks.SHEPHERDS_PIE_BLOCK.get());
		feastBlock((FeastBlock) ModBlocks.GLEAMING_SALAD_BLOCK.get());
		feastBlock((FeastBlock) ModBlocks.RICE_ROLL_MEDLEY_BLOCK.get());

		wildCropBlock(ModBlocks.SANDY_SHRUB.get());
		wildCropBlock(ModBlocks.WILD_BEETROOTS.get());
		wildCropBlock(ModBlocks.WILD_CABBAGES.get());
		wildCropBlock(ModBlocks.WILD_POTATOES.get());
		wildCropBlock(ModBlocks.WILD_TOMATOES.get());
		wildCropBlock(ModBlocks.WILD_CARROTS.get());
		wildCropBlock(ModBlocks.WILD_ONIONS.get());
		doublePlantBlock(ModBlocks.WILD_RICE.get());

		cookingPotBlock(ModBlocks.COOKING_POT.get());
		skilletBlock(ModBlocks.SKILLET.get());
		stoveBlock(ModBlocks.STOVE.get());

		Set<Block> canvasSigns = Sets.newHashSet(
				// Standard
				ModBlocks.CANVAS_SIGN.get(),
				ModBlocks.HANGING_CANVAS_SIGN.get(),
				ModBlocks.WHITE_CANVAS_SIGN.get(),
				ModBlocks.WHITE_HANGING_CANVAS_SIGN.get(),
				ModBlocks.ORANGE_CANVAS_SIGN.get(),
				ModBlocks.ORANGE_HANGING_CANVAS_SIGN.get(),
				ModBlocks.MAGENTA_CANVAS_SIGN.get(),
				ModBlocks.MAGENTA_HANGING_CANVAS_SIGN.get(),
				ModBlocks.LIGHT_BLUE_CANVAS_SIGN.get(),
				ModBlocks.LIGHT_BLUE_HANGING_CANVAS_SIGN.get(),
				ModBlocks.YELLOW_CANVAS_SIGN.get(),
				ModBlocks.YELLOW_HANGING_CANVAS_SIGN.get(),
				ModBlocks.LIME_CANVAS_SIGN.get(),
				ModBlocks.LIME_HANGING_CANVAS_SIGN.get(),
				ModBlocks.PINK_CANVAS_SIGN.get(),
				ModBlocks.PINK_HANGING_CANVAS_SIGN.get(),
				ModBlocks.GRAY_CANVAS_SIGN.get(),
				ModBlocks.GRAY_HANGING_CANVAS_SIGN.get(),
				ModBlocks.LIGHT_GRAY_CANVAS_SIGN.get(),
				ModBlocks.LIGHT_GRAY_HANGING_CANVAS_SIGN.get(),
				ModBlocks.CYAN_CANVAS_SIGN.get(),
				ModBlocks.CYAN_HANGING_CANVAS_SIGN.get(),
				ModBlocks.PURPLE_CANVAS_SIGN.get(),
				ModBlocks.PURPLE_HANGING_CANVAS_SIGN.get(),
				ModBlocks.BLUE_CANVAS_SIGN.get(),
				ModBlocks.BLUE_HANGING_CANVAS_SIGN.get(),
				ModBlocks.BROWN_CANVAS_SIGN.get(),
				ModBlocks.BROWN_HANGING_CANVAS_SIGN.get(),
				ModBlocks.GREEN_CANVAS_SIGN.get(),
				ModBlocks.GREEN_HANGING_CANVAS_SIGN.get(),
				ModBlocks.RED_CANVAS_SIGN.get(),
				ModBlocks.RED_HANGING_CANVAS_SIGN.get(),
				ModBlocks.BLACK_CANVAS_SIGN.get(),
				ModBlocks.BLACK_HANGING_CANVAS_SIGN.get(),
				// Wall
				ModBlocks.CANVAS_WALL_SIGN.get(),
				ModBlocks.HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.WHITE_CANVAS_WALL_SIGN.get(),
				ModBlocks.WHITE_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.ORANGE_CANVAS_WALL_SIGN.get(),
				ModBlocks.ORANGE_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.MAGENTA_CANVAS_WALL_SIGN.get(),
				ModBlocks.MAGENTA_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.LIGHT_BLUE_CANVAS_WALL_SIGN.get(),
				ModBlocks.LIGHT_BLUE_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.YELLOW_CANVAS_WALL_SIGN.get(),
				ModBlocks.YELLOW_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.LIME_CANVAS_WALL_SIGN.get(),
				ModBlocks.LIME_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.PINK_CANVAS_WALL_SIGN.get(),
				ModBlocks.PINK_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.GRAY_CANVAS_WALL_SIGN.get(),
				ModBlocks.GRAY_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.LIGHT_GRAY_CANVAS_WALL_SIGN.get(),
				ModBlocks.LIGHT_GRAY_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.CYAN_CANVAS_WALL_SIGN.get(),
				ModBlocks.CYAN_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.PURPLE_CANVAS_WALL_SIGN.get(),
				ModBlocks.PURPLE_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.BLUE_CANVAS_WALL_SIGN.get(),
				ModBlocks.BLUE_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.BROWN_CANVAS_WALL_SIGN.get(),
				ModBlocks.BROWN_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.GREEN_CANVAS_WALL_SIGN.get(),
				ModBlocks.GREEN_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.RED_CANVAS_WALL_SIGN.get(),
				ModBlocks.RED_HANGING_CANVAS_WALL_SIGN.get(),
				ModBlocks.BLACK_CANVAS_WALL_SIGN.get(),
				ModBlocks.BLACK_HANGING_CANVAS_WALL_SIGN.get());

		for (Block sign : canvasSigns) {
			this.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(sign, BlockModelGenerators.plainVariant(blockLocation(ModBlocks.CANVAS_SIGN.get()))));
		}
	}

	public void cookingPotBlock(Block block) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(CookingPotBlock.FACING, CookingPotBlock.SUPPORT).generate((facing, support) -> {
					String supportSuffix = switch (support) {
						case NONE -> "";
						case TRAY -> "_tray";
						case HANDLE -> "_handle";
					};
					return rotated(resourceFDBlock(name + supportSuffix), facing, DEFAULT_ANGLE_OFFSET);
				})));
	}

	public void skilletBlock(Block block) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(SkilletBlock.FACING, SkilletBlock.SUPPORT).generate((facing, support) ->
						rotated(resourceFDBlock(name + (support ? "_tray" : "")), facing, DEFAULT_ANGLE_OFFSET))));
	}

	public void stoveBlock(Block block) {
		String name = blockName(block);
		Identifier unlit = orientableWithBottomModel(name, "");
		Identifier lit = orientableWithBottomModel(name, "_on");
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(AbstractStoveBlock.FACING, AbstractStoveBlock.LIT).generate((facing, isLit) ->
						rotated(isLit ? lit : unlit, facing, DEFAULT_ANGLE_OFFSET))));
	}

	public void ropeBlock(Block block) {
		this.blockStateOutput.accept(MultiPartGenerator.multiPart(block)
				.with(BlockModelGenerators.plainVariant(resourceFDBlock("rope_post")))
				.with(BlockModelGenerators.condition(RopeBlock.TIED_TO_BELL, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_bell_tie")))
				.with(BlockModelGenerators.condition(RopeBlock.NORTH, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_side")))
				.with(BlockModelGenerators.condition(RopeBlock.EAST, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_side")).with(BlockModelGenerators.Y_ROT_90))
				.with(BlockModelGenerators.condition(RopeBlock.SOUTH, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_side_alt")))
				.with(BlockModelGenerators.condition(RopeBlock.WEST, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_side_alt")).with(BlockModelGenerators.Y_ROT_90)));
	}

	public void ropeFenceBlock(Block block) {
		this.blockStateOutput.accept(MultiPartGenerator.multiPart(block)
				.with(BlockModelGenerators.plainVariant(resourceFDBlock("rope_fence_post")))
				.with(BlockModelGenerators.condition(RopeFenceBlock.NORTH, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_fence_side")))
				.with(BlockModelGenerators.condition(RopeFenceBlock.EAST, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_fence_side")).with(BlockModelGenerators.Y_ROT_90))
				.with(BlockModelGenerators.condition(RopeFenceBlock.SOUTH, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_fence_side_alt")))
				.with(BlockModelGenerators.condition(RopeFenceBlock.WEST, true), BlockModelGenerators.plainVariant(resourceFDBlock("rope_fence_side_alt")).with(BlockModelGenerators.Y_ROT_90)));
	}

	public void ropeFenceGateBlock(Block block) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(FenceGateBlock.FACING, FenceGateBlock.IN_WALL, FenceGateBlock.OPEN)
						.generate((facing, inWall, open) -> {
							String wallInfix = inWall ? "_wall" : "";
							return rotated(resourceFDBlock(name + wallInfix + (open ? "_open" : "")), facing, 0);
						})));
	}

	public void fullTatamiMatBlock(Block block) {
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(TatamiMatBlock.PART, TatamiMatBlock.FACING).generate((part, facing) ->
						rotated(resourceFDBlock("tatami_mat_" + part.getSerializedName()), facing, 0))));
	}

	public void tatamiBlock(Block block) {
		Identifier notPaired = cubeAllModel(blockName(block) + "_half", "tatami_mat_half");
		Identifier even = resourceFDBlock("tatami_even");
		Identifier odd = resourceFDBlock("tatami_odd");
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(TatamiBlock.FACING, TatamiBlock.PAIRED).generate((facing, paired) -> {
					Quadrant x = facing == Direction.DOWN ? Quadrant.R180 : facing.getAxis().isHorizontal() ? Quadrant.R90 : Quadrant.R0;
					Quadrant y = facing.getAxis().isVertical() ? Quadrant.R0 : quadrant((int) facing.toYRot() + DEFAULT_ANGLE_OFFSET);
					Identifier model = paired ? facing.get3DDataValue() % 2 == 0 ? even : odd : notPaired;
					return BlockModelGenerators.variant(BlockModelGenerators.plainModel(model).withXRot(x).withYRot(y));
				})));
	}

	public void organicCompostBlock(Block block) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(OrganicCompostBlock.COMPOSTING).generate(composting ->
						BlockModelGenerators.createRotatedVariants(BlockModelGenerators.plainModel(cubeAllModel(name + "_stage" + composting / 2))))));
	}

	public void farmlandBlock(Block farmlandBlock, Block dirtBlock) {
		String farmlandName = blockName(farmlandBlock);
		String dirtName = blockName(dirtBlock);
		Identifier dry = farmlandModel(farmlandName, dirtName, false);
		Identifier moist = farmlandModel(farmlandName, dirtName, true);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(farmlandBlock)
				.with(PropertyDispatch.initial(RichSoilFarmlandBlock.MOISTURE).generate(moisture ->
						BlockModelGenerators.plainVariant(moisture == 7 ? moist : dry))));
	}

	public void customDirectionalBlock(Block block, Identifier model) {
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(BlockStateProperties.FACING).generate(facing -> {
					Quadrant x = facing == Direction.DOWN ? Quadrant.R180 : facing.getAxis().isHorizontal() ? Quadrant.R90 : Quadrant.R0;
					Quadrant y = facing.getAxis().isVertical() ? Quadrant.R0 : quadrant((int) facing.toYRot() + DEFAULT_ANGLE_OFFSET);
					return BlockModelGenerators.variant(BlockModelGenerators.plainModel(model).withXRot(x).withYRot(y));
				})));
	}

	public void horizontalBlock(Block block, Identifier model) {
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(BlockStateProperties.HORIZONTAL_FACING)
						.generate(facing -> rotated(model, facing, DEFAULT_ANGLE_OFFSET))));
	}

	public void stageBlock(Block block, IntegerProperty ageProperty) {
		customStageBlock(block, ModelTemplates.CROSS, TextureSlot.CROSS, ageProperty, List.of());
	}

	public void customStageBlock(Block block, ModelTemplate template, TextureSlot textureKey, IntegerProperty ageProperty, List<Integer> suffixes) {
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(ageProperty).generate(age -> {
					String stageName = blockName(block) + "_stage";
					stageName += suffixes.isEmpty() ? age : suffixes.get(Math.min(suffixes.size(), age));
					return BlockModelGenerators.plainVariant(createModel(resourceFDBlock(stageName), template,
							TextureMapping.singleSlot(textureKey, texture(stageName))));
				})));
	}

	public void riceRootBlock(Block block) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(RiceBlock.AGE, RiceBlock.SUPPORTING).generate((age, supporting) -> {
					String stageName = supporting && age == 3 ? name + "_supporting" : name + "_stage" + age;
					return BlockModelGenerators.plainVariant(crossModel(stageName));
				})));
	}

	public void tomatoBlock(Block block, IntegerProperty ageProperty, BooleanProperty ropeloggedProperty) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(ageProperty, ropeloggedProperty).generate((age, ropelogged) -> {
					String stageName = name + "_stage" + age;
					return BlockModelGenerators.plainVariant(ropelogged
							? modelCropWithRope(name + "_old_stage" + age, "tomatoes_coiled_rope")
							: createModel(resourceFDBlock(stageName), cropCrossTemplate(), TextureMapping.singleSlot(TextureSlot.CROSS, texture(stageName))));
				})));
	}

	public void ropedTomatoBlock(Block block, IntegerProperty ageProperty) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(ageProperty).generate(age ->
						BlockModelGenerators.plainVariant(modelCropWithRope(name + "_stage" + age, "tomatoes_coiled_rope")))));
	}

	public void wildCropBlock(Block block) {
		String name = blockName(block);
		Identifier model = createModel(blockLocation(block), ModelTemplates.CROSS, TextureMapping.cross(texture(name)));
		this.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
	}

	public void crateBlock(Block block, String cropName) {
		Identifier model = cubeBottomTopModel(blockName(block), "crate_bottom", cropName + "_crate_side", cropName + "_crate_top");
		this.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
	}

	public void cabinetBlock(Block block, String woodType) {
		String name = blockName(block);
		Identifier closed = orientableModel(name, woodType, "");
		Identifier open = orientableModel(name, woodType, "_open");
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(CabinetBlock.FACING, CabinetBlock.OPEN).generate((facing, opened) ->
						rotated(opened ? open : closed, facing, DEFAULT_ANGLE_OFFSET))));
	}

	public void feastBlock(FeastBlock block) {
		String name = blockName(block);
		IntegerProperty servingsProperty = block.getServingsProperty();
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(FeastBlock.FACING, servingsProperty).generate((facing, servings) -> {
					String suffix = "_stage" + (block.getMaxServings() - servings);

					if (servings == 0) {
						suffix = block.hasLeftovers ? "_leftovers" : "_stage" + (servingsProperty.getPossibleValues().size() - 2);
					}

					return rotated(resourceFDBlock(name + suffix), facing, DEFAULT_ANGLE_OFFSET);
				})));
	}

	public void doublePlantBlock(Block block) {
		String name = blockName(block);
		Identifier bottom = crossModel(name + "_bottom");
		Identifier top = crossModel(name + "_top");
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(DoublePlantBlock.HALF).generate(half ->
						BlockModelGenerators.plainVariant(half == DoubleBlockHalf.LOWER ? bottom : top))));
	}

	/**
	 * Creates blockstates for a pie whose model is based on the pie template.
	 */
	public void pieBlock(Block block) {
		String name = blockName(block);
		Identifier whole = pieModel(name);
		Map<Integer, Identifier> slices = new HashMap<>();
		for (int bites = 1; bites <= 3; bites++) {
			slices.put(bites, pieSliceModel(name, bites));
		}
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(PieBlock.BITES, PieBlock.FACING).generate((bites, facing) ->
						rotated(bites > 0 ? slices.get(bites) : whole, facing, DEFAULT_ANGLE_OFFSET))));
	}

	/**
	 * Creates blockstates for a pie whose model is custom, in an existing file.
	 */
	public void customPieBlock(Block block) {
		String name = blockName(block);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(PieBlock.BITES, PieBlock.FACING).generate((bites, facing) ->
						rotated(resourceFDBlock(name + (bites > 0 ? "_slice" + bites : "")), facing, DEFAULT_ANGLE_OFFSET))));
	}

	// Model Functions --------------------------

	public void riceBagBlock(Block block) {
		String name = blockName(block);
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.PARTICLE, texture(name + "_top"))
				.put(TextureSlot.DOWN, texture(name + "_bottom"))
				.put(TextureSlot.UP, texture(name + "_top"))
				.put(TextureSlot.NORTH, texture(name + "_side_tied"))
				.put(TextureSlot.SOUTH, texture(name + "_side_tied"))
				.put(TextureSlot.EAST, texture(name + "_side"))
				.put(TextureSlot.WEST, texture(name + "_side"));
		Identifier model = createModel(blockLocation(block), ModelTemplates.CUBE, mapping);
		this.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
	}

	public void cubeRandomRotation(Block block) {
		Identifier model = cubeAllModel(blockName(block), blockName(block));
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.createRotatedVariants(BlockModelGenerators.plainModel(model))));
	}

	public void axisBlock(RotatedPillarBlock block) {
		String name = blockName(block);
		TextureMapping mapping = TextureMapping.column(texture(name + "_side"), texture(name + "_end"));
		Identifier upright = createModel(blockLocation(block), ModelTemplates.CUBE_COLUMN, mapping);
		Identifier horizontal = createModel(resourceFDBlock(name + "_horizontal"), ModelTemplates.CUBE_COLUMN_HORIZONTAL, mapping);
		this.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
				.with(PropertyDispatch.initial(RotatedPillarBlock.AXIS).generate(axis -> switch (axis) {
					case X -> BlockModelGenerators.variant(BlockModelGenerators.plainModel(horizontal).withXRot(Quadrant.R90).withYRot(Quadrant.R90));
					case Y -> BlockModelGenerators.plainVariant(upright);
					case Z -> BlockModelGenerators.variant(BlockModelGenerators.plainModel(horizontal).withXRot(Quadrant.R90));
				})));
	}

	private Identifier basketModel(Block block) {
		String name = blockName(block);
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.BOTTOM, texture(name + "_bottom"))
				.put(HANDLE, texture(name + "_handle"))
				.put(TextureSlot.SIDE, texture(name + "_side"))
				.put(TextureSlot.TOP, texture(name + "_top"));
		return createModel(blockLocation(block), fdTemplate("template_basket", TextureSlot.BOTTOM, HANDLE, TextureSlot.SIDE, TextureSlot.TOP), mapping);
	}

	private Identifier cubeBottomTopModel(String name, String bottom, String side, String top) {
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.BOTTOM, texture(bottom))
				.put(TextureSlot.SIDE, texture(side))
				.put(TextureSlot.TOP, texture(top));
		return createModel(resourceFDBlock(name), ModelTemplates.CUBE_BOTTOM_TOP, mapping);
	}

	private Identifier orientableModel(String name, String woodType, String suffix) {
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.FRONT, texture(woodType + "_cabinet_front" + suffix))
				.put(TextureSlot.SIDE, texture(woodType + "_cabinet_side"))
				.put(TextureSlot.TOP, texture(woodType + "_cabinet_top"));
		return createModel(resourceFDBlock(name + suffix), ModelTemplates.CUBE_ORIENTABLE, mapping);
	}

	private Identifier orientableWithBottomModel(String name, String suffix) {
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.BOTTOM, texture(name + "_bottom"))
				.put(TextureSlot.FRONT, texture(name + "_front" + suffix))
				.put(TextureSlot.SIDE, texture(name + "_side"))
				.put(TextureSlot.TOP, texture(name + "_top" + suffix));
		return createModel(resourceFDBlock(name + suffix), ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM, mapping);
	}

	private Identifier cubeAllModel(String name) {
		return cubeAllModel(name, name);
	}

	private Identifier cubeAllModel(String name, String textureName) {
		return createModel(resourceFDBlock(name), ModelTemplates.CUBE_ALL, TextureMapping.cube(texture(textureName)));
	}

	private Identifier crossModel(String name) {
		return createModel(resourceFDBlock(name), ModelTemplates.CROSS, TextureMapping.cross(texture(name)));
	}

	private static ModelTemplate cropCrossTemplate() {
		return fdTemplate("template_crop_cross", TextureSlot.CROSS);
	}

	private Identifier modelCropWithRope(String name, String ropeSideTextureName) {
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.CROP, texture(name))
				.put(ROPE_SIDE, texture(ropeSideTextureName))
				.put(ROPE_TOP, texture("rope_top"));
		return createModel(resourceFDBlock(name), fdTemplate("template_crop_with_rope", TextureSlot.CROP, ROPE_SIDE, ROPE_TOP), mapping);
	}

	private Identifier pieModel(String name) {
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.BOTTOM, texture("pie_bottom"))
				.put(TextureSlot.SIDE, texture("pie_side"))
				.put(TextureSlot.TOP, texture(name + "_top"));
		return createModel(resourceFDBlock(name), fdTemplate("template_pie", TextureSlot.BOTTOM, TextureSlot.SIDE, TextureSlot.TOP), mapping);
	}

	private Identifier pieSliceModel(String name, int bites) {
		String sliceName = name + "_slice" + bites;
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.BOTTOM, texture("pie_bottom"))
				.put(INNER, texture(name + "_inner"))
				.put(TextureSlot.SIDE, texture("pie_side"))
				.put(TextureSlot.TOP, texture(name + "_top"));
		return createModel(resourceFDBlock(sliceName), fdTemplate("template_pie_slice" + bites, TextureSlot.BOTTOM, INNER, TextureSlot.SIDE, TextureSlot.TOP), mapping);
	}

	private Identifier farmlandModel(String farmlandName, String dirtName, boolean moist) {
		String modelName = farmlandName + (moist ? "_moist" : "");
		TextureMapping mapping = new TextureMapping()
				.put(TextureSlot.BOTTOM, texture(dirtName))
				.put(TextureSlot.SIDE, texture(moist ? modelName + "_side" : dirtName))
				.put(TextureSlot.TOP, texture(modelName));
		return createModel(resourceFDBlock(modelName), fdTemplate("template_farmland_custom", TextureSlot.BOTTOM, TextureSlot.SIDE, TextureSlot.TOP), mapping);
	}

	// Helpers --------------------------

	private void simpleBlock(Block block) {
		this.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(blockLocation(block))));
	}

	private MultiVariant rotated(Identifier model, Direction facing, int offset) {
		return BlockModelGenerators.variant(BlockModelGenerators.plainModel(model).withYRot(quadrant((int) facing.toYRot() + offset)));
	}

	private Identifier createModel(Identifier target, ModelTemplate template, TextureMapping mapping) {
		if (this.createdModels.add(target)) {
			template.create(target, mapping, this.modelOutput);
		}
		return target;
	}

	private static Quadrant quadrant(int degrees) {
		return switch (((degrees % 360) + 360) % 360) {
			case 90 -> Quadrant.R90;
			case 180 -> Quadrant.R180;
			case 270 -> Quadrant.R270;
			default -> Quadrant.R0;
		};
	}

	private static ModelTemplate fdTemplate(String name, TextureSlot... requiredSlots) {
		return new ModelTemplate(Optional.of(resourceFDBlock(name)), Optional.empty(), requiredSlots);
	}

	private static String blockName(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block).getPath();
	}

	private static Identifier blockLocation(Block block) {
		return ModelLocationUtils.getModelLocation(block);
	}

	public static Identifier resourceFDBlock(String path) {
		return Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "block/" + path);
	}

	private static Material texture(String path) {
		return new Material(resourceFDBlock(path));
	}
}