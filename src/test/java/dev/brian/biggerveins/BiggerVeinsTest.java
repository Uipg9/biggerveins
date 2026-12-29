package dev.brian.biggerveins;

import static org.junit.jupiter.api.Assertions.*;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class BiggerVeinsTest {
	private static final Path FEATURES = Path.of("src/main/resources/data/minecraft/worldgen/feature");
	private static final Pattern SIZE = Pattern.compile("\"size\":\\s*(\\d+)");
	private static final Pattern DISCARD = Pattern.compile("\"discard_chance_on_air_exposure\":\\s*([0-9.]+)");

	/** Vanilla 26.4 values (size, discard_chance_on_air_exposure), read from the 26.4.1 jar's worldgen/feature JSON. */
	private record Vanilla(int size, double discard) {}

	private static final Map<String, Vanilla> VANILLA = Map.ofEntries(
		Map.entry("ore_coal", new Vanilla(17, 0.0)),
		Map.entry("ore_coal_buried", new Vanilla(17, 0.5)),
		Map.entry("ore_copper_large", new Vanilla(20, 0.0)),
		Map.entry("ore_copper_small", new Vanilla(10, 0.0)),
		Map.entry("ore_diamond_buried", new Vanilla(8, 1.0)),
		Map.entry("ore_diamond_large", new Vanilla(12, 0.7)),
		Map.entry("ore_diamond_medium", new Vanilla(8, 0.5)),
		Map.entry("ore_diamond_small", new Vanilla(4, 0.5)),
		Map.entry("ore_emerald", new Vanilla(3, 0.0)),
		Map.entry("ore_gold", new Vanilla(9, 0.0)),
		Map.entry("ore_gold_buried", new Vanilla(9, 0.5)),
		Map.entry("ore_iron", new Vanilla(9, 0.0)),
		Map.entry("ore_iron_small", new Vanilla(4, 0.0)),
		Map.entry("ore_lapis", new Vanilla(7, 0.0)),
		Map.entry("ore_lapis_buried", new Vanilla(7, 1.0)),
		Map.entry("ore_nether_gold", new Vanilla(10, 0.0)),
		Map.entry("ore_quartz", new Vanilla(14, 0.0)),
		Map.entry("ore_redstone", new Vanilla(8, 0.0)));

	@Test
	void everyOverrideHasAVanillaEntry() throws Exception {
		Set<String> files;
		try (Stream<Path> s = Files.list(FEATURES)) {
			files = s.map(p -> p.getFileName().toString())
				.filter(n -> n.endsWith(".json"))
				.map(n -> n.substring(0, n.length() - ".json".length()))
				.collect(Collectors.toCollection(TreeSet::new));
		}
		assertEquals(new TreeSet<>(VANILLA.keySet()), files, "override files vs vanilla map");
		assertFalse(files.contains("ore_ancient_debris_large"), "debris stays vanilla");
		assertFalse(files.contains("ore_ancient_debris_small"), "debris stays vanilla");
	}

	@Test
	void everyOreIsBiggerThanVanillaAndWithinCodecLimit() throws Exception {
		for (var e : VANILLA.entrySet()) {
			Matcher m = SIZE.matcher(Files.readString(FEATURES.resolve(e.getKey() + ".json")));
			assertTrue(m.find(), e.getKey() + " has size");
			int size = Integer.parseInt(m.group(1));
			assertTrue(size > e.getValue().size() && size <= 64, e.getKey() + " size " + size);
		}
	}

	/** Only "size" may differ from vanilla, so a new Minecraft version that changes these files fails here. */
	@Test
	void onlySizeDiffersFromVanilla() throws Exception {
		for (String ore : VANILLA.keySet()) {
			URL vanilla = null;
			for (URL url : Collections.list(getClass().getClassLoader()
					.getResources("data/minecraft/worldgen/feature/" + ore + ".json"))) {
				if (url.getProtocol().equals("jar")) vanilla = url;
			}
			assertNotNull(vanilla, ore + " not found in the Minecraft jar");
			String expected;
			try (InputStream in = vanilla.openStream()) {
				expected = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			}
			assertEquals(withoutSize(expected), withoutSize(Files.readString(FEATURES.resolve(ore + ".json"))), ore);
		}
	}

	private static String withoutSize(String json) {
		return SIZE.matcher(json).replaceAll("").replaceAll("\\s+", "");
	}

	@Test
	void airExposureDiscardMatchesVanilla() throws Exception {
		for (var e : VANILLA.entrySet()) {
			Matcher m = DISCARD.matcher(Files.readString(FEATURES.resolve(e.getKey() + ".json")));
			assertTrue(m.find(), e.getKey() + " has discard_chance_on_air_exposure");
			assertEquals(e.getValue().discard(), Double.parseDouble(m.group(1)), e.getKey());
		}
	}
}
