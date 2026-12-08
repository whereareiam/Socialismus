package me.whereareiam.socialismus.module.chirper.command.executor;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.chirper.api.AnnouncementBroadcaster;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import me.whereareiam.socialismus.module.chirper.api.text.ChirperMessages;
import me.whereareiam.socialismus.service.text.TextService;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Default;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

@Singleton
public class AnnounceCommand {
	private final AnnouncementBroadcaster broadcaster;
	private final TextService texts;
	private final ChirperMessages messages;
	private final Provider<List<Announcement>> announcements;

	@Inject
	public AnnounceCommand(
			@NotNull AnnouncementBroadcaster broadcaster,
			@NotNull TextService texts,
			@NotNull ChirperMessages messages,
			@NotNull Provider<List<Announcement>> announcements
	) {
		this.broadcaster = broadcaster;
		this.texts = texts;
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
			texts.messenger().send(sender, messages.noAnnouncementFound(id));
			return;
		}

		texts.messenger().send(sender, messages.announcementBroadcasted(id));

		broadcaster.broadcast(announcement.get(), simplified);
	}
}
