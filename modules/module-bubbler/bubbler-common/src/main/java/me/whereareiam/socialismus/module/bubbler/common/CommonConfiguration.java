package me.whereareiam.socialismus.module.bubbler.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Named;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.bubbler.api.BubbleCoordinationService;
import me.whereareiam.socialismus.module.bubbler.api.model.bubble.Bubble;
import me.whereareiam.socialismus.module.bubbler.api.model.bubble.BubbleMessage;
import me.whereareiam.socialismus.module.bubbler.api.model.config.BubblerCommands;
import me.whereareiam.socialismus.module.bubbler.api.model.config.BubblerSettings;
import me.whereareiam.socialismus.module.bubbler.api.text.BubblerMessages;
import me.whereareiam.socialismus.module.bubbler.api.text.GeneratedBubblerMessages;
import me.whereareiam.socialismus.module.bubbler.common.condition.BubbleConditions;
import me.whereareiam.socialismus.module.bubbler.common.config.provider.BubblerCommandsProvider;
import me.whereareiam.socialismus.module.bubbler.common.config.provider.BubblerSettingsProvider;
import me.whereareiam.socialismus.module.bubbler.common.config.provider.BubblesProvider;
import me.whereareiam.socialismus.module.bubbler.common.processor.BubbleMessageProcessor;
import me.whereareiam.socialismus.module.bubbler.common.worker.BubbleSelector;
import me.whereareiam.socialismus.module.bubbler.common.worker.container.BubbleWriting;
import me.whereareiam.socialismus.module.bubbler.common.worker.container.ContentArranger;
import me.whereareiam.socialismus.module.bubbler.common.worker.container.ContentTimeEvaluator;
import me.whereareiam.socialismus.module.bubbler.common.worker.container.StyleReader;
import me.whereareiam.socialismus.module.bubbler.common.worker.recipient.RecipientResolver;
import me.whereareiam.socialismus.module.bubbler.common.worker.recipient.RecipientSelector;
import me.whereareiam.socialismus.registry.WorkerProcessor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RequiredArgsConstructor
public class CommonConfiguration extends AbstractModule {
	private final Path workingPath;

	@Override
	protected void configure() {
		requestInjection(this);

		// Configuration
		bind(BubblerSettingsProvider.class).asEagerSingleton();
		bind(BubblerSettings.class).toProvider(BubblerSettingsProvider.class);

		bind(BubblerMessages.class).toInstance(new GeneratedBubblerMessages());

		bind(BubblerCommandsProvider.class).asEagerSingleton();
		bind(BubblerCommands.class).toProvider(BubblerCommandsProvider.class);

		bind(BubblesProvider.class).asEagerSingleton();
		bind(new TypeLiteral<List<Bubble>>() {}).toProvider(BubblesProvider.class);

		// General
		bind(BubbleCoordinationService.class).to(BubbleCoordinator.class);
		bind(new TypeLiteral<WorkerProcessor<BubbleMessage>>() {}).to(BubbleMessageProcessor.class);

		bind(RecipientResolver.class).asEagerSingleton();
		bind(RecipientSelector.class).asEagerSingleton();
		bind(BubbleSelector.class).asEagerSingleton();
		bind(StyleReader.class).asEagerSingleton();
		bind(BubbleWriting.class).asEagerSingleton();
		bind(ContentArranger.class).asEagerSingleton();
		bind(ContentTimeEvaluator.class).asEagerSingleton();

		// Conditions
		bind(BubbleConditions.class).asEagerSingleton();
	}

	@Provides
	@Singleton
	@Named("workingPath")
	Path provideWorkingPath() {
		return ensureDirectory(workingPath, "workingPath");
	}

	@Provides
	@Singleton
	@Named("bubblesPath")
	Path provideBubblesPath() {
		return ensureDirectory(workingPath.resolve("bubbles"), "bubblesPath");
	}

	private Path ensureDirectory(Path path, String label) {
		try {
			Files.createDirectories(path);
			return path;
		} catch (IOException e) {
			throw new RuntimeException("Failed to create " + label + " directory", e);
		}
	}
}
