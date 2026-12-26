package me.whereareiam.socialismus.testing.warden;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Module;
import me.whereareiam.socialismus.testing.environment.Socialismus;
import me.whereareiam.socialismus.testing.journey.Player;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Warden checks what players write in chat.
 */
@Tag("warden")
@Tag("compatibility")
class ChatModerationTest {
	@Test
	@Socialismus(modules = Module.WARDEN, configure = WardenFiles.class)
	void aBrokenRuleCensorsOrRefusesAMessage_AndTheStaffIsTold(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player staff = Player.joins(anvil, "Staff").op();

		alice.chat("you b.a.d.w.o.r.d there");
		alice.sees("[G] Alice: you *** there");
		bob.sees("[G] Alice: you *** there");

		alice.chat("join evil.net now");
		alice.sees(WardenFiles.LINKS);
		staff.sees("STAFF Alice links chat global: join evil.net now");
		bob.neverSees("evil.net");
	}

	@Test
	@Socialismus(modules = Module.WARDEN, configure = WardenFiles.class)
	void theReactionGetsStricter_UntilTheStaffForgives(ScenarioContext anvil) {
		Player alice = Player.joins(anvil, "Alice");
		Player bob = Player.joins(anvil, "Bob");
		Player staff = Player.joins(anvil, "Staff").op();

		alice.chat("worseword");
		alice.sees(WardenFiles.FIRST);
		alice.chat("again worseword");
		alice.sees(WardenFiles.SECOND);
		bob.sees(WardenFiles.COMMAND);

		staff.command("socialismus offences alice");
		staff.sees("Offences of Alice:");
		staff.sees("- slurs: 2, last on");
		staff.command("socialismus forgive Alice");
		staff.sees("Forgot the offences of Alice.");
		staff.command("socialismus offences Alice");
		staff.sees("Alice has no offences.");

		alice.chat("worseword once more");
		alice.sees(WardenFiles.FIRST);
		bob.neverSees("worseword");
	}

	@Test
	@Socialismus(modules = Module.WARDEN, configure = WardenFiles.class)
	void whoeverBypassesWardenWritesAnything(ScenarioContext anvil) {
		Player admin = Player.joins(anvil, "Admin").op();
		Player bob = Player.joins(anvil, "Bob");

		admin.chat("badword on evil.net");

		bob.sees("[G] Admin: badword on evil.net");
	}
}
