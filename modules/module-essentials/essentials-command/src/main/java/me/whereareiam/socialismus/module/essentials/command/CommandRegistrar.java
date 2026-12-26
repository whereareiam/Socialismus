package me.whereareiam.socialismus.module.essentials.command;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.essentials.api.feature.Features;
import me.whereareiam.socialismus.module.essentials.api.model.config.EssentialsCommands;
import me.whereareiam.socialismus.module.essentials.command.executor.FeaturesCommand;
import me.whereareiam.socialismus.service.CommandService;

import java.util.stream.Stream;

/**
 * Registers Essentials' own command and those of its features, which stay registered while a feature is off.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandRegistrar {
	private final CommandService commandService;
	private final Provider<EssentialsCommands> commands;
	private final Features features;
	private final FeaturesCommand featuresCommand;

	public void registerCommands() {
		Object[] instances = Stream.concat(
				Stream.of(featuresCommand),
				features.all().stream().flatMap(feature -> feature.commands().stream())
		).toArray();

		commandService.registerCommandInstances(commands.get().getCommands(), instances);
	}
}
