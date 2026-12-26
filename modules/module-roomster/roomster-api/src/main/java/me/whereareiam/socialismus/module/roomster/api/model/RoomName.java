package me.whereareiam.socialismus.module.roomster.api.model;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.util.ComponentUtil;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Written;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * The name a player gives a room, on its way through what checks and changes the texts players write.
 */
@Getter
public class RoomName implements Written {
	/**
	 * Names of rooms as a place where players write.
	 */
	public static final WritingPlace<RoomName> PLACE = WritingPlace.of("roomster:name", RoomName.class);

	/**
	 * The player who names the room.
	 */
	private final @NotNull SocialismusPlayer sender;

	/**
	 * The name.
	 */
	@Setter
	private @NotNull Component content;

	/**
	 * What is recorded once the room has the name.
	 */
	@Accessors(fluent = true)
	private final @NotNull Recordings recordings = new Recordings();

	/**
	 * Takes up a name.
	 *
	 * @param sender the player who names the room
	 * @param name   the name as they typed it
	 */
	public RoomName(@NotNull SocialismusPlayer sender, @NotNull String name) {
		this.sender = sender;
		this.content = Component.text(name);
	}

	/**
	 * Returns the name itself.
	 *
	 * @return the name
	 */
	public @NotNull String text() {
		return ComponentUtil.toPlain(content);
	}
}
