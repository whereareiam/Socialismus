package me.whereareiam.socialismus.module.dialogue.common;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.DialogueResources;
import me.whereareiam.socialismus.module.dialogue.api.MessageControlService;
import me.whereareiam.socialismus.module.dialogue.api.MessageProvider;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.conversation.Conversation;
import me.whereareiam.socialismus.module.dialogue.api.store.DialogueStores;
import me.whereareiam.socialismus.module.dialogue.api.store.IgnoreStore;
import me.whereareiam.socialismus.module.dialogue.common.store.SharedStores;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static me.whereareiam.socialismus.module.dialogue.common.TestDialogue.shown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CurrentMessagingTest {
	@TempDir
	private Path folder;
	private TestDialogue dialogue;

	@BeforeEach
	void setUp() {
		dialogue = new TestDialogue(folder);
	}

	@Test
	void usesTheProviderOfAnotherModuleUntilItStops() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		OutsideProvider outside = new OutsideProvider();
		dialogue.resources().register(DialogueResources.PROVIDER, outside);

		dialogue.service().send(alice, "Bob", "outside");
		dialogue.service().send(alice, "Website", "hello");
		assertEquals(2, outside.accepted.size());
		assertTrue(shown(bob).isEmpty());

		dialogue.resources().unregister(DialogueResources.PROVIDER, outside);
		dialogue.service().send(alice, "Bob", "inside");
		assertEquals(2, outside.accepted.size());
		assertEquals(List.of("PM | Alice -> Bob: inside"), shown(bob));
	}

	@Test
	void aProviderThatOwnsTheIgnoresHasTheOnlyList() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		SocialismusPlayer bob = dialogue.joins("Bob");
		OutsideProvider outside = new OutsideProvider();
		dialogue.resources().register(DialogueResources.PROVIDER, outside);

		dialogue.get(MessageControlService.class).ignore(alice, "Bob");

		verify(outside.ignores).ignore(alice.getUniqueId(), Participant.of(bob));
		assertFalse(dialogue.get(SharedStores.class).ignores().ignores(alice.getUniqueId(), bob.getUniqueId()));
	}

	@Test
	void aProviderThatFailsIsToldToThePlayer() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		dialogue.joins("Bob");
		MessageProvider broken = mock(MessageProvider.class);
		when(broken.accept(any())).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("backend is down")));
		when(broken.unread(any())).thenThrow(new IllegalStateException("backend is down"));
		dialogue.resources().register(DialogueResources.PROVIDER, broken);

		dialogue.service().send(alice, "Bob", "hello");
		dialogue.service().showUnread(alice);

		assertEquals(2, shown(alice).size());
		shown(alice).forEach(line -> assertTrue(line.contains("do not work right now")));
	}

	@Test
	void keepsItsRulesOnTheStoresOfAnotherModule() {
		SocialismusPlayer alice = dialogue.joins("Alice");
		TestDialogue elsewhere = new TestDialogue(folder.resolve("elsewhere"));
		DialogueStores outside = elsewhere.get(SharedStores.class);
		dialogue.resources().register(DialogueResources.STORES, outside);
		dialogue.quits(dialogue.joins("Bob"));

		dialogue.service().send(alice, "Bob", "hello");

		assertEquals(1, outside.waiting().of(TestDataBuilder.participant("Bob").getUniqueId()).size());
		dialogue.resources().unregister(DialogueResources.STORES, outside);
		assertTrue(dialogue.service().unread(dialogue.joins("Bob")).join().isEmpty());
	}

	@Test
	void findsWhatWasOfferedBeforeItStarted() {
		OutsideProvider outside = new OutsideProvider();
		dialogue.events().unregister(dialogue.get(CurrentMessaging.class));
		dialogue.resources().register(DialogueResources.PROVIDER, outside);

		dialogue.get(CurrentMessaging.class).start();

		assertSame(outside, dialogue.get(CurrentMessaging.class).provider());
	}

	/**
	 * A message system that knows a player only a website has, and takes every message.
	 */
	private static final class OutsideProvider implements MessageProvider {
		private final List<Message> accepted = new ArrayList<>();
		private final IgnoreStore ignores = mock(IgnoreStore.class);

		@Override
		public @NotNull CompletableFuture<Optional<Participant>> find(@NotNull String name) {
			return CompletableFuture.completedFuture(Optional.of(TestDataBuilder.participant(name)));
		}

		@Override
		public @NotNull CompletableFuture<MessageOutcome> accept(@NotNull Message message) {
			accepted.add(message);

			return CompletableFuture.completedFuture(new MessageOutcome.Delivered());
		}

		@Override
		public @NotNull CompletableFuture<List<Conversation>> conversations(@NotNull UUID player) {
			return CompletableFuture.completedFuture(List.of());
		}

		@Override
		public @NotNull CompletableFuture<List<Message>> unread(@NotNull UUID player) {
			return CompletableFuture.completedFuture(List.of());
		}

		@Override
		public @NotNull CompletableFuture<Void> read(@NotNull UUID player, @NotNull UUID partner, @NotNull List<Message> shown) {
			return CompletableFuture.completedFuture(null);
		}

		@Override
		public @NotNull Optional<IgnoreStore> ignores() {
			return Optional.of(ignores);
		}
	}
}
