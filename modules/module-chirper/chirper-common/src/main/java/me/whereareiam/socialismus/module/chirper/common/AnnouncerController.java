package me.whereareiam.socialismus.module.chirper.common;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.module.chirper.api.AnnouncementBroadcaster;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.api.model.announcer.InternalAnnouncer;
import me.whereareiam.socialismus.module.chirper.common.condition.AnnouncementConditions;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.Scheduler;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Schedules the announcers of Chirper and broadcasts their announcements in turn. An announcer's turn waits while too few
 * players are online or nobody meets its conditions, and an announcement that would reach nobody lets the next one go
 * first. After a reload the announcers start anew from the reloaded documents, unless their conditions cannot be bound.
 */
@Singleton
public class AnnouncerController implements EventListener {
	private final Scheduler scheduler;
	private final Provider<List<Announcement>> announcementProvider;
	private final AnnouncementBroadcaster broadcaster;
	private final AnnouncementConditions conditions;
	private final PlayerRegistry playerRegistry;
	private final PlatformInteractor interactor;

	private final Random random = new Random();

	@Inject
	public AnnouncerController(
			EventManager eventManager,
			Scheduler scheduler,
			Provider<List<Announcement>> announcementProvider,
			AnnouncementBroadcaster broadcaster,
			AnnouncementConditions conditions,
			PlayerRegistry playerRegistry,
			PlatformInteractor interactor
	) {
		this.scheduler = scheduler;
		this.announcementProvider = announcementProvider;
		this.broadcaster = broadcaster;
		this.conditions = conditions;
		this.playerRegistry = playerRegistry;
		this.interactor = interactor;

		eventManager.register(this);
	}

	/**
	 * Starts the announcers whose conditions are bound.
	 */
	public void init() {
		List<Announcement> announcementsList = announcementProvider.get();

		Logger.debug("Loaded " + conditions.announcers().size() + " announcers and " + announcementsList.size() + " announcements");

		conditions.announcers().forEach((announcer, reach) -> {
			if (announcer.getAnnouncements().isEmpty())
				return;

			List<Announcement> filteredAnnouncements = announcementsList.stream()
					.filter(announcement -> announcer.getAnnouncements().contains(announcement.getId()))
					.collect(Collectors.toList());

			switch (announcer.getSettings().getOrder()) {
				case DESCENDING:
					filteredAnnouncements.sort(Comparator.comparing(Announcement::getId).reversed());
					break;
				case ASCENDING:
					filteredAnnouncements.sort(Comparator.comparing(Announcement::getId));
					break;
				case RANDOM:
					Collections.shuffle(filteredAnnouncements);
					break;
			}

			schedule(InternalAnnouncer.builder()
					.index(0)
					.enabled(announcer.isEnabled())
					.announcements(announcer.getAnnouncements())
					.settings(announcer.getSettings())
					.requires(announcer.getRequires())
					.build(), reach, filteredAnnouncements);
		});
	}

	private void schedule(InternalAnnouncer announcer, AnnouncementConditions.Reach reach, List<Announcement> announcements) {
		long delay = announcer.getSettings().getDelay() * 1000L;
		long interval = announcer.getSettings().getInterval() * 1000L;
		int taskId = random.nextInt();

		Logger.debug("Scheduling task #" + taskId + " for announcer with delay=" + delay + "ms, interval=" + interval + "ms");

		scheduler.schedule(PeriodicalRunnableTask.builder()
						.id(taskId)
						.module("chirper")
						.runnable(() -> broadcastNextAnnouncement(announcer, reach, announcements))
						.delay(delay)
						.period(interval)
						.build(),
				true
		);
	}

	private void broadcastNextAnnouncement(
			InternalAnnouncer announcer,
			AnnouncementConditions.Reach reach,
			List<Announcement> announcements
	) {
		if (announcer.getSettings().getMinPlayers() > interactor.getOnlinePlayersCount()) return;

		List<SocialismusPlayer> players = playerRegistry.getPlayers().stream().filter(reach::reaches).toList();
		if (players.isEmpty()) return;

		for (int passed = 0; passed < announcements.size(); passed++) {
			int index = (announcer.getIndex() + passed) % announcements.size();
			Announcement announcement = announcements.get(index);
			if (!broadcaster.broadcast(announcement, players)) continue;

			// One that is not repeated leaves its place to the one after it.
			if (announcement.getSettings().isRepeat()) index++;
			else announcements.remove(index);
			announcer.setIndex(index < announcements.size() ? index : 0);
			return;
		}
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		try {
			conditions.bind();
		} catch (ConditionException exception) {
			Logger.severe("Keeping the announcers and the conditions of the announcements as they were: %s", exception.getMessage());
			return;
		}

		scheduler.cancelByModule("chirper");
		init();
	}
}
