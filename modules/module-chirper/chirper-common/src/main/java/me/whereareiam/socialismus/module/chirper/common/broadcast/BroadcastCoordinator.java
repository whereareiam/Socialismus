package me.whereareiam.socialismus.module.chirper.common.broadcast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.module.chirper.api.AnnouncementBroadcaster;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.common.condition.AnnouncementConditions;
import me.whereareiam.socialismus.module.chirper.common.condition.ReadMessages;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class BroadcastCoordinator implements AnnouncementBroadcaster {
    private final Scheduler scheduler;
    private final PlayerRegistry playerRegistry;
    private final TextService texts;
    private final AnnouncementConditions conditions;
    private final ReadMessages readMessages;

	private final Random random = new Random();

    @Override
    public void broadcast(Announcement announcement) {
        broadcast(announcement, playerRegistry.getPlayers());
    }

    @Override
    public boolean broadcast(@NotNull Announcement announcement, @NotNull Collection<SocialismusPlayer> players) {
        Display display = announcement.getDisplay();
        if (display == null || display.isEmpty()) return false;

        Collection<SocialismusPlayer> recipients = conditions.of(announcement)
                .map(places -> players.parallelStream()
                        .filter(places::reaches)
                        .collect(Collectors.toSet()))
                .orElseGet(Set::of);
        if (recipients.isEmpty()) return false;

        readMessages.announced(recipients);
		if (announcement.getSettings().getDelay() > 0) {
			scheduler.schedule(DelayedRunnableTask.builder()
					.id(random.nextInt())
					.module("chirper")
					.delay(announcement.getSettings().getDelay() * 1000L)
					.runnable(() -> sendAnnouncement(announcement, recipients))
					.build());

			return true;
		}

        sendAnnouncement(announcement, recipients);
        return true;
    }

    @Override
    public void broadcast(Announcement announcement, boolean simplified) {
        if (!simplified) {
            broadcast(announcement);
            return;
        }

        Collection<SocialismusPlayer> recipients = playerRegistry.getPlayers();
        readMessages.announced(recipients);
        sendAnnouncement(announcement, recipients);
    }

	private void sendAnnouncement(Announcement announcement, Collection<SocialismusPlayer> recipients) {
		Display display = announcement.getDisplay();
		if (conditions.of(announcement).isEmpty() || display == null || display.isEmpty() || recipients.isEmpty()) return;

		texts.messenger().send(List.copyOf(recipients), display);
	}
}
