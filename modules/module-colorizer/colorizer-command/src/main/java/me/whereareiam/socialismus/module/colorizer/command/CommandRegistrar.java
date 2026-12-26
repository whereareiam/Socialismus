package me.whereareiam.socialismus.module.colorizer.command;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerCommands;
import me.whereareiam.socialismus.module.colorizer.command.executor.ChoiceCommand;
import me.whereareiam.socialismus.module.colorizer.command.executor.PickerCommand;
import me.whereareiam.socialismus.module.colorizer.command.executor.SetCommand;
import me.whereareiam.socialismus.service.CommandService;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandRegistrar {
	private final Injector injector;
	private final CommandService commandService;
	private final Provider<ColorizerCommands> commands;

	public void registerCommands() {
		commandService.registerCommandInstances(
				commands.get().getCommands(),
				injector.getInstance(PaletteSuggestions.class),
				injector.getInstance(ChoiceCommand.class),
				injector.getInstance(PickerCommand.class),
				injector.getInstance(SetCommand.class)
		);
	}
}
