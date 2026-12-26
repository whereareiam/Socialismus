package me.whereareiam.socialismus.module.essentials.feature.slowmode;

import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.essentials.common.feature.TestWriting;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettings;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettingsDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class SlowModeFeatureTest {
	private final TestWriting writing = new TestWriting(SlowModeMessages.class);
	private final SlowModeSettings settings = new SlowModeSettingsDefaults().supply(new SlowModeSettings());
	private final SlowChats chats = new SlowChats(writing.getStores());
	private final SlowModeFeature slowMode = new SlowModeFeature(
			() -> settings,
			writing.getConditions(),
			writing.getConditionTexts(),
			writing.getWritings(),
			chats,
			mock(SlowModeCommand.class)
	);
	private final SocialismusPlayer alice = writing.player();

	@BeforeEach
	void setUp() {
		slowMode.start();
	}

	@Test
	void aPlayerWaitsBetweenTwoMessagesInTheSlowChatOnly() {
		chats.slow("global", Duration.ofMinutes(1));

		assertTrue(writing.chats(alice, "global"));
		assertFalse(writing.chats(alice, "global"));
		assertTrue(writing.told(alice).getFirst().endsWith("global chat is slow at the moment, wait 1m."), writing.told(alice)::toString);
		assertTrue(writing.chats(alice, "local"));
		assertTrue(writing.chats(writing.player(), "global"));
	}

	@Test
	void whoMeetsAWhenWaitsItsTime_AndTheBypassNever() {
		SocialismusPlayer vip = writing.player("socialismus.essentials.slow-mode.vip");
		SocialismusPlayer staff = writing.player("socialismus.essentials.slow-mode.bypass");
		chats.slow("global", Duration.ofMinutes(1));

		assertTrue(writing.chats(vip, "global"));
		assertFalse(writing.chats(vip, "global"));
		assertTrue(writing.told(vip).getFirst().endsWith("wait 3s."), writing.told(vip)::toString);
		assertTrue(writing.chats(staff, "global"));
		assertTrue(writing.chats(staff, "global"));
	}

	@Test
	void theLastTimeAPlayerMeetsCounts_ShorterOrLonger() {
		settings.setDurations(List.of(
				new SlowModeSettings.Other(Duration.ofSeconds(3), ConditionLists.permission("vip")),
				new SlowModeSettings.Other(Duration.ofMinutes(5), ConditionLists.permission("watched"))
		));
		slowMode.reload();
		SocialismusPlayer both = writing.player("vip", "watched");
		chats.slow("global", Duration.ofMinutes(1));

		assertTrue(writing.chats(both, "global"));
		assertFalse(writing.chats(both, "global"));
		assertTrue(writing.told(both).getFirst().endsWith("wait 5m."), writing.told(both)::toString);
	}

	@Test
	void theWaitEndsWithTheSlowMode() {
		chats.slow("global", Duration.ofMinutes(1));
		writing.chats(alice, "global");

		chats.end("global");

		assertTrue(writing.chats(alice, "global"));
	}

	@Test
	void aListInDurationsThatCannotBeBoundIsFoundOnReload_AndTheFeatureRunsOn() {
		settings.setDurations(List.of(new SlowModeSettings.Other(Duration.ofSeconds(5), ConditionLists.of("nothing", "here"))));
		chats.slow("global", Duration.ofMinutes(1));

		ConditionException exception = assertThrows(ConditionException.class, slowMode::reload);

		assertEquals("slow-mode.durations[0].when[0].nothing", exception.getPath());
		assertTrue(writing.chats(alice, "global"));
		assertFalse(writing.chats(alice, "global"));
	}
}
