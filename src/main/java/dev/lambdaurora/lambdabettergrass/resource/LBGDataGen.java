/*
 * Copyright © 2025 LambdAurora <email@lambdaurora.dev>
 *
 * This file is part of LambdaBetterGrass.
 *
 * Licensed under the Lambda License. For more information,
 * see the LICENSE file.
 */

package dev.lambdaurora.lambdabettergrass.resource;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * The data generator of LambdaBetterGrass.
 *
 * @author LambdAurora
 * @version 2.4.0
 * @since 2.0.0
 */
public final class LBGDataGen implements DataGeneratorEntrypoint {
	private static final Identifier BARS_DATA = Identifier.withDefaultNamespace("bettergrass/data/bars");
	private static final Identifier BED_DATA = Identifier.withDefaultNamespace("bettergrass/data/bed");
	private static final Identifier BUTTON_DATA = Identifier.withDefaultNamespace("bettergrass/data/button");
	private static final Identifier CAKE_DATA = Identifier.withDefaultNamespace("bettergrass/data/cake");
	private static final Identifier CANDLE_DATA = Identifier.withDefaultNamespace("bettergrass/data/candle");
	private static final Identifier CHAIN_DATA = Identifier.withDefaultNamespace("bettergrass/data/chain");
	private static final Identifier COPPER_CHEST = Identifier.withDefaultNamespace("bettergrass/data/copper_chest");
	private static final Identifier COPPER_GOLEM_STATUE = Identifier.withDefaultNamespace("bettergrass/data/copper_golem_statue");
	private static final Identifier FLOWER_DATA = Identifier.withDefaultNamespace("bettergrass/data/flower");
	private static final Identifier FLOWER_BED_DATA = Identifier.withDefaultNamespace("bettergrass/data/flower_bed");
	private static final Identifier FLOWER_POT_DATA = Identifier.withDefaultNamespace("bettergrass/data/flower_pot");
	private static final Identifier GLASS_PANE_DATA = Identifier.withDefaultNamespace("bettergrass/data/glass_pane");
	private static final Identifier LANTERN_DATA = Identifier.withDefaultNamespace("bettergrass/data/lantern");
	private static final Identifier LIGHTNING_ROD_DATA = Identifier.withDefaultNamespace("bettergrass/data/lightning_rod");
	private static final Identifier TORCH_DATA = Identifier.withDefaultNamespace("bettergrass/data/torch");

	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		var pack = fabricDataGenerator.createPack();

