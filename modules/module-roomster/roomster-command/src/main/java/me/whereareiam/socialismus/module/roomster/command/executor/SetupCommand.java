package me.whereareiam.socialismus.module.roomster.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.command.RoomSuggestions;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Making a room, changing it and deleting it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SetupCommand {
	private final RoomActions actions;

	@Definition(RoomsterCommands.CREATE)
	@Command("room create <name> [visibility]")
	public void create(
			@NotNull SocialismusPlayer sender,
			@Argument("name") @NotNull String name,
			@Argument("visibility") @Nullable RoomVisibility visibility
	) {
		actions.create(sender, name, visibility == null ? RoomVisibility.PRIVATE : visibility);
	}

	@Definition(RoomsterCommands.RENAME)
	@Command("room rename <name> [room]")
	public void rename(
			@NotNull SocialismusPlayer sender,
			@Argument("name") @NotNull String name,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.rename(sender, name, room);
	}

	@Definition(RoomsterCommands.PUBLIC)
	@Command("room public [room]")
	public void makePublic(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.show(sender, RoomVisibility.PUBLIC, room);
	}

	@Definition(RoomsterCommands.PRIVATE)
	@Command("room private [room]")
	public void makePrivate(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.show(sender, RoomVisibility.PRIVATE, room);
	}

	@Definition(RoomsterCommands.TRANSFER)
	@Command("room transfer <player> [room]")
	public void transfer(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "player", suggestions = RoomSuggestions.MEMBERS) @NotNull String target,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @Nullable String room
	) {
		actions.transfer(sender, target, room);
	}

	@Definition(RoomsterCommands.DELETE)
	@Command("room delete <room>")
	public void delete(
			@NotNull SocialismusPlayer sender,
			@Argument(value = "room", suggestions = RoomSuggestions.OWN) @NotNull String room
	) {
		actions.delete(sender, room);
	}
}
