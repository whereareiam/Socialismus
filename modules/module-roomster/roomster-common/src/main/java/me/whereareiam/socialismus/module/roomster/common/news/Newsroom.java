package me.whereareiam.socialismus.module.roomster.common.news;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Tells members what happens in their rooms, on this server and, through {@link RemoteNews}, on the others.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Newsroom {
	private final PlayerRegistry players;
	private final ChatOwnershipService ownership;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	private volatile @Nullable RemoteNews remote;

	/**
	 * Chooses what takes news to the other servers.
	 *
	 * @param remote takes them there, {@code null} when there are no others
	 */
	public void use(@Nullable RemoteNews remote) {
		this.remote = remote;
	}

	/**
	 * Tells everyone the news are for, on every server.
	 *
	 * @param news the news
	 */
	public void publish(@NotNull RoomNews news) {
		deliver(news);

		RemoteNews others = remote;
		if (others != null) others.send(news);
	}

	/**
	 * Tells those of them this server hosts. Where a proxy and a server both do, the one that handles their chat tells
	 * them.
	 *
	 * @param news the news
	 */
	public void deliver(@NotNull RoomNews news) {
		for (UUID recipient : news.recipients())
			players.getPlayerData(recipient)
					.filter(SocialismusPlayer::isHostedHere)
					.filter(ownership::handles)
					.ifPresent(player -> player.send(worded(news, recipient.equals(news.subject()))));
	}

	private Message worded(RoomNews news, boolean subject) {
		return switch (news.kind()) {
			case INVITED -> messages.invites().received(
					news.actor(),
					news.room(),
					commands.button(messages.invites().join(), RoomsterCommands.JOIN, news.room()),
					commands.button(messages.invites().decline(), RoomsterCommands.DECLINE, news.room())
			);
			case DECLINED -> messages.invites().refused(news.actor(), news.room());
			case JOINED -> messages.entry().joined(news.name(), news.room());
			case LEFT -> messages.entry().left(news.name(), news.room());
			case KICKED -> subject
					? messages.members().youKicked(news.actor(), news.room())
					: messages.members().kicked(news.actor(), news.name(), news.room());
			case BANNED -> subject
					? messages.members().youBanned(news.actor(), news.room())
					: messages.members().banned(news.actor(), news.name(), news.room());
			case ROLE -> messages.members().role(news.name(), news.role(), news.room());
			case OWNER -> messages.rooms().handedOver(news.room(), news.name());
			case RENAMED -> messages.rooms().renamed(news.actor(), news.room(), news.name());
			case PUBLIC -> messages.rooms().madePublic(news.actor(), news.room());
			case PRIVATE -> messages.rooms().madePrivate(news.actor(), news.room());
			case DELETED -> messages.rooms().deleted(news.actor(), news.room());
			case UNUSED -> messages.rooms().unused(news.room());
		};
	}
}
