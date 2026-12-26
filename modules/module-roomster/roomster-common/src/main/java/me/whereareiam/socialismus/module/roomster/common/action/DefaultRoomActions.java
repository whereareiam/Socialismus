package me.whereareiam.socialismus.module.roomster.common.action;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.chat.RoomFocus;
import me.whereareiam.socialismus.module.roomster.common.chat.RoomWriting;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Hands each action to the class that does it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultRoomActions implements RoomActions {
	private final RoomSetup setup;
	private final Invitations invitations;
	private final Entry entry;
	private final Moderation moderation;
	private final Listing listing;
	private final RoomWriting writing;
	private final RoomFocus focus;

	@Override
	public void create(@NotNull SocialismusPlayer player, @NotNull String name, @NotNull RoomVisibility visibility) {
		setup.create(player, name, visibility);
	}

	@Override
	public void invite(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room) {
		invitations.invite(player, target, room);
	}

	@Override
	public void join(@NotNull SocialismusPlayer player, @NotNull String room) {
		entry.join(player, room);
	}

	@Override
	public void decline(@NotNull SocialismusPlayer player, @NotNull String room) {
		invitations.decline(player, room);
	}

	@Override
	public void leave(@NotNull SocialismusPlayer player, @Nullable String room) {
		entry.leave(player, room);
	}

	@Override
	public void use(@NotNull SocialismusPlayer player, @NotNull String room) {
		entry.use(player, room);
	}

	@Override
	public void list(@NotNull SocialismusPlayer player) {
		listing.rooms(player);
	}

	@Override
	public void members(@NotNull SocialismusPlayer player, @Nullable String room) {
		listing.members(player, room);
	}

	@Override
	public void mute(@NotNull SocialismusPlayer player, @Nullable String room) {
		entry.mute(player, room);
	}

	@Override
	public void toggleInvites(@NotNull SocialismusPlayer player) {
		invitations.toggle(player);
	}

	@Override
	public void kick(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room) {
		moderation.kick(player, target, room);
	}

	@Override
	public void ban(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room) {
		moderation.ban(player, target, room);
	}

	@Override
	public void unban(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room) {
		moderation.unban(player, target, room);
	}

	@Override
	public void role(@NotNull SocialismusPlayer player, @NotNull String target, @NotNull String role, @Nullable String room) {
		moderation.role(player, target, role, room);
	}

	@Override
	public void promote(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room) {
		moderation.promote(player, target, room);
	}

	@Override
	public void demote(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room) {
		moderation.demote(player, target, room);
	}

	@Override
	public void rename(@NotNull SocialismusPlayer player, @NotNull String name, @Nullable String room) {
		setup.rename(player, name, room);
	}

	@Override
	public void show(@NotNull SocialismusPlayer player, @NotNull RoomVisibility visibility, @Nullable String room) {
		setup.show(player, visibility, room);
	}

	@Override
	public void transfer(@NotNull SocialismusPlayer player, @NotNull String target, @Nullable String room) {
		setup.transfer(player, target, room);
	}

	@Override
	public void delete(@NotNull SocialismusPlayer player, @NotNull String room) {
		setup.delete(player, room);
	}

	@Override
	public void write(@NotNull SocialismusPlayer player, @NotNull String text) {
		writing.write(player, text);
	}

	@Override
	public void switchChat(@NotNull SocialismusPlayer player) {
		focus.toggle(player);
	}
}
