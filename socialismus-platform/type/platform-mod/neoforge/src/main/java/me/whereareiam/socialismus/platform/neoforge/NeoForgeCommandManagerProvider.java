package me.whereareiam.socialismus.platform.neoforge;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.command.CommandManagerProvider;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.neoforge.mapper.CommandSourceMapper;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.neoforge.NeoForgeServerCommandManager;
import org.jetbrains.annotations.NotNull;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class NeoForgeCommandManagerProvider extends CommandManagerProvider {
	private final CommandSourceMapper commandSourceMapper;

	@Override
	protected @NotNull CommandManager<SocialismusSender> create() {
		return new NeoForgeServerCommandManager<>(ExecutionCoordinator.asyncCoordinator(), commandSourceMapper);
	}
}
