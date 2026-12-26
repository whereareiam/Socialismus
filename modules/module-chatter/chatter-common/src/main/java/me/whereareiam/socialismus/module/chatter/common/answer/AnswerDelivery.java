package me.whereareiam.socialismus.module.chatter.common.answer;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.text.TextService;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Gives answers: shows them to their readers, each in their own language, and runs their commands.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class AnswerDelivery {
	/**
	 * The names commands are run for. Without an account check a player picks their name, and one such as {@code @a}
	 * would be a selector in a command.
	 */
	private static final Pattern SAFE_NAME = Pattern.compile("[\\w.*+-]+");

	private final TextService texts;
	private final PlayerRegistry players;
	private final PlatformInteractor platform;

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
		List<String> commands = answer.commands();
		if (commands.isEmpty()) return;

		if (!SAFE_NAME.matcher(answer.getAsker()).matches()) {
			Logger.warn("Not running the commands of the answer %s for %s, whose name could change them", answer.getRule().getId(), answer.getAsker());
			return;
		}

		commands.forEach(platform::runAsConsole);
	}
}
