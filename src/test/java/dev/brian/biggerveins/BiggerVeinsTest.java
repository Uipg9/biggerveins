package dev.brian.biggerveins;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class BiggerVeinsTest {
	private static final Path FEATURES = Path.of("src/main/resources/data/minecraft/worldgen/feature");
	private static final Pattern SIZE = Pattern.compile("\"size\":\\s*(\\d+)");
	private static final Map<String, Integer> VANILLA = Map.ofEntries(
		Map.entry("ore_coal", 17), Map.entry("ore_iron", 9), Map.entry("ore_gold", 9),
		Map.entry("ore_copper_small", 10), Map.entry("ore_copper_large", 20), Map.entry("ore_redstone", 8),
		Map.entry("ore_lapis", 7), Map.entry("ore_diamond_small", 4), Map.entry("ore_diamond_large", 12),
		Map.entry("ore_emerald", 3), Map.entry("ore_nether_gold", 10), Map.entry("ore_quartz", 14));

	@Test
	void everyOreIsBiggerThanVanillaAndWithinCodecLimit() throws Exception {
		for (var e : VANILLA.entrySet()) {
			Matcher m = SIZE.matcher(Files.readString(FEATURES.resolve(e.getKey() + ".json")));
			assertTrue(m.find(), e.getKey());
			int size = Integer.parseInt(m.group(1));
			assertTrue(size > e.getValue() && size <= 64, e.getKey() + " size " + size);
		}
		assertFalse(Files.exists(FEATURES.resolve("ore_ancient_debris_large.json")), "debris stays vanilla");
	}
}
