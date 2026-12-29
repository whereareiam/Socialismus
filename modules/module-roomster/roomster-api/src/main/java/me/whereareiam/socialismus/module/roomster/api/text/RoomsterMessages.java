package me.whereareiam.socialismus.module.roomster.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Roomster tells players, in {@code modules/roomster/languages/<language>.yml}. Why a condition refused
 * a player is under {@code roomster.denied.}, before Socialismus's {@code socialismus.conditions.denied.}.
 */
@Messages("roomster")
public interface RoomsterMessages {
	Help help();

	Rooms rooms();

	Entry entry();

	Invites invites();

	Members members();

	Writing writing();

	ListingMessages listing();

	Spy spy();

	/**
	 * The room of a message, as {@code {room}} in the rooms chat's format. A click makes it the reader's current one.
	 */
	@Default("{room}")
	Message name(String room);

	/**
	 * What happens to a room as a whole.
	 */
	interface Rooms {
		@Default("{@socialismus.messages.prefix}<white>You made the room <gray>{room}</gray>. Invite players with <gray>{command}</gray>.")
		Message created(String room, String command);

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> deleted the room <gray>{room}</gray>.")
		Message deleted(String actor, String room);

		@Default("{@socialismus.messages.prefix}<white>The room <gray>{room}</gray> was deleted, because nobody wrote in it anymore.")
		Message unused(String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> renamed the room <gray>{room}</gray> to <gray>{name}</gray>.")
		Message renamed(String actor, String room, String name);

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> made the room <gray>{room}</gray> public.")
		Message madePublic(String actor, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> made the room <gray>{room}</gray> private.")
		Message madePrivate(String actor, String room);

		@Default("{@socialismus.messages.prefix}<white>The room <gray>{room}</gray> belongs to <gray>{owner}</gray> now.")
		Message handedOver(String room, String owner);

		@Default("{@socialismus.messages.prefix}<white>There is no room <gray>{room}</gray> you may enter.")
		Message unknown(String room);

		@Default("{@socialismus.messages.prefix}<white>You are in no room. See the rooms with <gray>{command}</gray>.")
		Message none(String command);

		@Default("{@socialismus.messages.prefix}<white>There is a room <gray>{room}</gray> already.")
		Message nameTaken(String room);

		@Default("{@socialismus.messages.prefix}<white>A room is named with {minimum} to {maximum} letters, digits and hyphens.")
		Message nameInvalid(long minimum, long maximum);

		@Default("{@socialismus.messages.prefix}<white>You may own <gray>{limit}</gray> rooms.")
		Message ownsTooMany(long limit);

		@Default("{@socialismus.messages.prefix}<white>You may not make such a room.")
		Message notCreatable();

		@Default("{@socialismus.messages.prefix}<white>You may not do that in the room <gray>{room}</gray>.")
		Message refused(String room);
	}

	/**
	 * Coming into a room and leaving it.
	 */
	interface Entry {
		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> joined the room <gray>{room}</gray>.")
		Message joined(String player, String room);

		@Default("{@socialismus.messages.prefix}<white>You are in the room <gray>{room}</gray> now. Write with <gray>{command}</gray>.")
		Message entered(String room, String command);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> left the room <gray>{room}</gray>.")
		Message left(String player, String room);

		@Default("{@socialismus.messages.prefix}<white>You left the room <gray>{room}</gray>.")
		Message gone(String room);

		@Default("{@socialismus.messages.prefix}<white>You are in the room <gray>{room}</gray> already.")
		Message already(String room);

		@Default("{@socialismus.messages.prefix}<white>You are not in the room <gray>{room}</gray>.")
		Message notInRoom(String room);

		@Default("{@socialismus.messages.prefix}<white>You are banned from the room <gray>{room}</gray>.")
		Message banned(String room);

		@Default("{@socialismus.messages.prefix}<white>The room <gray>{room}</gray> is full.")
		Message full(String room);

		@Default("{@socialismus.messages.prefix}<white>You may be in <gray>{limit}</gray> rooms.")
		Message inTooMany(long limit);
	}

	/**
	 * Inviting players.
	 */
	interface Invites {
		@Default("{@socialismus.messages.prefix}<white>You invited <gray>{player}</gray> to the room <gray>{room}</gray>.")
		Message sent(String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> invites you to the room <gray>{room}</gray>. {join} {decline}")
		Message received(String player, String room, Value join, Value decline);

		@Default("<green>[Join]")
		Message join();

		@Default("<red>[Decline]")
		Message decline();

		@Default("{@socialismus.messages.prefix}<white>You declined the invite to the room <gray>{room}</gray>.")
		Message declined(String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> declined the invite to the room <gray>{room}</gray>.")
		Message refused(String player, String room);

		@Default("{@socialismus.messages.prefix}<white>You have no invite to a room <gray>{room}</gray>.")
		Message none(String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> has an invite to the room <gray>{room}</gray> already.")
		Message pending(String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> is in the room <gray>{room}</gray> already.")
		Message member(String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> is banned from the room <gray>{room}</gray>.")
		Message banned(String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> cannot be invited.")
		Message unwanted(String player);

		@Default("{@socialismus.messages.prefix}<white>Nobody can invite you to rooms anymore.")
		Message off();

		@Default("{@socialismus.messages.prefix}<white>Players can invite you to rooms again.")
		Message on();
	}

	/**
	 * What is done to the members of a room.
	 */
	interface Members {
		@Default("{@socialismus.messages.prefix}<white>There is no player <gray>{player}</gray> here.")
		Message unknown(String player);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> is not in the room <gray>{room}</gray>.")
		Message notInRoom(String player, String room);

		@Default("{@socialismus.messages.prefix}<white>You may only do that to members of a lower role than yours.")
		Message higher();

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> removed <gray>{player}</gray> from the room <gray>{room}</gray>.")
		Message kicked(String actor, String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> removed you from the room <gray>{room}</gray>.")
		Message youKicked(String actor, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> banned <gray>{player}</gray> from the room <gray>{room}</gray>.")
		Message banned(String actor, String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{actor}</gray> banned you from the room <gray>{room}</gray>.")
		Message youBanned(String actor, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> may join the room <gray>{room}</gray> again.")
		Message unbanned(String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> is not banned from the room <gray>{room}</gray>.")
		Message notBanned(String player, String room);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> is <gray>{role}</gray> of the room <gray>{room}</gray> now.")
		Message role(String player, String role, String room);

		@Default("{@socialismus.messages.prefix}<white>There is no role <gray>{role}</gray> you may give.")
		Message noRole(String role);

		@Default("{@socialismus.messages.prefix}<white>You may not give <gray>{player}</gray> a higher role.")
		Message highest(String player);

		@Default("{@socialismus.messages.prefix}<white><gray>{player}</gray> has the lowest role already.")
		Message lowest(String player);
	}

	/**
	 * Writing in a room and reading it.
	 */
	interface Writing {
		@Default("{@socialismus.messages.prefix}<white>You write to the room <gray>{room}</gray> now, with <gray>{command}</gray>.")
		Message current(String room, String command);

		@Default("{@socialismus.messages.prefix}<white>You now write to the room <gray>{room}</gray> in chat; <gray>{command}</gray> again to stop.")
		Message switched(String room, String command);

		@Default("{@socialismus.messages.prefix}<white>You no longer write to the room <gray>{room}</gray> in chat.")
		Message switchedBack(String room);

		@Default("{@socialismus.messages.prefix}<white>You may not write in the room <gray>{room}</gray>.")
		Message refused(String room);

		@Default("{@socialismus.messages.prefix}<white>You no longer see what is written in the room <gray>{room}</gray>.")
		Message muted(String room);

		@Default("{@socialismus.messages.prefix}<white>You see what is written in the room <gray>{room}</gray> again.")
		Message unmuted(String room);
	}

	/**
	 * Staff reading rooms they are not in.
	 */
	interface Spy {
		/**
		 * What {@code /socialspy} calls them.
		 */
		@Default("rooms")
		Message name();

		/**
		 * What who makes or joins a room is told.
		 */
		@Default("{@socialismus.messages.prefix}<white>Staff can read what is written in the room <gray>{room}</gray>.")
		Message notice(String room);
	}

	/**
	 * What the help says of the commands and their arguments. The commands' definitions refer to these texts.
	 */
	interface Help {
		Descriptions descriptions();

		Arguments arguments();
	}

	/**
	 * What each command does.
	 */
	interface Descriptions {
		@Default("Make a room, private or public.")
		Message roomCreate();

		@Default("Invite a player to a room.")
		Message roomInvite();

		@Default("Join a public room or one you are invited to.")
		Message roomJoin();

		@Default("Decline an invite.")
		Message roomDecline();

		@Default("Leave a room.")
		Message roomLeave();

		@Default("Choose the room you write to.")
		Message roomUse();

		@Default("See your rooms, the public ones and your invites.")
		Message roomList();

		@Default("See who is in a room.")
		Message roomMembers();

		@Default("Hide what is written in a room, or show it again.")
		Message roomMute();

		@Default("Turn invites to rooms off, or on again.")
		Message roomInvites();

		@Default("Remove a member from a room.")
		Message roomKick();

		@Default("Keep a player out of a room.")
		Message roomBan();

		@Default("Let a banned player join a room again.")
		Message roomUnban();

		@Default("Give a member a role.")
		Message roomRole();

		@Default("Give a member the next higher role.")
		Message roomPromote();

		@Default("Give a member the next lower role.")
		Message roomDemote();

		@Default("Rename a room.")
		Message roomRename();

		@Default("Let everyone find and join a room.")
		Message roomPublic();

		@Default("Let only invited players join a room.")
		Message roomPrivate();

		@Default("Hand your room over to a member.")
		Message roomTransfer();

		@Default("Delete a room.")
		Message roomDelete();

		@Default("Write to your current room, or switch your chat into it and back.")
		Message roomWrite();
	}

	/**
	 * The names the commands' arguments are shown with.
	 */
	interface Arguments {
		@Default("Name")
		Message name();

		@Default("Room")
		Message room();

		@Default("Role")
		Message role();

		@Default("Visibility")
		Message visibility();
	}
}
