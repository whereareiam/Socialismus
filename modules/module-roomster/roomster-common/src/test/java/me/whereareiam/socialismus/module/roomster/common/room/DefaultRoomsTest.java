package me.whereareiam.socialismus.module.roomster.common.room;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.event.RoomCreatedEvent;
import me.whereareiam.socialismus.module.roomster.api.event.RoomDeletedEvent;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

class DefaultRoomsTest {
	@TempDir
	Path folder;
	private TestRoomster roomster;
	private Rooms rooms;
	private SocialismusPlayer alice;
	private SocialismusPlayer bob;
	private SocialismusPlayer carol;

	@BeforeEach
	void setUp() {
		roomster = new TestRoomster(folder);
		rooms = roomster.get(Rooms.class);
		alice = roomster.player("Alice");
		bob = roomster.player("Bob");
		carol = roomster.player("Carol");
	}

	@Test
	void aRoomBelongsToWhoMadeIt() {
		Room room = roomster.room("raid", alice);

		assertEquals(alice.getUniqueId(), room.getOwner());
		assertEquals(50, room.getCapacity());
		assertEquals(RoomRole.OWNER, rooms.member(room.getId(), alice.getUniqueId()).orElseThrow().getRole());
		verify(roomster.events()).call(any(RoomCreatedEvent.class));
	}

	@Test
	void aNameIsTakenWhateverItsCase() {
		roomster.room("raid", alice);

		assertTrue(rooms.create("RAID", RoomVisibility.PUBLIC, bob).isEmpty());
	}

	@Test
	void aRoomMayChangeTheCaseOfItsOwnName() {
		Room room = roomster.room("raid", alice);

		assertTrue(rooms.rename(room, "Raid"));
		assertEquals("Raid", rooms.find("raid").orElseThrow().getName());
	}

	@Test
	void anOwnerWhoLeavesHandsTheRoomToTheHighestRole() {
		Room room = roomster.room("raid", alice, bob, carol);
		rooms.assign(room, carol.getUniqueId(), "moderator");

		assertTrue(rooms.leave(room, alice.getUniqueId()));

		assertEquals(carol.getUniqueId(), rooms.find("raid").orElseThrow().getOwner());
		assertEquals(RoomRole.OWNER, rooms.member(room.getId(), carol.getUniqueId()).orElseThrow().getRole());
		assertEquals(List.of("Carol", "Bob"), rooms.members(room).stream().map(RoomMember::getName).toList());
	}

	@Test
	void aRoomItsLastMemberLeavesIsGone() {
		Room room = roomster.room("raid", alice);

		assertTrue(rooms.leave(room, alice.getUniqueId()));

		assertTrue(rooms.find("raid").isEmpty());
		verify(roomster.events()).call(any(RoomDeletedEvent.class));
	}

	@Test
	void whoHandsARoomOverGetsTheNextRole() {
		Room room = roomster.room("raid", alice, bob);

		assertTrue(rooms.transfer(room, bob.getUniqueId()));

		assertEquals("moderator", rooms.member(room.getId(), alice.getUniqueId()).orElseThrow().getRole());
		assertFalse(rooms.transfer(room, bob.getUniqueId()));
	}

	@Test
	void theOwnersRoleIsNeverAssigned() {
		Room room = roomster.room("raid", alice, bob);

		assertFalse(rooms.assign(room, bob.getUniqueId(), RoomRole.OWNER));
		assertFalse(rooms.assign(room, alice.getUniqueId(), "member"));
		assertFalse(rooms.assign(room, bob.getUniqueId(), "nobody-defines-it"));
	}

	@Test
	void aDeletedRoomTakesItsMembersAlong() {
		Room room = roomster.room("raid", alice, bob);

		assertTrue(rooms.delete(room));

		assertTrue(rooms.of(bob.getUniqueId()).isEmpty());
		assertFalse(rooms.join(room, carol));
	}
}
