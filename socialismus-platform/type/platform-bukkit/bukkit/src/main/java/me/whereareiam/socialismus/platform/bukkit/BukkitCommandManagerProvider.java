package me.whereareiam.socialismus.platform.bukkit;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.command.CommandManagerProvider;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.bukkit.mapper.CommandSenderMapper;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.bukkit.CloudBukkitCapabilities;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.LegacyPaperCommandManager;
import org.jetbrains.annotations.NotNull;

@Singleton
public class BukkitCommandManagerProvider extends CommandManagerProvider {
	private final Plugin plugin;

	// Mapper
	private final CommandSenderMapper commandSenderMapper;

	@Inject
	public BukkitCommandManagerProvider(
			Plugin plugin,
			CommandSenderMapper commandSenderMapper
	) {
		this.plugin = plugin;
		this.commandSenderMapper = commandSenderMapper;
	}

	@Override
	protected @NotNull CommandManager<SocialismusSender> create() {
		LegacyPaperCommandManager<SocialismusSender> commandManager = new LegacyPaperCommandManager<>(
				plugin,
				ExecutionCoordinator.asyncCoordinator(),
				commandSenderMapper
		);

		if (commandManager.hasCapability(CloudBukkitCapabilities.ASYNCHRONOUS_COMPLETION))
			commandManager.registerAsynchronousCompletions();

		return commandManager;
	}
}
