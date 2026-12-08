package me.whereareiam.socialismus.module.chirper.command.executor;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.chirper.api.AnnouncementBroadcaster;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.api.text.ChirperMessages;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Default;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

@Singleton
public class AnnounceCommand {
	private final AnnouncementBroadcaster broadcaster;
	private final ChirperMessages messages;
	private final Provider<List<Announcement>> announcements;

	@Inject
	public AnnounceCommand(
			@NotNull AnnouncementBroadcaster broadcaster,
			@NotNull ChirperMessages messages,
			@NotNull Provider<List<Announcement>> announcements
	) {
		this.broadcaster = broadcaster;
		this.messages = messages;
		this.announcements = announcements;
	}

	@Definition("announce")
	@Command("socialismus announce <id> [simplified]")
	public void command(
			@NotNull SocialismusSender sender,
			@Argument("id") @NotNull String id,
			@Argument("simplified") @Default("false") boolean simplified
	) {
		Optional<Announcement> announcement = announcements.get().stream()
				.filter(a -> a.getId().equals(id))
				.findFirst();

		if (announcement.isEmpty()) {
			sender.send(messages.noAnnouncementFound(id));
			return;
		}

		sender.send(messages.announcementBroadcasted(id));

		broadcaster.broadcast(announcement.get(), simplified);
	}
}
