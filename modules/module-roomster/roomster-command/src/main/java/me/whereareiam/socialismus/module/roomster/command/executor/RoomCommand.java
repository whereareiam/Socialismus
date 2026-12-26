package me.whereareiam.socialismus.module.roomster.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.command.RoomSuggestions;
import org.incendo.cloud.annotation.specifier.Greedy;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What players do with rooms they are in or come into.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RoomCommand {
	private final RoomActions actions;

	@Definition(RoomsterCommands.JOIN)
	@Command("room join <room>")
	public void join(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.JOINABLE) @NotNull String room
	) {
		actions.join(sender, room);
	}

	@Definition(RoomsterCommands.DECLINE)
	@Command("room decline <room>")
	public void decline(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.JOINABLE) @NotNull String room
	) {
		actions.decline(sender, room);
	}

	@Definition(RoomsterCommands.LEAVE)
	@Command("room leave [room]")
	public void leave(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.leave(sender, room);
	}

	@Definition(RoomsterCommands.USE)
	@Command("room use <room>")
	public void use(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @NotNull String room
	) {
		actions.use(sender, room);
	}

	@Definition(RoomsterCommands.LIST)
	@Command("room list")
	public void list(@NotNull SocialismusPlayer sender) {
		actions.list(sender);
	}

	@Definition(RoomsterCommands.MEMBERS)
	@Command("room members [room]")
	public void members(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.members(sender, room);
	}

	@Definition(RoomsterCommands.MUTE)
	@Command("room mute [room]")
	public void mute(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.mute(sender, room);
	}

	@Definition(RoomsterCommands.INVITES)
	@Command("room invites")
	public void invites(@NotNull SocialismusPlayer sender) {
		actions.toggleInvites(sender);
	}

	@Definition(RoomsterCommands.WRITE)
	@Command("g [message]")
	public void write(@NotNull SocialismusPlayer sender, @Argument("message") @Greedy @Nullable String message) {
		if (message == null) {
			actions.switchChat(sender);
			return;
		}

		actions.write(sender, message);
	}
}
