package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.dialogue.api.DialogueService;
import me.whereareiam.socialismus.module.dialogue.api.MessageControlService;
import me.whereareiam.socialismus.module.dialogue.api.MessageDelivery;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueCommands;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.model.config.MessagingFormats;
import me.whereareiam.socialismus.module.dialogue.api.model.config.ModerationFormats;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.api.text.GeneratedDialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.config.provider.DialogueCommandsProvider;
import me.whereareiam.socialismus.module.dialogue.common.config.provider.DialogueSettingsProvider;
import me.whereareiam.socialismus.module.dialogue.common.config.provider.MessagingFormatsProvider;
import me.whereareiam.socialismus.module.dialogue.common.config.provider.ModerationFormatsProvider;
import me.whereareiam.socialismus.module.dialogue.common.control.DefaultMessageControlService;
import me.whereareiam.socialismus.module.dialogue.common.delivery.LocalDelivery;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RequiredArgsConstructor
public class CommonConfiguration extends AbstractModule {
	private final Path workingPath;

	@Override
	protected void configure() {
		// Configuration
		bind(DialogueSettingsProvider.class).asEagerSingleton();
		bind(DialogueSettings.class).toProvider(DialogueSettingsProvider.class);

		bind(DialogueMessages.class).toInstance(new GeneratedDialogueMessages());

		bind(DialogueCommandsProvider.class).asEagerSingleton();
		bind(DialogueCommands.class).toProvider(DialogueCommandsProvider.class);

		bind(MessagingFormatsProvider.class).asEagerSingleton();
		bind(MessagingFormats.class).toProvider(MessagingFormatsProvider.class);

		bind(ModerationFormatsProvider.class).asEagerSingleton();
		bind(ModerationFormats.class).toProvider(ModerationFormatsProvider.class);

		// General
		bind(DialogueService.class).to(DefaultDialogueService.class);
		bind(MessageControlService.class).to(DefaultMessageControlService.class);
		bind(MessageDelivery.class).to(LocalDelivery.class);
	}

	@Provides
	@Singleton
	@Named("workingPath")
	Path provideWorkingPath() {
		return ensureDirectory(workingPath, "workingPath");
	}

	@Provides
	@Singleton
	@Named("formatsPath")
	Path provideFormatsPath() {
		return ensureDirectory(workingPath.resolve("formats"), "formatsPath");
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
