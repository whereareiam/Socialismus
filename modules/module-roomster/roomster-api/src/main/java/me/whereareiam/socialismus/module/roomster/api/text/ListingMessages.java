package me.whereareiam.socialismus.module.roomster.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;

/**
 * What {@code /room list} and {@code /room members} show.
 */
public interface ListingMessages {
	@Default({"{@socialismus.messages.prefix}<white>Rooms:", "{entries}"})
	Message rooms(Value entries);

	@Default("{@socialismus.messages.prefix}<white>There are no rooms. Make one with <gray>{command}</gray>.")
	Message noRooms(String command);

	@Default("<gray>- <green>{room}</green> <dark_gray>({members})</dark_gray> <gray>your current room")
	Message current(String room, long members);

	@Default("<gray>- <white>{room}</white> <dark_gray>({members})</dark_gray> {use}")
	Message joined(String room, long members, Value use);

	@Default("<green>[Use]")
	Message use();

	@Default("<gray>- <white>{room}</white> <dark_gray>({members})</dark_gray> {join}")
	Message open(String room, long members, Value join);

	@Default("<gray>- <white>{room}</white> <gray>invited by {player}</gray> {join}")
	Message invited(String room, String player, Value join);

	@Default({"{@socialismus.messages.prefix}<white>Members of <gray>{room}</gray>:", "{entries}"})
	Message members(String room, Value entries);

	@Default("<gray>- <green>{player}</green> <dark_gray>{role}")
	Message online(String player, String role);

	@Default("<gray>- {player} <dark_gray>{role}, offline")
	Message offline(String player, String role);
}
