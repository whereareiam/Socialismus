package me.whereareiam.socialismus.testing.swapper;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Network;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * What players write is swapped, in chat and in private messages, on a server and on a proxy.
 */
@Tag("swapper")
class SwapTest {
	@Test
	@Socialismus(modules = Module.SWAPPER, configure = GlobalChat.class)
	void theDefaultSwappersSwapAndRefuse(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("hi:smile: omw, see https://example.com/a?b=c :)");
		bob.sees("[G] Alice: hi☺ on my way, see https://example.com/a?b=c ☺");
		alice.hears("minecraft:entity.experience_orb.pickup");

		alice.chat("brrr :snow:");
		alice.sees("You may not use the emoji :snow:");
		bob.sees("[G] Alice: brrr :snow:");

		alice.op();
		alice.chat("brrr :snow:");
		bob.sees("[G] Alice: brrr ❄");
	}

	@Test
	@Socialismus(modules = Module.SWAPPER, configure = OwnSwapper.class)
	void anOwnPatternSwapsWholeWordsOnly(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("an banana costs $25");

		bob.sees("[G] Alice: one banana costs money");
	}

	@Test
	@Socialismus(modules = {Module.SWAPPER, Module.DIALOGUE})
	void privateMessagesAreSwapped(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.command("message Bob omw :)");

		bob.sees("Alice -> Bob: on my way ☺");
	}

	@Test
	@Socialismus(network = Network.VELOCITY, modules = Module.SWAPPER, configure = GlobalChat.class)
	void aProxySwapsAndListsWhatPlayersWrite(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.chat("omw :)");
		bob.sees("[G] Alice: on my way ☺");

		alice.command("emojis");
		alice.sees("☺\u00A0:smile:");
	}

	static final class GlobalChat implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			SwapperFiles.globalChat(files);
		}
	}

	static final class OwnSwapper implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			SwapperFiles.globalChat(files);
			files.put(SwapperFiles.SWAPPERS, Map.of("swappers", List.of(Map.of("id", "own", "swaps", List.of(
					Map.of("written", List.of("an"), "content", "one"),
					Map.of("pattern", "\\$\\d+", "content", "money")
			)))));
		}
	}
}
