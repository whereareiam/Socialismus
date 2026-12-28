package me.whereareiam.socialismus.testing.swapper;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Players look through what they can write with the commands of the catalogs.
 */
@Tag("swapper")
class CatalogTest {
	@Test
	@Socialismus(modules = Module.SWAPPER)
	void theDefaultCatalogListsTheEmojisAPlayerMayUse(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.command("emojis");
		alice.seesAll("☺ :smile: ", "☹ :sad: ");
		alice.command("emoji");
		alice.neverSees(":sun:");

		alice.op();
		alice.command("emojis");
		alice.seesAll("⚀ :dice: ", "❄ :snow: ");
	}

	@Test
	@Socialismus(modules = Module.SWAPPER, configure = LockedInPages.class)
	void aCatalogListsLockedSwapsAndHasPages(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.command("vip");
		alice.seesAll(":crown:\u00A0(VIP)", "[1/2]");

		alice.command("vip 2");
		alice.seesAll(":gem:\u00A0(VIP)", "[2/2]");

		alice.op();
		alice.command("vip 2");
		alice.sees(":gem:\u00A0is\u00A0♦");
	}

	@Test
	@Socialismus(modules = Module.SWAPPER, configure = TwoCatalogs.class)
	void eachCatalogOfAFileHasItsOwnCommand(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.command("words");
		alice.sees("omw\u00A0is\u00A0on\u00A0my\u00A0way");

		alice.command("nothing");
		alice.sees("There is nothing here you can write.");
	}

	@Test
	@Socialismus(modules = Module.SWAPPER, configure = PicturesInColumns.class)
	void aCatalogPutsThePicturesOfAResourcePackInColumns(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");

		alice.command("pictures");

		// ":no:" is 11 pixels narrower than ":smile:", so its gap has two spaces more than the smallest of three.
		alice.seesAll("😀 :smile:   😂 :smile:", "👍 :no:     🔥 :no:");
	}

	static final class PicturesInColumns implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put(SwapperFiles.SWAPPERS, Map.of("swappers", List.of(Map.of(
					"id", "pictures",
					"swaps", List.of(picture("😀", ":smile:"), picture("😂", ":smile:"), picture("👍", ":no:"), picture("🔥", ":no:"))
			))));
			files.put(SwapperFiles.CATALOGS, Map.of("catalogs", List.of(Map.of(
					"id", "pictures",
					"command", Map.of("aliases", List.of("pictures")),
					"shows", List.of("pictures"),
					"message", Map.of("entry", "{content} {written}", "separator", "", "perRow", 2, "columns", true)
			))));
		}

		private static Map<String, Object> picture(String character, String written) {
			return Map.of("written", List.of(written), "content", "<white><font:journey:emojis>" + character + "</font></white>");
		}
	}

	static final class LockedInPages implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put(SwapperFiles.SWAPPERS, Map.of("swappers", List.of(Map.of(
					"id", "vip",
					"requires", List.of(Map.of("permission", "journey.vip")),
					"swaps", List.of(
							Map.of("written", List.of(":crown:"), "content", "♛"),
							Map.of("written", List.of(":gem:"), "content", "♦")
					)
			))));
			files.put(SwapperFiles.CATALOGS, Map.of("catalogs", List.of(Map.of(
					"id", "vip",
					"command", Map.of("aliases", List.of("vip")),
					"shows", List.of("vip"),
					"message", Map.of("perPage", 1, "entry", "{written} is {content}", "locked", "{written} (VIP)")
			))));
		}
	}

	static final class TwoCatalogs implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put(SwapperFiles.SWAPPERS, Map.of("swappers", List.of(Map.of(
					"id", "words",
					"swaps", List.of(Map.of("written", List.of("omw"), "content", "on my way"))
			))));
			files.put(SwapperFiles.CATALOGS, Map.of("catalogs", List.of(catalog("words", "words"), catalog("nothing", "unknown"))));
		}

		private static Map<String, Object> catalog(String id, String shows) {
			return Map.of(
					"id", id,
					"command", Map.of("aliases", List.of(id)),
					"shows", List.of(shows),
					"message", Map.of("entry", "{written} is {content}")
			);
		}
	}
}
