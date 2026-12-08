package me.whereareiam.socialismus.platform.paper;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.command.CommandManagerProvider;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.paper.mapper.CommandSenderMapper;
import me.whereareiam.socialismus.platform.paper.mapper.CommandSourceStackMapper;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.bukkit.CloudBukkitCapabilities;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.LegacyPaperCommandManager;
import org.incendo.cloud.paper.PaperCommandManager;

@Singleton
public class PaperCommandManagerProvider extends CommandManagerProvider {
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
		super(commands);
		this.plugin = plugin;
		this.commandSenderMapper = commandSenderMapper;
		this.commandSourceStackMapper = commandSourceStackMapper;
	}

	@Override
	protected CommandManager<SocialismusSender> createLegacyCommandManager() {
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

	@Override
	protected CommandManager<SocialismusSender> createPaperCommandManager() {
		return PaperCommandManager
				.builder(commandSourceStackMapper)
				.executionCoordinator(ExecutionCoordinator.asyncCoordinator())
				.buildOnEnable(plugin);
	}

	@Override
	protected CommandManager<SocialismusSender> createVelocityCommandManager() {
		throw new UnsupportedOperationException("VelocityCommandManager is not supported on Paper");
	}
}
