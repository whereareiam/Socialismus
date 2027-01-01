package me.whereareiam.socialismus.module.chirper.common;

import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.module.chirper.api.AnnouncementBroadcaster;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.api.model.announcer.Announcer;
import me.whereareiam.socialismus.module.chirper.api.type.OrderType;
import me.whereareiam.socialismus.module.chirper.common.condition.AnnouncementConditions;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.Scheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnnouncerControllerTest {
	private final EventManager eventManager = mock(EventManager.class);
	private final Scheduler scheduler = mock(Scheduler.class);
	private final AnnouncementBroadcaster broadcaster = mock(AnnouncementBroadcaster.class);
	private final AnnouncementConditions conditions = mock(AnnouncementConditions.class);
	private final AnnouncementConditions.Reach reach = mock(AnnouncementConditions.Reach.class);
	private final PlayerRegistry playerRegistry = mock(PlayerRegistry.class);
	private final PlatformInteractor interactor = mock(PlatformInteractor.class);
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);

	private final List<String> sent = new ArrayList<>();
	private final Set<String> unreachable = new HashSet<>();

	@BeforeEach
	void setUp() {
		Logger.init(new LoggingHelper() {
			@Override
			public void info(String message, Object... objects) {
			}

			@Override
			public void warn(String message, Object... objects) {
			}

			@Override
			public void severe(String message, Object... objects) {
			}

			@Override
			public void debug(String message, Object... objects) {
			}
		});
		when(interactor.getOnlinePlayersCount()).thenReturn(1);
		when(playerRegistry.getPlayers()).thenReturn(List.of(alice));
		when(reach.reaches(alice)).thenReturn(true);
		when(broadcaster.broadcast(any(), anyCollection())).thenAnswer(call -> {
			String id = call.<Announcement>getArgument(0).getId();

			return !unreachable.contains(id) && sent.add(id);
		});
	}

	@Test
	void initSchedulesEachAnnouncerOnlyOnce() {
		controller(List.of(announcer(OrderType.ASCENDING, "first"), announcer(OrderType.ASCENDING, "second")),
				announcement("first"), announcement("second")).init();

		verify(scheduler, times(2)).schedule(any(PeriodicalRunnableTask.class), eq(true));
	}

	@Test
	void ascendingAnnouncementsGoInNaturalOrder() {
		Runnable turn = start(announcer(OrderType.ASCENDING, "bravo", "alpha"), announcement("bravo"), announcement("alpha"));

		turn.run();

		assertEquals(List.of("alpha"), sent);
	}

	@Test
	void descendingAnnouncementsGoInReverseOrder() {
		Runnable turn = start(announcer(OrderType.DESCENDING, "alpha", "bravo"), announcement("alpha"), announcement("bravo"));

		turn.run();

		assertEquals(List.of("bravo"), sent);
	}

	@Test
	void theTurnWaits_WhileNobodyMeetsTheAnnouncersConditions() {
		when(reach.reaches(alice)).thenReturn(false, false, true);
		Runnable turn = start(announcer(OrderType.ASCENDING, "alpha", "bravo"), announcement("alpha"), announcement("bravo"));

		turn.run();
		turn.run();
		assertEquals(List.of(), sent);

		turn.run();
		assertEquals(List.of("alpha"), sent);
	}

	@Test
	void onlyThePlayersWhoMeetTheAnnouncersConditionsAreReached() {
		SocialismusPlayer bob = mock(SocialismusPlayer.class);
		when(playerRegistry.getPlayers()).thenReturn(List.of(alice, bob));
		Runnable turn = start(announcer(OrderType.ASCENDING, "alpha"), announcement("alpha"));

		turn.run();

		verify(broadcaster).broadcast(any(), eq(List.of(alice)));
	}

	@Test
	void anAnnouncementThatReachesNobody_LetsTheNextOneGoFirst() {
		unreachable.add("alpha");
		Runnable turn = start(announcer(OrderType.ASCENDING, "alpha", "bravo"), announcement("alpha"), announcement("bravo"));

		turn.run();
		turn.run();
		assertEquals(List.of("bravo", "bravo"), sent);

		unreachable.clear();
		turn.run();
		assertEquals(List.of("bravo", "bravo", "alpha"), sent);
	}

	@Test
	void theTurnWaits_WhileEveryAnnouncementReachesNobody() {
		unreachable.addAll(List.of("alpha", "bravo"));
		Runnable turn = start(announcer(OrderType.ASCENDING, "alpha", "bravo"), announcement("alpha"), announcement("bravo"));

		turn.run();
		unreachable.clear();
		turn.run();

		assertEquals(List.of("alpha"), sent);
	}

	@Test
	void theTurnWaits_WhileTooFewPlayersAreOnline() {
		when(interactor.getOnlinePlayersCount()).thenReturn(0, 1);
		Runnable turn = start(announcer(OrderType.ASCENDING, "alpha", "bravo"), announcement("alpha"), announcement("bravo"));

		turn.run();
		turn.run();

		assertEquals(List.of("alpha"), sent);
	}

	@Test
	void anAnnouncementNotRepeated_IsSentOnceAndLeavesTheOthersTheirTurns() {
		Announcement once = Announcement.builder()
				.enabled(true)
				.id("alpha")
				.settings(Announcement.AnnouncementSettings.builder().repeat(false).build())
				.build();
		Runnable turn = start(announcer(OrderType.ASCENDING, "alpha", "bravo", "charlie"),
				once, announcement("bravo"), announcement("charlie"));

		for (int i = 0; i < 4; i++) turn.run();

		assertEquals(List.of("alpha", "bravo", "charlie", "bravo"), sent);
	}

	@Test
	void aReloadWhoseConditionsCannotBeBound_KeepsTheAnnouncersRunning() {
		AnnouncerController controller = controller(List.of(announcer(OrderType.ASCENDING, "alpha")), announcement("alpha"));

		doThrow(mock(ConditionException.class)).when(conditions).bind();
		controller.onReloaded(new PluginReloadedEvent());
		verify(scheduler, never()).cancelByModule(any());

		doNothing().when(conditions).bind();
		controller.onReloaded(new PluginReloadedEvent());
		verify(scheduler).cancelByModule("chirper");
		verify(scheduler).schedule(any(PeriodicalRunnableTask.class), eq(true));
	}

	private Runnable start(Announcer announcer, Announcement... announcements) {
		controller(List.of(announcer), announcements).init();

		ArgumentCaptor<PeriodicalRunnableTask> task = ArgumentCaptor.forClass(PeriodicalRunnableTask.class);
		verify(scheduler).schedule(task.capture(), eq(true));

		return task.getValue().getRunnable();
	}

	private AnnouncerController controller(List<Announcer> announcers, Announcement... announcements) {
		Map<Announcer, AnnouncementConditions.Reach> reaches = new LinkedHashMap<>();
		announcers.forEach(announcer -> reaches.put(announcer, reach));
		when(conditions.announcers()).thenReturn(reaches);

		return new AnnouncerController(eventManager, scheduler, () -> List.of(announcements), broadcaster, conditions, playerRegistry, interactor);
	}

	private static Announcer announcer(OrderType order, String... announcements) {
		return Announcer.builder()
				.enabled(true)
				.announcements(List.of(announcements))
				.settings(Announcer.AnnouncerSettings.builder().order(order).minPlayers(1).interval(30).build())
				.build();
	}

	private static Announcement announcement(String id) {
		return Announcement.builder()
				.enabled(true)
				.id(id)
				.settings(Announcement.AnnouncementSettings.builder()
						.delay(0)
						.repeat(true)
						.build())
				.build();
	}
}
