package me.whereareiam.socialismus.common.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.service.PlatformInteractor;
import me.whereareiam.socialismus.service.PlayerCommands;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultPlayerCommands implements PlayerCommands {
	/**
	 * The names commands are run for. Without an account check a player picks their name, and one such as {@code @a}
	 * would be a selector in a command.
	 */
	private static final Pattern SAFE_NAME = Pattern.compile("[\\w.*+-]+");

	private final PlatformInteractor platform;

	@Override
	public void run(@NotNull String source, @NotNull List<String> commands, @NotNull String player, @NotNull Map<String, String> values) {
		if (commands.isEmpty()) return;
		if (!SAFE_NAME.matcher(player).matches()) {
			Logger.warn("Not running the commands of %s for %s, whose name could change them", source, player);
			return;
		}

		for (String command : commands) platform.runAsConsole(filled(command, player, values));
	}

	private static String filled(String command, String player, Map<String, String> values) {
		String filled = command.replace("{player}", player);
		for (Map.Entry<String, String> value : values.entrySet())
			filled = filled.replace("{" + value.getKey() + "}", value.getValue());

		return filled;
	}
}
