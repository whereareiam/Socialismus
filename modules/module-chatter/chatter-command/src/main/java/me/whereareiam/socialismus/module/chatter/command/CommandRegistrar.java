package me.whereareiam.socialismus.module.chatter.command;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.chatter.api.model.config.ChatterCommands;
import me.whereareiam.socialismus.service.CommandService;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandRegistrar {
	private final CommandService commandService;
	private final Provider<ChatterCommands> commands;
	private final AskCommand ask;

	public void registerCommands() {
		commandService.registerCommandInstances(commands.get().getCommands(), ask);
	}
}
