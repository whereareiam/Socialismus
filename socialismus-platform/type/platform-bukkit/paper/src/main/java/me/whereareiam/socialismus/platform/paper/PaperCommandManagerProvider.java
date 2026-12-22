package me.whereareiam.socialismus.platform.paper;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.command.CommandManagerProvider;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.paper.mapper.CommandSenderMapper;
import me.whereareiam.socialismus.platform.paper.mapper.CommandSourceStackMapper;
import me.whereareiam.socialismus.type.Version;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.bukkit.CloudBukkitCapabilities;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.LegacyPaperCommandManager;
import org.incendo.cloud.paper.PaperCommandManager;
import org.jetbrains.annotations.NotNull;

@Singleton
public class PaperCommandManagerProvider extends CommandManagerProvider {
	private final Provider<Commands> commands;
	private final Plugin plugin;
	private final CommandSenderMapper commandSenderMapper;
	private final CommandSourceStackMapper commandSourceStackMapper;

	@Inject
	public PaperCommandManagerProvider(
			Provider<Commands> commands,
			Plugin plugin,
			CommandSenderMapper commandSenderMapper,
			CommandSourceStackMapper commandSourceStackMapper
	) {
		this.commands = commands;
		this.plugin = plugin;
		this.commandSenderMapper = commandSenderMapper;
		this.commandSourceStackMapper = commandSourceStackMapper;
	}

	@Override
	protected @NotNull CommandManager<SocialismusSender> create() {
		boolean brigadier = Constants.SERVER_VERSION.isAtLeast(Version.V_1_20_5) && commands.get().getBehavior().isUseBrigadier();

		return brigadier ? createPaperCommandManager() : createLegacyCommandManager();
	}

	private CommandManager<SocialismusSender> createLegacyCommandManager() {
		LegacyPaperCommandManager<SocialismusSender> commandManager = new LegacyPaperCommandManager<>(
				plugin,
				ExecutionCoordinator.asyncCoordinator(),
				commandSenderMapper
		);

		if (commandManager.hasCapability(CloudBukkitCapabilities.NATIVE_BRIGADIER) && commands.get().getBehavior().isUseBrigadier())
			commandManager.registerBrigadier();

		if (commandManager.hasCapability(CloudBukkitCapabilities.ASYNCHRONOUS_COMPLETION) && commands.get().getBehavior().isUseAsyncCompletions())
			commandManager.registerAsynchronousCompletions();

		return commandManager;
	}

	private CommandManager<SocialismusSender> createPaperCommandManager() {
		return PaperCommandManager
				.builder(commandSourceStackMapper)
				.executionCoordinator(ExecutionCoordinator.asyncCoordinator())
				.buildOnEnable(plugin);
	}
}
