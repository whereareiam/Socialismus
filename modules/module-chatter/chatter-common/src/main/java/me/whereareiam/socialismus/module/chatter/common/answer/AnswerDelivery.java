package me.whereareiam.socialismus.module.chatter.common.answer;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.PlayerCommands;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Gives answers: shows them to their readers, each in their own language, and runs their commands.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class AnswerDelivery {
	private final TextService texts;
	private final PlayerRegistry players;
	private final PlayerCommands commands;

	/**
	 * Shows an answer.
	 *
	 * @param answer  the answer
	 * @param readers who sees it; those who left meanwhile are passed over
	 */
	public void show(@NotNull Answer answer, @NotNull Collection<? extends SocialismusPlayer> readers) {
		List<? extends SocialismusPlayer> online = readers.stream()
				.filter(reader -> players.getPlayerData(reader.getUniqueId()).isPresent())
				.toList();

		answer.display().ifPresent(display -> texts.messenger().send(online, display));
	}

	/**
	 * Has the console run the answer's commands.
	 *
	 * @param answer the answer
	 */
	public void runCommands(@NotNull Answer answer) {
		List<String> written = answer.getRule().getCommands();
		if (written != null) commands.run("answers." + answer.getRule().getId(), written, answer.getAsker(), Map.of());
	}
}
