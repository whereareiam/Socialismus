package me.whereareiam.socialismus.module.roomster.common.action;

import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.TestRoomster;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.writing.ContentEdits;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.type.WritingStep;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import static me.whereareiam.socialismus.module.roomster.common.TestRoomster.shown;
import static me.whereareiam.socialismus.module.roomster.common.TestRoomster.told;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomActionsTest {
	@TempDir
	Path folder;
	private TestRoomster roomster;
	private RoomActions actions;
	private Rooms rooms;
	private SocialismusPlayer alice;
	private SocialismusPlayer bob;
	private SocialismusPlayer carol;
	private SocialismusPlayer staff;

	@BeforeEach
	void setUp() {
		roomster = new TestRoomster(folder);
		actions = roomster.get(RoomActions.class);
		rooms = roomster.get(Rooms.class);
		alice = roomster.player("Alice");
		bob = roomster.player("Bob");
		carol = roomster.player("Carol");
		staff = roomster.player("Staff", "socialismus.roomster.manage", "socialismus.roomster.create.public");
	}

	@Test
	void anInvitedPlayerJoins() {
		actions.create(alice, "raid", RoomVisibility.PRIVATE);
		actions.invite(alice, "bob", null);
		assertTrue(told(bob).contains("Alice invites you to the room raid. [Join] [Decline]"), told(bob));

		actions.join(bob, "raid");

		assertTrue(told(bob).contains("You are in the room raid now. Write with /g"), told(bob));
		assertTrue(told(alice).contains("Bob joined the room raid."), told(alice));
		assertTrue(isIn("raid", bob));
	}

	@Test
	void nobodyLearnsOfAPrivateRoom() {
		roomster.room("raid", alice);

		actions.join(bob, "raid");
		assertTrue(told(bob).contains("There is no room raid you may enter."), told(bob));

		actions.list(bob);
		assertTrue(told(bob).contains("There are no rooms."), told(bob));
	}

	@Test
	void onlyStaffMakePublicRooms() {
		actions.create(alice, "market", RoomVisibility.PUBLIC);
		assertTrue(rooms.find("market").isEmpty());
		assertFalse(told(alice).isEmpty());

		actions.create(staff, "market", RoomVisibility.PUBLIC);
		actions.join(bob, "market");
		assertTrue(isIn("market", bob));
	}

	@Test
	void aRefusedNameMakesNoRoom() {
		roomster.writings().add(handler(writing -> writing.refuse()));

		actions.create(alice, "badword", RoomVisibility.PRIVATE);

		assertTrue(rooms.all().isEmpty());
	}

	@Test
	void aRoomGetsTheNameTheHandlersLeft() {
		roomster.room("raid", alice);
		roomster.writings().add(handler(writing ->
				writing.replace(List.of(new ContentEdits.Edit(0, writing.text().length(), Component.text("friends"), false)))));

		actions.rename(alice, "badword", "raid");

		assertTrue(rooms.find("friends").isPresent());
	}

	@Test
	void aNameCensoredIntoNoNameIsRefused() {
		roomster.writings().add(handler(writing ->
				writing.replace(List.of(new ContentEdits.Edit(0, writing.text().length(), Component.text("***"), false)))));

		actions.create(alice, "badword", RoomVisibility.PRIVATE);

		assertTrue(rooms.all().isEmpty());
		assertTrue(told(alice).contains("A room is named with 3 to 24 letters"), told(alice));
	}

	@ParameterizedTest
	@ValueSource(strings = {"ab", "two words", "<red>raid", "raid_1", "abcdefghijklmnopqrstuvwxyz"})
	void aNameHasLettersDigitsAndHyphens(String name) {
		actions.create(alice, name, RoomVisibility.PRIVATE);

		assertTrue(rooms.all().isEmpty());
		assertTrue(told(alice).contains("3 to 24"), told(alice));
	}

	@Test
	void aPlayerOwnsOnlySoManyRooms() {
		for (String name : List.of("one", "two", "three", "four")) actions.create(alice, name, RoomVisibility.PRIVATE);

		assertEquals(3, rooms.all().size());
		assertTrue(told(alice).contains("You may own 3 rooms."), told(alice));
	}

	@Test
	void theLastLimitAPlayerMeetsCounts() {
		RoomsterSettings settings = roomster.get(RoomsterSettings.class);
		settings.getLimits().add(new RoomsterSettings.Limit(-1, -1, 2, ConditionLists.permission("vip")));
		roomster.get(RoomsterConditions.class).bind();
		SocialismusPlayer vip = roomster.player("Vip", "vip");
		for (String name : List.of("one", "two", "three", "four")) actions.create(vip, name, RoomVisibility.PRIVATE);
		assertEquals(4, rooms.all().size());

		rooms.join(rooms.find("one").orElseThrow(), bob);
		actions.invite(vip, "Carol", "one");

		assertTrue(told(vip).contains("The room one is full."), told(vip));
	}

	@Test
	void aPlayerWhoTurnedInvitesOffGetsNone() {
		roomster.room("raid", alice);
		actions.toggleInvites(bob);

		actions.invite(alice, "Bob", null);

		assertTrue(told(alice).contains("Bob cannot be invited."), told(alice));
		assertEquals(1, shown(bob).size());
	}

	@Test
	void anInviteIsNotRepeatedWhileItHolds() {
		roomster.room("raid", alice);
		actions.invite(alice, "Bob", null);

		actions.invite(alice, "Bob", null);

		assertTrue(told(alice).contains("has an invite"), told(alice));
		assertEquals(1, shown(bob).size());
	}

	@Test
	void whoDeclinesIsNotInTheRoomAndTheInviterHears() {
		roomster.room("raid", alice);
		actions.invite(alice, "Bob", null);

		actions.decline(bob, "raid");

		assertTrue(told(alice).contains("Bob declined"), told(alice));
		actions.join(bob, "raid");
		assertFalse(isIn("raid", bob));
	}

	@Test
	void aMemberMayNotKick() {
		roomster.room("raid", alice, bob, carol);

		actions.kick(bob, "Carol", null);

		assertTrue(isIn("raid", carol));
		assertTrue(told(bob).contains("You may not do that in the room raid."), told(bob));
	}

	@Test
	void aModeratorActsOnlyOnLowerRoles() {
		Room room = roomster.room("raid", alice, bob, carol);
		rooms.assign(room, bob.getUniqueId(), "moderator");
		actions.kick(bob, "Alice", null);
		assertTrue(isIn("raid", alice));
		actions.kick(bob, "Bob", null);
		assertTrue(isIn("raid", bob));

		actions.kick(bob, "Carol", null);

		assertFalse(isIn("raid", carol));
		assertTrue(told(carol).contains("Bob removed you from the room raid."), told(carol));
	}

	@Test
	void aBannedPlayerStaysOutUntilUnbanned() {
		Room room = roomster.room("raid", alice, bob);
		rooms.show(room, RoomVisibility.PUBLIC);
		actions.ban(alice, "bob", null);
		assertFalse(isIn("raid", bob));

		actions.join(bob, "raid");
		assertTrue(told(bob).contains("You are banned"), told(bob));
		actions.invite(alice, "Bob", null);
		assertTrue(told(alice).contains("Bob is banned"), told(alice));

		actions.unban(alice, "BOB", null);
		actions.join(bob, "raid");
		assertTrue(isIn("raid", bob));
	}

	@Test
	void whoeverIsBannedWithoutBeingInTheRoomIsNotTold() {
		roomster.room("raid", alice);

		actions.ban(alice, "Bob", null);

		assertTrue(told(alice).contains("banned Bob"), told(alice));
		assertTrue(shown(bob).isEmpty());
	}

	@Test
	void promotingAndDemotingGoStepByStep() {
		Room room = roomster.room("raid", alice, bob);

		actions.promote(alice, "Bob", null);
		assertEquals("moderator", role(room, bob));
		assertTrue(told(bob).contains("Bob is Moderator"), told(bob));
		actions.promote(alice, "Bob", null);
		assertTrue(told(alice).contains("You may not give Bob a higher role."), told(alice));

		actions.demote(alice, "Bob", null);
		actions.demote(alice, "Bob", null);
		assertEquals("member", role(room, bob));
		assertTrue(told(alice).contains("the lowest role"), told(alice));
	}

	@Test
	void aRoleIsGivenByIdOrNameButNeverTheOwners() {
		Room room = roomster.room("raid", alice, bob);

		actions.role(alice, "Bob", "Moderator", null);
		assertEquals("moderator", role(room, bob));

		actions.role(alice, "Bob", "owner", null);
		assertTrue(told(alice).contains("There is no role owner you may give."), told(alice));
	}

	@Test
	void staffManageRoomsTheyAreNotIn() {
		Room room = roomster.room("raid", alice, bob);

		actions.kick(staff, "Bob", "raid");
		assertFalse(isIn("raid", bob));
		actions.kick(staff, "Alice", "raid");
		assertTrue(isIn("raid", alice));
		actions.rename(staff, "calm", "raid");
		assertEquals("calm", rooms.find(room.getId()).orElseThrow().getName());
		actions.delete(staff, "calm");

		assertTrue(rooms.all().isEmpty());
		assertTrue(told(alice).contains("Staff deleted the room calm."), told(alice));
	}

	@Test
	void theCurrentRoomIsTheOneChosenOrJoinedLast() {
		actions.create(alice, "one", RoomVisibility.PRIVATE);
		actions.create(alice, "two", RoomVisibility.PRIVATE);
		Preferences preferences = roomster.get(Preferences.class);
		assertEquals("two", preferences.current(alice.getUniqueId()).orElseThrow().getName());

		actions.use(alice, "one");
		assertEquals("one", preferences.current(alice.getUniqueId()).orElseThrow().getName());
		actions.leave(alice, null);

		assertEquals("two", preferences.current(alice.getUniqueId()).orElseThrow().getName());
	}

	@Test
	void theListShowsOwnRoomsPublicOnesAndInvites() {
		roomster.room("mine", bob);
		roomster.room("raid", alice);
		roomster.room("hidden", alice);
		rooms.create("market", RoomVisibility.PUBLIC, staff);
		actions.invite(alice, "Bob", "raid");

		actions.list(bob);

		String list = told(bob);
		assertTrue(list.contains("- mine (1) your current room"), list);
		assertTrue(list.contains("- raid invited by Alice [Join]"), list);
		assertTrue(list.contains("- market (1) [Join]"), list);
		assertFalse(list.contains("hidden"), list);
	}

	@Test
	void theMembersAreListedWithTheirRoles() {
		roomster.room("raid", alice, bob);
		roomster.quits(bob);

		actions.members(alice, null);

		assertTrue(told(alice).contains("- Alice Owner"), told(alice));
		assertTrue(told(alice).contains("- Bob Member, offline"), told(alice));
	}

	private boolean isIn(String room, SocialismusPlayer player) {
		return rooms.member(rooms.find(room).orElseThrow().getId(), player.getUniqueId()).isPresent();
	}

	private String role(Room room, SocialismusPlayer player) {
		return rooms.member(room.getId(), player.getUniqueId()).orElseThrow().getRole();
	}

	private static WritingHandler handler(Consumer<Writing> handling) {
		return new WritingHandler() {
			@Override
			public @NotNull WritingStep step() {
				return WritingStep.MODERATE;
			}

			@Override
			public void handle(@NotNull Writing writing) {
				handling.accept(writing);
			}
		};
	}
}
