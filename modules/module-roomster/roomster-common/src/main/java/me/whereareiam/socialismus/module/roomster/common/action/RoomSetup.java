package me.whereareiam.socialismus.module.roomster.common.action;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomName;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.module.roomster.common.access.CreationRules;
import me.whereareiam.socialismus.module.roomster.common.access.RoomAccess;
import me.whereareiam.socialismus.module.roomster.common.access.RoomActor;
import me.whereareiam.socialismus.module.roomster.common.access.RoomLimits;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.news.RoomNews;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Makes, renames, shows, hands over and deletes rooms.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
final class RoomSetup {
	private final Rooms rooms;
	private final RoomAccess access;
	private final RoomLimits limits;
	private final CreationRules creation;
	private final Preferences preferences;
	private final Newsroom newsroom;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	void create(SocialismusPlayer player, String typed, RoomVisibility visibility) {
		Optional<Verdict.Passed> allowed = creation.allows(player, visibility);
		if (allowed.isEmpty() || !limits.mayOwn(player)) return;

		Optional<RoomName> name = creation.name(player, typed);
		if (name.isEmpty()) return;

		String text = name.get().text();
		Optional<Room> room = rooms.create(text, visibility, player);
		if (room.isEmpty()) {
			player.send(messages.rooms().nameTaken(text));
			return;
		}

		allowed.get().record();
		name.get().recordings().record();
		preferences.use(player.getUniqueId(), room.get());
		player.send(messages.rooms().created(text, commands.line(RoomsterCommands.INVITE)));
	}

	void rename(SocialismusPlayer player, String typed, @Nullable String room) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.RENAME);
		if (actor.isEmpty()) return;

		Optional<RoomName> name = creation.name(player, typed);
		if (name.isEmpty()) return;

		String text = name.get().text();
		if (!rooms.rename(actor.get().room(), text)) {
			player.send(messages.rooms().nameTaken(text));
			return;
		}

		name.get().recordings().record();
		newsroom.publish(news(RoomNews.Kind.RENAMED, actor.get()).naming(text));
	}

	void show(SocialismusPlayer player, RoomVisibility visibility, @Nullable String room) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.VISIBILITY);
		if (actor.isEmpty()) return;

		Optional<Verdict.Passed> allowed = creation.allows(player, visibility);
		if (allowed.isEmpty() || !rooms.show(actor.get().room(), visibility)) return;

		allowed.get().record();
		RoomNews.Kind kind = visibility == RoomVisibility.PUBLIC ? RoomNews.Kind.PUBLIC : RoomNews.Kind.PRIVATE;
		newsroom.publish(news(kind, actor.get()));
	}

	void transfer(SocialismusPlayer player, String target, @Nullable String room) {
		Optional<RoomActor> actor = access.enter(player, room);
		if (actor.isEmpty()) return;

		Room owned = actor.get().room();
		if (!actor.get().manages() && !owned.getOwner().equals(player.getUniqueId())) {
			player.send(messages.rooms().refused(owned.getName()));
			return;
		}

		Optional<RoomMember> next = access.named(owned, target);
		if (next.isEmpty()) {
			player.send(messages.members().notInRoom(target, owned.getName()));
			return;
		}

		if (rooms.transfer(owned, next.get().getPlayer()))
			newsroom.publish(news(RoomNews.Kind.OWNER, actor.get()).naming(next.get().getName()));
	}

	void delete(SocialismusPlayer player, String room) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.DELETE);
		if (actor.isEmpty()) return;

		RoomNews news = news(RoomNews.Kind.DELETED, actor.get());
		if (rooms.delete(actor.get().room())) newsroom.publish(news);
	}

	private RoomNews news(RoomNews.Kind kind, RoomActor actor) {
		return RoomNews.of(kind, actor.room(), rooms.members(actor.room())).by(actor.name()).telling(actor.player().getUniqueId());
	}
}
