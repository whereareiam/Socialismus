package me.whereareiam.socialismus.module.roomster.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.RoomRights;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.config.RolesConfig;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.api.text.GeneratedRoomsterMessages;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.common.action.DefaultRoomActions;
import me.whereareiam.socialismus.module.roomster.common.config.RoomsChatConfig;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RolesProvider;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RoomsChatProvider;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RoomsterCommandsProvider;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RoomsterSettingsProvider;
import me.whereareiam.socialismus.module.roomster.common.role.DefaultRoomRights;
import me.whereareiam.socialismus.module.roomster.common.role.DefaultRoomRoles;
import me.whereareiam.socialismus.module.roomster.common.room.DefaultRooms;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;

/**
 * Binds Roomster's documents, texts and what it offers other modules.
 */
@RequiredArgsConstructor
public class CommonConfiguration extends AbstractModule {
	private final Path workingPath;
	private final boolean dialogue;

	@Override
	protected void configure() {
		bind(Boolean.class).annotatedWith(Names.named("dialogue")).toInstance(dialogue);
		bind(Clock.class).toInstance(Clock.systemUTC());

		bind(RoomsterSettingsProvider.class).asEagerSingleton();
		bind(RoomsterSettings.class).toProvider(RoomsterSettingsProvider.class);
		bind(RolesProvider.class).asEagerSingleton();
		bind(RolesConfig.class).toProvider(RolesProvider.class);
		bind(RoomsChatProvider.class).asEagerSingleton();
		bind(RoomsChatConfig.class).toProvider(RoomsChatProvider.class);
		bind(RoomsterCommandsProvider.class).asEagerSingleton();
		bind(RoomsterCommands.class).toProvider(RoomsterCommandsProvider.class);
		bind(RoomsterMessages.class).toInstance(new GeneratedRoomsterMessages());

		bind(Rooms.class).to(DefaultRooms.class);
		bind(RoomRoles.class).to(DefaultRoomRoles.class);
		bind(RoomRights.class).to(DefaultRoomRights.class);
		bind(RoomActions.class).to(DefaultRoomActions.class);
	}

	@Provides
	@Singleton
	@Named("workingPath")
	Path provideWorkingPath() {
		try {
			return Files.createDirectories(workingPath);
		} catch (IOException failure) {
			throw new UncheckedIOException("Roomster cannot create " + workingPath, failure);
		}
	}
}
