package me.whereareiam.socialismus.module.roomster.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.command.RoomSuggestions;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What is done to the members of a room.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MemberCommand {
	private final RoomActions actions;

	@Definition(RoomsterCommands.INVITE)
	@Command("room invite <player> [room]")
	public void invite(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "player", suggestions = "crossPlayers") @NotNull String target,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.invite(sender, target, room);
	}

	@Definition(RoomsterCommands.KICK)
	@Command("room kick <player> [room]")
	public void kick(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "player", suggestions = RoomSuggestions.MEMBERS) @NotNull String target,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.kick(sender, target, room);
	}

	@Definition(RoomsterCommands.BAN)
	@Command("room ban <player> [room]")
	public void ban(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "player", suggestions = "crossPlayers") @NotNull String target,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.ban(sender, target, room);
	}

	@Definition(RoomsterCommands.UNBAN)
	@Command("room unban <player> [room]")
	public void unban(
			@NotNull SocialismusPlayer sender,
			@Argument("player") @NotNull String target,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.unban(sender, target, room);
	}

	@Definition(RoomsterCommands.ROLE)
	@Command("room role <player> <role> [room]")
	public void role(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "player", suggestions = RoomSuggestions.MEMBERS) @NotNull String target,
			@Argument(value = "role", suggestions = RoomSuggestions.ROLES) @NotNull String role,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.role(sender, target, role, room);
	}

	@Definition(RoomsterCommands.PROMOTE)
	@Command("room promote <player> [room]")
	public void promote(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "player", suggestions = RoomSuggestions.MEMBERS) @NotNull String target,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.promote(sender, target, room);
	}

	@Definition(RoomsterCommands.DEMOTE)
	@Command("room demote <player> [room]")
	public void demote(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "player", suggestions = RoomSuggestions.MEMBERS) @NotNull String target,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.demote(sender, target, room);
	}
}
