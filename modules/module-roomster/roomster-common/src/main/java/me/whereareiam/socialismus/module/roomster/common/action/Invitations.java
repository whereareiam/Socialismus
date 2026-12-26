package me.whereareiam.socialismus.module.roomster.common.action;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.access.RoomAccess;
import me.whereareiam.socialismus.module.roomster.common.access.RoomActor;
import me.whereareiam.socialismus.module.roomster.common.access.RoomLimits;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.module.roomster.common.member.RoomInvite;
import me.whereareiam.socialismus.module.roomster.common.news.Newsroom;
import me.whereareiam.socialismus.module.roomster.common.news.RoomNews;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Invites players and takes their answers.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
final class Invitations {
	private final RoomAccess access;
	private final RoomLimits limits;
	private final PlayerRegistry players;
	private final Admissions admissions;
	private final Preferences preferences;
	private final RoomsterConditions conditions;
	private final Newsroom newsroom;
	private final RoomsterMessages messages;

	void invite(SocialismusPlayer player, String target, @Nullable String room) {
		Optional<RoomActor> actor = access.with(player, room, RoomRight.INVITE);
		if (actor.isEmpty()) return;

		// A player hidden from the one who invites, such as by a vanish plugin, looks offline to them.
		Optional<SocialismusPlayer> invited = players.findPlayer(target).filter(player::canSee);
		if (invited.isEmpty()) {
			player.send(messages.members().unknown(target));
			return;
		}

		Optional<Message> refusal = refusal(actor.get(), invited.get());
		if (refusal.isPresent()) {
			player.send(refusal.get());
			return;
		}

		Room entered = actor.get().room();
		admissions.invite(new RoomInvite(entered.getId(), invited.get().getUniqueId(), player.getUniqueId(), player.getUsername()));
		player.send(messages.invites().sent(invited.get().getUsername(), entered.getName()));
		newsroom.publish(RoomNews.of(RoomNews.Kind.INVITED, entered, List.of())
				.by(player.getUsername())
				.telling(invited.get().getUniqueId()));
	}

	void decline(SocialismusPlayer player, String room) {
		Optional<RoomActor> actor = access.enter(player, room);
		if (actor.isEmpty()) return;

		Room invitedTo = actor.get().room();
		Optional<RoomInvite> invite = admissions.invite(invitedTo.getId(), player.getUniqueId());
		if (invite.isEmpty()) {
			player.send(messages.invites().none(invitedTo.getName()));
			return;
		}

		admissions.withdraw(invitedTo.getId(), player.getUniqueId());
		player.send(messages.invites().declined(invitedTo.getName()));
		newsroom.publish(RoomNews.of(RoomNews.Kind.DECLINED, invitedTo, List.of())
				.by(player.getUsername())
				.telling(invite.get().inviter()));
	}

	void toggle(SocialismusPlayer player) {
		boolean off = !preferences.isInvitesOff(player.getUniqueId());
		preferences.setInvitesOff(player.getUniqueId(), off);
		player.send(off ? messages.invites().off() : messages.invites().on());
	}

	private Optional<Message> refusal(RoomActor actor, SocialismusPlayer invited) {
		Room room = actor.room();
		String name = invited.getUsername();
		if (access.named(room, name).isPresent()) return Optional.of(messages.invites().member(name, room.getName()));
		if (admissions.isBanned(room.getId(), invited.getUniqueId())) return Optional.of(messages.invites().banned(name, room.getName()));
		if (admissions.invite(room.getId(), invited.getUniqueId()).isPresent()) return Optional.of(messages.invites().pending(name, room.getName()));
		if (!wantsInvites(actor, invited)) return Optional.of(messages.invites().unwanted(name));

		return limits.isFull(room) ? Optional.of(messages.entry().full(room.getName())) : Optional.empty();
	}

	private boolean wantsInvites(RoomActor actor, SocialismusPlayer invited) {
		return !preferences.isInvitesOff(invited.getUniqueId()) && conditions.invites(invited, actor.player());
	}
}
