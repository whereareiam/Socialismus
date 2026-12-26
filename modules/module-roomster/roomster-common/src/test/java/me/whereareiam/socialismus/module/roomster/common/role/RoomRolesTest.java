package me.whereareiam.socialismus.module.roomster.common.role;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomRights;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.RolePlace;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.RoomMember;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRight;
import me.whereareiam.socialismus.module.roomster.api.model.RoomRole;
import me.whereareiam.socialismus.module.roomster.api.model.config.RolesConfig;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomRolesTest {
	private static final RoomRole GUEST = new RoomRole("bridger:guest", "Guest", List.of("roomster:write"));

	@TempDir
	Path folder;
	private TestRoomster roomster;
	private RoomRoles roles;
	private RoomRights rights;

	@BeforeEach
	void setUp() {
		roomster = new TestRoomster(folder);
		roles = roomster.get(RoomRoles.class);
		rights = roomster.get(RoomRights.class);
	}

	@Test
	void anAddedRoleStandsWhereItsModuleSays() {
		roles.add(GUEST, RolePlace.above("member"));
		assertEquals(List.of("owner", "moderator", "bridger:guest", "member"), ids());

		roles.add(GUEST, RolePlace.above("owner"));
		assertEquals(List.of("owner", "bridger:guest", "moderator", "member"), ids());

		roles.add(GUEST, RolePlace.below("nobody-defines-it"));
		assertEquals(List.of("owner", "moderator", "member", "bridger:guest"), ids());
		assertEquals("member", roles.standard().getId());
	}

	@Test
	void theFileReplacesAnAddedRole() {
		roles.add(new RoomRole("member", "Other", List.of()), RolePlace.above("moderator"));

		assertEquals("Member", roles.find("member").orElseThrow().getName());
	}

	@Test
	void membersOfARoleThatIsGoneCountAsOrdinaryOnesUntilItIsBack() {
		SocialismusPlayer bob = roomster.player("Bob");
		Room room = roomster.room("raid", roomster.player("Alice"), bob);
		roles.add(GUEST, RolePlace.below("member"));
		roomster.get(Rooms.class).assign(room, bob.getUniqueId(), GUEST.getId());

		roles.remove(GUEST.getId());
		assertEquals("member", roles.of(member(room, bob)).getId());

		roles.add(GUEST, RolePlace.below("member"));
		assertEquals(GUEST.getId(), roles.of(member(room, bob)).getId());
	}

	@Test
	void anAddedRightWorksUntilAnAdminNamesIt() {
		SocialismusPlayer bob = roomster.player("Bob");
		Room room = roomster.room("raid", roomster.player("Alice"), bob);
		roomster.get(Rooms.class).assign(room, bob.getUniqueId(), "moderator");
		RoomRight link = RoomRight.of("bridger:link", "moderator");
		rights.add(link);
		assertTrue(rights.holds(member(room, bob), link));

		roomster.get(RolesConfig.class).getRoles().add(new RoomRole("linker", "Linker", List.of("bridger:link")));

		assertFalse(rights.holds(member(room, bob), link));
	}

	@Test
	void anOwnerIsThereWhateverTheFileSays() {
		roomster.get(RolesConfig.class).setRoles(new ArrayList<>());

		assertEquals(List.of("owner", "member"), ids());
		Room room = roomster.room("raid", roomster.player("Alice"));
		assertTrue(rights.holds(member(room, roomster.player("Alice")), RoomRight.DELETE));
	}

	private List<String> ids() {
		return roles.all().stream().map(RoomRole::getId).toList();
	}

	private RoomMember member(Room room, SocialismusPlayer player) {
		return roomster.get(Rooms.class).member(room.getId(), player.getUniqueId()).orElseThrow();
	}
}
