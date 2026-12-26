package me.whereareiam.socialismus.module.roomster.common.action;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.CommandLines;
import me.whereareiam.socialismus.module.roomster.common.access.RoomAccess;
import me.whereareiam.socialismus.module.roomster.common.access.RoomActor;
import me.whereareiam.socialismus.module.roomster.common.access.RoomLimits;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.news.RoomNews;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Brings players into rooms and out of them, and lets them choose the one they write to.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
final class Entry {
	private final Rooms rooms;
	private final RoomAccess access;
	private final RoomLimits limits;
	private final Admissions admissions;
	private final Preferences preferences;
	private final Newsroom newsroom;
	private final RoomsterMessages messages;
	private final CommandLines commands;

	void join(SocialismusPlayer player, String name) {
		Optional<RoomActor> actor = access.enter(player, name);
		if (actor.isEmpty() || !mayEnter(actor.get())) return;

		Room room = actor.get().room();
		if (!limits.mayJoin(player) || !rooms.join(room, player)) return;

		preferences.use(player.getUniqueId(), room);
		player.send(messages.entry().entered(room.getName(), commands.line(RoomsterCommands.WRITE)));
		newsroom.publish(RoomNews.of(RoomNews.Kind.JOINED, room, rooms.members(room))
				.naming(player.getUsername())
				.except(player.getUniqueId()));
	}

	void leave(SocialismusPlayer player, @Nullable String name) {
		Optional<RoomActor> actor = access.member(player, name);
		if (actor.isEmpty()) return;

		Room room = actor.get().room();
		if (!rooms.leave(room, player.getUniqueId())) return;

		preferences.mute(player.getUniqueId(), room.getId(), false);
		player.send(messages.entry().gone(room.getName()));
		newsroom.publish(RoomNews.of(RoomNews.Kind.LEFT, room, rooms.members(room)).naming(player.getUsername()));
		rooms.find(room.getId())
				.filter(after -> !after.getOwner().equals(room.getOwner()))
				.flatMap(after -> rooms.member(after.getId(), after.getOwner()))
				.ifPresent(owner -> newsroom.publish(RoomNews.of(RoomNews.Kind.OWNER, room, rooms.members(room)).naming(owner.getName())));
	}

	void use(SocialismusPlayer player, String name) {
		access.member(player, name).map(RoomActor::room).ifPresent(room -> {
			preferences.use(player.getUniqueId(), room);
			player.send(messages.writing().current(room.getName(), commands.line(RoomsterCommands.WRITE)));
		});
	}

	void mute(SocialismusPlayer player, @Nullable String name) {
		access.member(player, name).map(RoomActor::room).ifPresent(room -> {
			boolean muted = !preferences.isMuted(player.getUniqueId(), room.getId());
			preferences.mute(player.getUniqueId(), room.getId(), muted);
			player.send(muted ? messages.writing().muted(room.getName()) : messages.writing().unmuted(room.getName()));
		});
	}

	private boolean mayEnter(RoomActor actor) {
		String name = actor.room().getName();
		if (actor.member() != null) return refuse(actor, messages.entry().already(name));
		if (actor.manages()) return true;
		if (admissions.isBanned(actor.room().getId(), actor.player().getUniqueId())) return refuse(actor, messages.entry().banned(name));

		return !limits.isFull(actor.room()) || refuse(actor, messages.entry().full(name));
	}

	private static boolean refuse(RoomActor actor, Message why) {
		actor.player().send(why);

		return false;
	}
}
