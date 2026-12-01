package dev.brian.biggerveins.client;

import dev.brian.biggerveins.Biggerveins;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;

/**
 * Boots the client, creates a world and checks the overridden ore feature actually loaded
 * (a codec failure in the JSON would leave vanilla's value or fail the world load).
 */
public class BiggerveinsClientGameTest implements FabricClientGameTest {
	/** Must match {@code "size"} in data/minecraft/worldgen/feature/ore_coal.json (vanilla 26.3: 17). */
	private static final int ORE_COAL_SIZE = 26;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!FabricLoader.getInstance().isModLoaded(Biggerveins.MOD_ID)) {
			throw new AssertionError(Biggerveins.MOD_ID + " is not loaded");
		}
		context.waitForScreen(TitleScreen.class);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			// 26.3 merged configured features into Registries.FEATURE (worldgen/feature).
			String result = world.getServer().computeOnServer(server -> server.registryAccess()
				.lookupOrThrow(Registries.FEATURE)
				.get(ResourceKey.create(Registries.FEATURE, Identifier.withDefaultNamespace("ore_coal")))
				.map(holder -> holder.value() instanceof AbstractOreFeature ore
					? "size=" + ore.size()
					: "not an ore feature: " + holder.value().getClass().getName())
				.orElse("minecraft:ore_coal missing"));
			if (!result.equals("size=" + ORE_COAL_SIZE)) {
				throw new AssertionError("minecraft:ore_coal expected size=" + ORE_COAL_SIZE + " but got " + result);
			}
			System.out.println("[biggerveins-gametest] PASS ore_coal size override loaded");
			context.waitTicks(20);
			context.takeScreenshot("world_loaded");
		}
	}
}
