package me.whereareiam.socialismus.platform.velocity;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import me.whereareiam.socialismus.command.CommandManagerProvider;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.velocity.mapper.CommandSourceMapper;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.velocity.VelocityCommandManager;
import org.jetbrains.annotations.NotNull;

@Singleton
public class VelocityCommandManagerProvider extends CommandManagerProvider {
	private final PluginContainer plugin;
	private final ProxyServer proxyServer;

	// Mapper
	private final CommandSourceMapper commandSourceMapper;

	@Inject
	public VelocityCommandManagerProvider(
			PluginContainer plugin,
			ProxyServer proxyServer,
			CommandSourceMapper commandSourceMapper
	) {
		this.plugin = plugin;
		this.proxyServer = proxyServer;
		this.commandSourceMapper = commandSourceMapper;
	}

	@Override
	protected @NotNull CommandManager<SocialismusSender> create() {
		return new VelocityCommandManager<>(
				plugin,
				proxyServer,
				ExecutionCoordinator.asyncCoordinator(),
				commandSourceMapper
		);
	}
}
