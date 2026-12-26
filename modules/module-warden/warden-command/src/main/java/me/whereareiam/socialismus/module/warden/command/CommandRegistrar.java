package me.whereareiam.socialismus.module.warden.command;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenCommands;
import me.whereareiam.socialismus.module.warden.command.executor.ForgiveCommand;
import me.whereareiam.socialismus.module.warden.command.executor.OffencesCommand;
import me.whereareiam.socialismus.service.CommandService;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandRegistrar {
	private final CommandService commandService;
	private final Provider<WardenCommands> commands;
	private final OffencesCommand offences;
	private final ForgiveCommand forgive;

	public void registerCommands() {
		commandService.registerCommandInstances(commands.get().getCommands(), offences, forgive);
	}
}