		pack.addProvider(LayerDataProvider::new);
	}

	private static final class LayerDataProvider implements DataProvider {
		private final PackOutput.PathProvider pathProvider;
		private final CompletableFuture<HolderLookup.Provider> registryProvider;

		public LayerDataProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registryProvider) {
			this.pathProvider = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "bettergrass");
			this.registryProvider = registryProvider;
		}

		@Override
		public String getName() {
			return "lambdabettergrass:layer_data_provider";
		}

		@Override
		public CompletableFuture<?> run(CachedOutput cachedOutput) {
			return this.registryProvider.thenCompose(provider -> {
				final var context = new Context();
				provider.lookupOrThrow(Registries.BLOCK).listElements()
						.filter(Holder::isBound)
						.forEach(entry -> {
							final var id = entry.key().identifier();
							final var block = entry.value();

							if (block instanceof StainedGlassPaneBlock) {
								context.addWaterloggedSimpleLayerState(id, GLASS_PANE_DATA);
							} else if (block instanceof IronBarsBlock && !id.getPath().contains("glass")) {
								context.addWaterloggedSimpleLayerState(id, BARS_DATA);
							} else if (block instanceof BedBlock) {
								context.addSimpleLayerState(id, BED_DATA);
							} else if (block instanceof ButtonBlock) {
								context.addSimpleLayerState(id, BUTTON_DATA);
							} else if (block instanceof CakeBlock || block instanceof CandleCakeBlock) {
								context.addSimpleLayerState(id, CAKE_DATA);
							} else if (block instanceof CandleBlock) {
								context.addWaterloggedSimpleLayerState(id, CANDLE_DATA);
							} else if (block instanceof ChainBlock) {
								context.addWaterloggedSimpleLayerState(id, CHAIN_DATA);
							} else if (block instanceof CopperChestBlock) {
								context.addWaterloggedSimpleLayerState(id, COPPER_CHEST);
							} else if (block instanceof CopperGolemStatueBlock) {
								context.addWaterloggedSimpleLayerState(id, COPPER_GOLEM_STATUE);
							} else if (block instanceof FlowerBlock || block instanceof TallFlowerBlock) {
								context.addSimpleLayerState(id, FLOWER_DATA);
							} else if (block instanceof FlowerBedBlock) {
								context.addSimpleLayerState(id, FLOWER_BED_DATA);
							} else if (block instanceof FlowerPotBlock) {
								context.addSimpleLayerState(id, FLOWER_POT_DATA);
							} else if (block instanceof LanternBlock) {
								context.addWaterloggedSimpleLayerState(id, LANTERN_DATA);
							} else if (block instanceof LightningRodBlock) {
								context.addWaterloggedSimpleLayerState(id, LIGHTNING_ROD_DATA);
							} else if (block instanceof BaseTorchBlock) {
								context.addSimpleLayerState(id, TORCH_DATA);
							} else if (block instanceof DoorBlock
									|| block instanceof FenceGateBlock
									|| block instanceof NetherFungusBlock
									|| block instanceof MushroomBlock
									|| block instanceof SaplingBlock
									|| block instanceof TallGrassBlock
									|| block instanceof ShelfMushroomBlock) {
								context.addEmptyLayerData(id);
								context.addSimpleLayerState(id, id.withPrefix("bettergrass/data/"));
							} else if (block instanceof TrapDoorBlock) {
								context.addEmptyLayerData(id);
								context.addLayerStateWithSimpleCondition(id, "half=top,waterlogged=false");
							} else if (block instanceof BaseCoralPlantTypeBlock
									|| block instanceof ChestBlock
									|| block instanceof FenceBlock
									|| block instanceof ShelfBlock
									|| block instanceof WallBlock
									|| block instanceof AbstractCrystalClusterBlock) {
								context.addEmptyLayerData(id);
								context.addWaterloggedSimpleLayerState(id);
							}
						});

				return CompletableFuture.allOf(
						context.sources.entrySet().stream()
								.map(entry ->
										saveStable(cachedOutput, entry.getValue(), this.pathProvider.json(entry.getKey()))
								)
								.toArray(CompletableFuture[]::new)
				);
			});
		}
	}

	private static final class Context {
		private static final JsonObject EMPTY = new JsonObject();
		private final Map<Identifier, JsonElement> sources = new HashMap<>();

		public void addData(Identifier id, JsonElement jsonElement) {
			this.sources.put(id.withPrefix("data/"), jsonElement);
		}

		public void addEmptyLayerData(Identifier id) {
			this.addData(id, EMPTY);
		}

		public void addState(Identifier id, JsonElement jsonElement) {
			this.sources.put(id.withPrefix("states/"), jsonElement);
		}

		public void addSimpleLayerState(Identifier id, Identifier data) {
			var json = new JsonObject();
			json.addProperty("type", "layer");
			json.addProperty("data", data.toString());
			this.addState(id, json);
		}

		public void addLayerStateWithSimpleCondition(Identifier id, String condition) {
			this.addLayerStateWithSimpleCondition(id, id.withPrefix("bettergrass/data/"), condition);
		}

		public void addLayerStateWithSimpleCondition(Identifier id, Identifier dataId, String condition) {
			var state = new JsonObject();
			state.addProperty("type", "layer");
			var variants = new JsonObject();
			state.add("variants", variants);
			var variant = new JsonObject();
			variants.add(condition, variant);
			variant.addProperty("data", dataId.toString());
			this.addState(id, state);
		}

		public void addWaterloggedSimpleLayerState(Identifier id) {
			this.addLayerStateWithSimpleCondition(id, "waterlogged=false");
		}

		public void addWaterloggedSimpleLayerState(Identifier id, Identifier dataId) {
			this.addLayerStateWithSimpleCondition(id, dataId, "waterlogged=false");
		}
	}

	@SuppressWarnings("UnstableApiUsage")
	static CompletableFuture<?> saveStable(CachedOutput cachedOutput, JsonElement jsonElement, Path path) {
		return CompletableFuture.runAsync(() -> {
			try {
				var byteArrayOutputStream = new ByteArrayOutputStream();
				var hashingOutputStream = new HashingOutputStream(Hashing.sha256(), byteArrayOutputStream);

				try (var jsonWriter = new JsonWriter(new OutputStreamWriter(hashingOutputStream, StandardCharsets.UTF_8))) {
					jsonWriter.setSerializeNulls(false);
					jsonWriter.setIndent("\t");
					GsonHelper.writeValue(jsonWriter, jsonElement, DataProvider.KEY_COMPARATOR);
				}

				hashingOutputStream.write('\n');
				cachedOutput.writeIfNeeded(path, byteArrayOutputStream.toByteArray(), hashingOutputStream.hash());
			} catch (IOException e) {
				DataProvider.LOGGER.error("Failed to save file to {}", path, e);
			}
		}, Util.backgroundExecutor());
	}
}
