package me.whereareiam.socialismus.module.roomster.common.action;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.access.RoomAccess;
import me.whereareiam.socialismus.module.roomster.common.access.RoomActor;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.module.roomster.common.member.RoomBan;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.news.RoomNews;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Removes and bans players, and gives members their roles.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
final class Moderation {
	private final Rooms rooms;
	private final RoomRoles roles;
	private final RoomAccess access;
	private final PlayerRegistry players;
	private final Admissions admissions;
	private final Newsroom newsroom;
	private final RoomsterMessages messages;

	void kick(SocialismusPlayer player, String target, @Nullable String room) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.KICK);
		Optional<RoomMember> member = actor.flatMap(found -> access.target(found, target));
		if (member.isEmpty() || !rooms.leave(actor.get().room(), member.get().getPlayer())) return;

		newsroom.publish(news(RoomNews.Kind.KICKED, actor.get()).about(member.get().getPlayer(), member.get().getName()));
	}

	void ban(SocialismusPlayer player, String target, @Nullable String room) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.BAN);
		if (actor.isEmpty()) return;

		if (access.named(actor.get().room(), target).isPresent()) {
			access.target(actor.get(), target).ifPresent(member -> banMember(actor.get(), member));
			return;
		}

		Optional<SocialismusPlayer> outsider = players.findPlayer(target).filter(player::canSee);
		if (outsider.isEmpty()) {
			player.send(messages.members().unknown(target));
			return;
		}

		// Somebody who was never in the room is not told of it.
		String name = outsider.get().getUsername();
		admissions.ban(new RoomBan(actor.get().room().getId(), outsider.get().getUniqueId(), name));
		newsroom.publish(news(RoomNews.Kind.BANNED, actor.get()).naming(name));
	}

	void unban(SocialismusPlayer player, String target, @Nullable String room) {
		access.with(player, room, RoomRight.BAN).map(RoomActor::room).ifPresent(found -> player.send(
				admissions.unban(found.getId(), target)
						.map(ban -> messages.members().unbanned(ban.name(), found.getName()))
						.orElseGet(() -> messages.members().notBanned(target, found.getName()))
		));
	}

	void role(SocialismusPlayer player, String target, String role, @Nullable String room) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.ROLE);
		Optional<RoomMember> member = actor.flatMap(found -> access.target(found, target));
		if (member.isEmpty()) return;

		Optional<RoomRole> given = givable(actor.get()).stream()
				.filter(candidate -> candidate.getId().equalsIgnoreCase(role) || role.equalsIgnoreCase(candidate.getName()))
				.findFirst();
		if (given.isEmpty()) {
			player.send(messages.members().noRole(role));
			return;
		}

		assign(actor.get(), member.get(), given.get());
	}

	void promote(SocialismusPlayer player, String target, @Nullable String room) {
		step(player, target, room, -1);
	}

	void demote(SocialismusPlayer player, String target, @Nullable String room) {
		step(player, target, room, 1);
	}

	private void step(SocialismusPlayer player, String target, @Nullable String room, int step) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.ROLE);
		Optional<RoomMember> member = actor.flatMap(found -> access.target(found, target));
		if (member.isEmpty()) return;

		// The member's role is one the actor may give, since they may only act on lower ones.
		List<RoomRole> givable = givable(actor.get());
		int index = givable.indexOf(roles.of(member.get())) + step;
		if (index < 0 || index >= givable.size()) {
			String name = member.get().getName();
			player.send(step < 0 ? messages.members().highest(name) : messages.members().lowest(name));
			return;
		}

		assign(actor.get(), member.get(), givable.get(index));
	}

	private void assign(RoomActor actor, RoomMember member, RoomRole role) {
		if (!rooms.assign(actor.room(), member.getPlayer(), role.getId())) return;

		newsroom.publish(news(RoomNews.Kind.ROLE, actor).about(member.getPlayer(), member.getName()).giving(role.getName()));
	}

	private void banMember(RoomActor actor, RoomMember member) {
		admissions.ban(new RoomBan(actor.room().getId(), member.getPlayer(), member.getName()));
		rooms.leave(actor.room(), member.getPlayer());
		newsroom.publish(news(RoomNews.Kind.BANNED, actor).about(member.getPlayer(), member.getName()));
	}

	/**
	 * The roles below the actor's own, the highest first; those below the owner's for who manages every room.
	 */
	private List<RoomRole> givable(RoomActor actor) {
		List<RoomRole> all = roles.all();
		int own = actor.manages() || actor.member() == null ? 0 : all.indexOf(roles.of(actor.member()));

		return all.subList(own + 1, all.size());
	}

	private RoomNews news(RoomNews.Kind kind, RoomActor actor) {
		return RoomNews.of(kind, actor.room(), rooms.members(actor.room())).by(actor.name()).telling(actor.player().getUniqueId());
	}
}
