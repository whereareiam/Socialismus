package me.whereareiam.socialismus.testing.warden;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.MinecraftVersions;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Platform;
import me.whereareiam.socialismus.testing.environment.Platforms;
import me.whereareiam.socialismus.testing.environment.Plugin;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Warden checks what players write outside chat, wherever a module lets them write.
 */
@Tag("warden")
class OtherPlacesTest {
	@Test
	@Socialismus(modules = {Module.WARDEN, Module.DIALOGUE}, configure = WardenFiles.class)
	void aPrivateMessageIsChecked_AndTheStaffDoesNotReadIt(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player staff = Player.joins(anvil, "Staff").op();

		alice.command("message Bob you badword");
		bob.sees("you ***");

		alice.command("message Bob come to evil.net");
		alice.sees(WardenFiles.LINKS);
		staff.sees("STAFF Alice links dialogue:private: (not shown, it is private)");
		bob.neverSees("evil.net");
	}

	@Test
	@Socialismus(modules = {Module.WARDEN, Module.ROOMSTER}, configure = WardenFiles.class)
	void whatIsWrittenInAPrivateRoomIsChecked_AndTheStaffDoesNotReadIt(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player staff = Player.joins(anvil, "Staff").op();
		alice.command("room create raid");
		alice.sees("You made the room raid.");

		alice.command("g come to evil.net");
		alice.sees(WardenFiles.LINKS);
		staff.sees("STAFF Alice links chat rooms: (not shown, it is private)");
	}

	@Test
	@Platforms({Platform.PAPER, Platform.SPIGOT})
	@MinecraftVersions(since = "1.19.4")
	@Socialismus(modules = {Module.WARDEN, Module.BUBBLER}, plugins = Plugin.PACKETEVENTS, configure = {WardenFiles.class, EveryoneRaisesBubbles.class})
	void theTextOfABubbleIsChecked(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");

		alice.command("socialismus bubble hello badword");
		bob.seesAbove(alice, "hello ***");

		alice.command("socialismus bubble evil.net");
		alice.sees(WardenFiles.LINKS);
		bob.neverSeesLabelled("evil.net");
	}

	/**
	 * Lets everyone use {@code /socialismus bubble}: an operator would bypass Warden.
	 */
	static final class EveryoneRaisesBubbles implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			files.put("modules/bubbler/commands.yml", Map.of("commands", Map.of("bubble", Map.of(
					"enabled", true,
					"aliases", List.of("bubble"),
					"permission", "",
					"usage", "{command} {alias} <message>"
			))));
		}
	}
}
