package me.whereareiam.socialismus.testing.chirper;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.anvil.capability.overlays.model.Title;
import me.whereareiam.anvil.capability.sounds.model.HeardSound;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.ServerFiles;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static me.whereareiam.socialismus.testing.chirper.ChirperFiles.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Chirper's announcements beside chat: titles, action bars, boss bars and sounds.
 */
@Tag("chirper")
class ScreenAnnouncementTest {
	@Test
	@Socialismus(modules = Module.CHIRPER, configure = EventStart.class)
	void titleActionBarBossBarAndSoundReachThePlayer(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();

		alice.command("socialismus announce event");

		Title title = alice.seesTitle("Event started");
		assertEquals("Gather at spawn", title.subtitle());
		assertEquals(4, title.fadeInTicks());
		assertEquals(40, title.stayTicks());
		assertEquals(10, title.fadeOutTicks());

		alice.seesActionBar("Doors open");

		alice.seesBossBar("Event countdown");
		alice.seesBossBarRemoved("Event countdown");

		HeardSound sound = alice.hears("entity.player.levelup");
		assertEquals(0.5F, sound.pitch(), 0.01F);
	}

	@Test
	@Socialismus(modules = Module.CHIRPER, configure = VipBonus.class)
	void aPartWithRequirementsReachesOnlyThePlayersWhoMeetThem(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice").op();
		Player bob = Player.joins(anvil, "Bob");

		alice.command("socialismus announce vote");

		alice.sees("VIP bonus on vote");
		alice.seesActionBar("Vote for the server");
		bob.seesActionBar("Vote for the server");
		bob.neverSees("VIP bonus on vote");
	}

	/**
	 * An announcement with a title, an action bar, a boss bar of two seconds and a sound, sent only by command.
	 */
	static final class EventStart implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			announcers(files, disabledAnnouncer("event"));
			announcements(files, announcement("event", everyone(),
					title("<gold>Event started", "<gray>Gather at spawn", 4, 40, 10),
					actionBar("<green>Doors open"),
					bossBar("<red>Event countdown", "red", "progress", 2),
					sound("entity.player.levelup", 1.0F, 0.5F)));
		}
	}

	/**
	 * An announcement whose action bar everyone sees and whose chat line only the holders of a permission do.
	 */
	static final class VipBonus implements Consumer<ServerFiles> {
		@Override
		public void accept(ServerFiles files) {
			announcers(files, disabledAnnouncer("vote"));
			announcements(files, announcement("vote", everyone(),
					only(ServerFiles.permission("journey.vip"), chat("<gold>VIP bonus on vote")),
					actionBar("<green>Vote for the server")));
		}
	}
}
