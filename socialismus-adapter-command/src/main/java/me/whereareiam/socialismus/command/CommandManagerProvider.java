package me.whereareiam.socialismus.command;

import com.google.inject.Provider;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.type.PlatformType;
import me.whereareiam.socialismus.type.Version;
import org.incendo.cloud.CommandManager;

@RequiredArgsConstructor
public abstract class CommandManagerProvider implements Provider<CommandManager<SocialismusSender>> {
	protected final Provider<Commands> commands;

	private CommandManager<SocialismusSender> commandManager;

	@Override
	public CommandManager<SocialismusSender> get() {
		if (commandManager != null) return commandManager;

		commandManager = switch (PlatformType.getType()) {
			case BUKKIT, SPIGOT -> createLegacyCommandManager();
			case FOLIA, PAPER -> {
				if (Constants.SERVER_VERSION.isAtLeast(Version.V_1_20_5) && commands.get().getBehavior().isUseBrigadier())
					yield createPaperCommandManager();

				yield createLegacyCommandManager();
			}
			case VELOCITY -> createVelocityCommandManager();
			case UNKNOWN -> throw new IllegalStateException("Unknown platform type");
		};

		return commandManager;
	}

	protected abstract CommandManager<SocialismusSender> createLegacyCommandManager();

	protected abstract CommandManager<SocialismusSender> createPaperCommandManager();

	protected abstract CommandManager<SocialismusSender> createVelocityCommandManager();
}
