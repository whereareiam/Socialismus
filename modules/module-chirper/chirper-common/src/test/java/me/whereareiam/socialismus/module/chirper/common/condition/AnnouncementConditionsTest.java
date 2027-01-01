package me.whereareiam.socialismus.module.chirper.common.condition;

import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.common.ConditionsOptions;
import me.whereareiam.conditia.common.DefaultConditions;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.conditia.testing.TestSettings;
import me.whereareiam.keystone.Condition;
import me.whereareiam.keystone.Recipient;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.keystone.type.part.Chat;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.api.model.announcer.Announcer;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static me.whereareiam.conditia.testing.TestRequirements.yaml;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AnnouncementConditionsTest {
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);
	private final SocialismusPlayer bob = mock(SocialismusPlayer.class);

	@Test
	void anAnnouncementReachesThePlayersWhoMeetItsRequirements() {
		when(bob.hasPermission("vip")).thenReturn(true);
		Announcement announcement = announcement("vip", Display.of(Chat.of(Content.of("Hello"))));
		AnnouncementConditions announcementConditions = new AnnouncementConditions(conditions(), List::of, () -> List.of(announcement));
		announcementConditions.bind();

		AnnouncementConditions.Reach reach = announcementConditions.of(announcement).orElseThrow();
		assertTrue(reach.reaches(bob));
		assertFalse(reach.reaches(alice));
		assertTrue(announcementConditions.of(announcement("unknown", Display.of())).isEmpty());
	}

	@Test
	void anAnnouncerReachesThePlayersWhoMeetItsRequirements() {
		when(bob.hasPermission("vip")).thenReturn(true);
		Announcer vip = Announcer.builder().requires(yaml("- permission: vip")).build();
		Announcer everyone = Announcer.builder().build();
		AnnouncementConditions announcementConditions = new AnnouncementConditions(conditions(), () -> List.of(vip, everyone), List::of);
		announcementConditions.bind();

		assertTrue(announcementConditions.announcers().get(vip).reaches(bob));
		assertFalse(announcementConditions.announcers().get(vip).reaches(alice));
		assertTrue(announcementConditions.announcers().get(everyone).reaches(alice));
	}

	@Test
	void anAnnouncerWithAnUnknownCondition_KeepsThoseBoundBefore() {
		Announcer before = Announcer.builder().build();
		List<Announcer> announcers = new ArrayList<>(List.of(before));
		AnnouncementConditions announcementConditions = new AnnouncementConditions(conditions(), () -> announcers, List::of);
		announcementConditions.bind();

		announcers.set(0, Announcer.builder().requires(yaml("- unknown: 1")).build());

		ConditionException failure = assertThrows(ConditionException.class, announcementConditions::bind);
		assertTrue(failure.getMessage().contains("announcers[0].requires"), failure.getMessage());
		assertTrue(announcementConditions.announcers().get(before).reaches(alice));
	}

	@Test
	void bindingAgainClosesTheConditionsOfTheDisplaysItReplacedAndKeepsTheOthers() {
		ClosingCondition replaced = new ClosingCondition();
		ClosingCondition kept = new ClosingCondition();
		Announcement keptAnnouncement = announcement("kept", Display.of(Chat.of(Content.of("Kept")).when(kept)));
		List<Announcement> announcements = new ArrayList<>(List.of(
				announcement("replaced", Display.of(Chat.of(Content.of("Old")).when(replaced))),
				keptAnnouncement
		));
		AnnouncementConditions announcementConditions = new AnnouncementConditions(conditions(), List::of, () -> announcements);
		announcementConditions.bind();

		announcements.set(0, announcement("replaced", Display.of(Chat.of(Content.of("New")))));
		announcementConditions.bind();

		assertTrue(replaced.closed.get());
		assertFalse(kept.closed.get());

		announcementConditions.close();

		assertTrue(kept.closed.get());
	}

	private static Announcement announcement(String id, Display display) {
		return Announcement.builder()
				.id(id)
				.requires(yaml("- permission: vip"))
				.display(display)
				.build();
	}

	private static final class ClosingCondition implements Condition {
		private final AtomicBoolean closed = new AtomicBoolean();

		@Override
		public boolean holds(@NotNull Recipient recipient) {
			return true;
		}

		@Override
		public void close() {
			closed.set(true);
		}
	}

	private static Conditions conditions() {
		Conditions conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new TestSettings().read(Permission.Settings.class, node -> new Permission.Settings(TestSettings.texts(node, "permissions"))))
				.build());
		conditions.register(new Permission());

		return conditions;
	}

	private static final class Permission implements ConditionType.Single<SocialismusPlayer, Permission.Settings> {
		record Settings(List<String> permissions) {
		}

		public @NotNull String name() {
			return "permission";
		}

		public @NotNull Class<SocialismusPlayer> subject() {
			return SocialismusPlayer.class;
		}

		public @NotNull Class<Settings> settings() {
			return Settings.class;
		}

		public @NotNull Outcome holds(@NotNull SocialismusPlayer player, @NotNull Settings settings) {
			return Outcome.when(settings.permissions().stream().allMatch(player::hasPermission));
		}
	}
}
