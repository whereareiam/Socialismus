package me.whereareiam.socialismus.common.spy;

import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.type.Format;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.common.condition.ConditionConfiguration;
import me.whereareiam.socialismus.common.condition.NamedPermissions;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.GeneratedSpyMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.SpyMessages;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.player.SocialismusPlayerRemovedEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.spy.SpySettings;
import me.whereareiam.socialismus.service.spy.SpySubject;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultSpyingTest {
	private final TestTexts texts = TestTexts.of();
	private final SpyMessages messages = new GeneratedSpyMessages();
	private final PlayerRegistry players = mock(PlayerRegistry.class);
	private final Stores stores = new DefaultStores(new SerializationServiceAdapter());
	private final Subject rooms = new Subject("rooms", List.of("raid", "guild"));
	private final Subject letters = new Subject("letters", List.of());

	private SpySubjects subjects;
	private SpyNotices notices;
	private DefaultSpying spying;
	private SocialismusPlayer staff;
	private SocialismusPlayer alice;

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		subjects = new SpySubjects(
				new ConditionConfiguration().provideConditions(
						Config.builder().format(Format.YAML).feature(new ConditiaFeature()).build(),
						Set::of,
						() -> players,
						stores,
						new NamedPermissions()
				),
				texts.conditionTexts(),
				mock(EventManager.class)
		);
		notices = new SpyNotices(stores, mock(EventManager.class));
		Watchers watchers = new Watchers(stores);
		spying = new DefaultSpying(subjects, watchers, notices, new SpyToggle(subjects, watchers, messages, texts.conditionTexts()), players);
		staff = player("Staff", "socialismus.spy.rooms", "socialismus.spy.letters");
		alice = player("Alice");
		when(players.getPlayers()).thenReturn(Set.of(staff, alice));
		spying.add(rooms);
		spying.add(letters);
	}

	@Test
	void withoutASubjectStaffWatchEverythingTheyMay_AndThenNothing() {
		spying.toggle(staff, null, null);
		assertTrue(told(staff).endsWith("You now spy on the: letters, the: rooms."), told(staff));
		assertEquals(List.of(staff), List.copyOf(spying.watching("rooms", List.of("raid"))));

		spying.toggle(staff, null, null);
		assertTrue(told(staff).endsWith("You no longer spy on the: letters, the: rooms."), told(staff));
		assertTrue(spying.watching("rooms", List.of("raid")).isEmpty());
	}

	@Test
	void staffWatchSingleParts_UntilTheLastIsGone() {
		spying.toggle(staff, "rooms", "Raid");
		assertTrue(told(staff).endsWith("You now spy on the: rooms: Raid."), told(staff));
		assertFalse(spying.watching("rooms", List.of("raid")).isEmpty());
		assertTrue(spying.watching("rooms", List.of("guild")).isEmpty());

		spying.toggle(staff, "rooms", "guild");
		spying.toggle(staff, "rooms", "raid");
		assertTrue(spying.watching("rooms", List.of("raid")).isEmpty());
		assertFalse(spying.watching("rooms", List.of("guild")).isEmpty());

		spying.toggle(staff, "rooms", "guild");
		assertTrue(spying.watching("rooms", List.of("guild")).isEmpty());
	}

	@Test
	void whoWatchesASubjectAndNamesAPartWatchesOnlyThat() {
		spying.toggle(staff, "rooms", null);
		spying.toggle(staff, "rooms", "raid");

		assertFalse(spying.watching("rooms", List.of("raid")).isEmpty());
		assertTrue(spying.watching("rooms", List.of("guild")).isEmpty());
	}

	@Test
	void whatCannotBeWatchedIsSaid() {
		spying.toggle(staff, "walls", null);
		assertTrue(told(staff).endsWith("There is nothing called walls to spy on."), told(staff));

		spying.toggle(staff, "rooms", "nowhere");
		assertTrue(told(staff).endsWith("There is nothing called nowhere to spy on in the: rooms."), told(staff));

		rooms.settings.setEnabled(false);
		spying.toggle(staff, "rooms", null);
		assertTrue(told(staff).endsWith("Spying on the: rooms is not possible here."), told(staff));
	}

	@Test
	void whoMayNotWatchDoesNot_AlsoOnceTheyLoseThePermission() {
		spying.toggle(alice, "rooms", null);
		spying.toggle(alice, null, null);
		assertTrue(told(alice).endsWith("There is nothing you may spy on here."), told(alice));

		spying.toggle(staff, "rooms", null);
		when(staff.hasPermission(anyString())).thenReturn(false);
		assertTrue(spying.watching("rooms", List.of("raid")).isEmpty());
	}

	@Test
	void theTextsOfExemptPlayersAreHidden_AndEveryonesOfASubjectThatIsOff() {
		SocialismusPlayer owner = player("Owner", "socialismus.spy.exempt");
		assertTrue(spying.hides("rooms", owner));
		assertFalse(spying.hides("rooms", alice));

		rooms.settings.setEnabled(false);
		assertTrue(spying.hides("rooms", alice));
		assertTrue(spying.hides("walls", alice));
	}

	@Test
	void aPlayerIsToldAsOftenAsTheNoticeSays() {
		notice(true, SpySettings.Repeat.JOIN);
		assertEquals(1, noticesAfterWritingTwice());
		notices.onPlayerRemoved(new SocialismusPlayerRemovedEvent(alice));
		assertEquals(1, noticesAfterWritingTwice());

		notice(true, SpySettings.Repeat.ALWAYS);
		assertEquals(2, noticesAfterWritingTwice());

		notice(true, SpySettings.Repeat.ONCE);
		assertEquals(1, noticesAfterWritingTwice());
		notices.onPlayerRemoved(new SocialismusPlayerRemovedEvent(alice));
		assertEquals(0, noticesAfterWritingTwice());

		notice(false, SpySettings.Repeat.ALWAYS);
		assertEquals(0, noticesAfterWritingTwice());
	}

	@Test
	void whoseTextsAreHiddenIsToldNothing() {
		SocialismusPlayer owner = player("Owner", "socialismus.spy.exempt");
		notice(true, SpySettings.Repeat.ALWAYS);

		spying.notify("rooms", owner, messages.notice("raid"));

		assertTrue(shown(owner).isEmpty());
	}

	@Test
	void aReloadBindsTheConditionsAgain_AndKeepsThemWhenItCannot() {
		SocialismusPlayer helper = player("Helper", "helper");
		rooms.settings.setRequires(ConditionLists.permission("helper"));
		subjects.onReloaded(new PluginReloadedEvent());
		assertEquals(List.of("rooms"), spying.open(helper).stream().map(SpySubject::id).toList());

		rooms.settings.setRequires(ConditionLists.of("nothing", "here"));
		subjects.onReloaded(new PluginReloadedEvent());
		assertEquals(List.of("rooms"), spying.open(helper).stream().map(SpySubject::id).toList());
	}

	private void notice(boolean enabled, SpySettings.Repeat repeat) {
		rooms.settings.getNotice().setEnabled(enabled);
		rooms.settings.getNotice().setRepeat(repeat);
	}

	private int noticesAfterWritingTwice() {
		int before = shown(alice).size();
		spying.notify("rooms", alice, messages.notice("raid"));
		spying.notify("rooms", alice, messages.notice("raid"));

		return shown(alice).size() - before;
	}

	private SocialismusPlayer player(String name, String... permissions) {
		Set<String> held = new HashSet<>(Set.of(permissions));
		SocialismusPlayer player = texts.sending(mock(SocialismusPlayer.class));
		when(player.getUsername()).thenReturn(name);
		when(player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes(name.getBytes()));
		when(player.hasPermission(any())).thenAnswer(call -> held.contains(call.getArgument(0, String.class)));
		when(player.getAudience()).thenReturn(new RecordingAudience());

		return player;
	}

	private static List<String> shown(SocialismusPlayer player) {
		return ((RecordingAudience) player.getAudience()).shown();
	}

	private static String told(SocialismusPlayer player) {
		return shown(player).getLast();
	}

	private final class Subject implements SpySubject {
		private final String id;
		private final List<String> details;
		private final SpySettings settings;

		private Subject(String id, List<String> details) {
			this.id = id;
			this.details = details;
			this.settings = SpySettings.defaults(id, false, SpySettings.Repeat.JOIN);
		}

		@Override
		public @NotNull String id() {
			return id;
		}

		@Override
		public @NotNull Message name() {
			return messages.only(Value.text("the"), id);
		}

		@Override
		public @NotNull SpySettings settings() {
			return settings;
		}

		@Override
		public @NotNull Collection<String> details() {
			return details;
		}
	}
}
