package me.whereareiam.socialismus.common.completion;

import me.whereareiam.socialismus.event.player.SocialismusPlayerAddedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.completion.ChatCompletionSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultChatCompletionsTest {
	private final PlayerRegistry players = mock(PlayerRegistry.class);
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);
	private final DefaultChatCompletions completions = new DefaultChatCompletions(players);

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		when(alice.getUniqueId()).thenReturn(new UUID(0, 1));
		when(players.getPlayers()).thenReturn(List.of(alice));
	}

	@Test
	void theWordsOfEverySourceAreOfferedTogether() {
		completions.add(player -> List.of("@everyone", "@Bob"));
		completions.add(player -> List.of(":smile:", "@Bob"));

		completions.refresh();

		verify(alice).setChatCompletions(List.of("@everyone", "@Bob", ":smile:"));
	}

	@Test
	void aClientHearsOnlyOfChanges() {
		List<String> words = new ArrayList<>(List.of(":smile:"));
		completions.add(player -> words);
		completions.refresh();
		completions.refresh();
		verify(alice, times(1)).setChatCompletions(any());

		words.add(":heart:");
		completions.refresh();

		verify(alice).setChatCompletions(List.of(":smile:", ":heart:"));
	}

	@Test
	void aPlayerWithoutWordsIsToldNothing() {
		completions.add(player -> List.of());

		completions.refresh();
		completions.clear();

		verify(alice, never()).setChatCompletions(any());
	}

	@Test
	void aRemovedSourceTakesItsWordsWithIt() {
		ChatCompletionSource swapper = player -> List.of(":smile:");
		completions.add(player -> List.of("@everyone"));
		completions.add(swapper);
		completions.refresh();

		completions.remove(swapper);
		completions.refresh();

		verify(alice).setChatCompletions(List.of("@everyone"));
	}

	@Test
	void aPlayerWhoJoinsAgainIsOfferedTheSameWordsAgain() {
		completions.add(player -> List.of(":smile:"));
		completions.onAdded(new SocialismusPlayerAddedEvent(alice));
		completions.onAdded(new SocialismusPlayerAddedEvent(alice));

		verify(alice, times(2)).setChatCompletions(List.of(":smile:"));
	}

	@Test
	void aSourceThatFailsLeavesTheOthersWords() {
		completions.add(player -> {
			throw new IllegalStateException("broken");
		});
		completions.add(player -> List.of(":smile:"));

		completions.refresh();

		verify(alice).setChatCompletions(List.of(":smile:"));
	}

	@Test
	void clearingTakesTheWordsBack() {
		completions.add(player -> List.of(":smile:"));
		completions.refresh();

		completions.clear();

		verify(alice).setChatCompletions(List.of());
	}
}
