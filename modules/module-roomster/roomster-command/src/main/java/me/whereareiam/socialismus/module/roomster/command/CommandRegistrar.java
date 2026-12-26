package me.whereareiam.socialismus.module.roomster.command;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.command.RoomSuggestions;
import me.whereareiam.socialismus.module.roomster.command.executor.MemberCommand;
import me.whereareiam.socialismus.module.roomster.command.executor.RoomCommand;
import me.whereareiam.socialismus.module.roomster.command.executor.SetupCommand;
import me.whereareiam.socialismus.service.CommandService;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandRegistrar {
	private final Injector injector;
	private final CommandService commandService;
	private final Provider<RoomsterCommands> commands;

	public void registerCommands() {
		commandService.registerCommandInstances(
				commands.get().getCommands(),
				injector.getInstance(RoomSuggestions.class),
				injector.getInstance(RoomCommand.class),
				injector.getInstance(MemberCommand.class),
				injector.getInstance(SetupCommand.class)
		);
	}
}
