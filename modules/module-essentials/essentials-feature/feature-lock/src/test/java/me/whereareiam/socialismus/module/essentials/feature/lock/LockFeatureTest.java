package me.whereareiam.socialismus.module.essentials.feature.lock;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.essentials.common.feature.TestWriting;
import me.whereareiam.socialismus.module.essentials.feature.lock.config.LockSettings;
import me.whereareiam.socialismus.module.essentials.feature.lock.config.LockSettingsDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class LockFeatureTest {
	private final TestWriting writing = new TestWriting(LockMessages.class);
	private final LockSettings settings = new LockSettingsDefaults().supply(new LockSettings());
	private final ChatLocks locks = new ChatLocks(writing.getStores());
	private final LockFeature lock = new LockFeature(
			() -> settings,
			writing.getConditions(),
			writing.getConditionTexts(),
			writing.getWritings(),
			locks,
			new GeneratedLockMessages(),
			mock(LockCommands.class)
	);
	private final SocialismusPlayer alice = writing.player();

	@BeforeEach
	void setUp() {
		lock.start();
	}

	@Test
	void nobodyWritesInALockedChat_ButInOthersAndToEachOther() {
		locks.lock("global", "Mod");

		assertFalse(writing.chats(alice, "global"));
		assertTrue(writing.told(alice).getFirst().endsWith("global chat is locked at the moment."));
		assertTrue(writing.chats(alice, "local"));
		assertTrue(writing.whispers(alice));

		assertTrue(locks.unlock("global"));
		assertTrue(writing.chats(alice, "global"));
	}

	@Test
	void theBypassSparesStaff_AndAnEmptyOneNobody() {
		SocialismusPlayer staff = writing.player("socialismus.essentials.lock.bypass");
		locks.lock("global", "Mod");

		assertTrue(writing.chats(staff, "global"));

		settings.setBypass(null);
		lock.reload();
		assertFalse(writing.chats(staff, "global"));
	}

	@Test
	void turnedOffNothingIsRefused_AndTheLockIsThereWhenItIsTurnedOnAgain() {
		locks.lock("global", "Mod");

		lock.stop();
		assertTrue(writing.chats(alice, "global"));

		lock.start();
		assertFalse(writing.chats(alice, "global"));
	}

	@Test
	void aSecondLockKeepsWhoLockedFirst() {
		assertEquals(Optional.empty(), locks.lock("global", "Mod"));
		assertEquals(Optional.of("Mod"), locks.lock("global", "Admin"));
		assertEquals(List.of(), writing.told(alice));
	}
}
