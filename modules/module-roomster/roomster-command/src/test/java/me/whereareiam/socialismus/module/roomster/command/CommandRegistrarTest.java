package me.whereareiam.socialismus.module.roomster.command;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.commandant.key.CommandantKeys;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.config.defaults.RoomsterCommandsDefaults;
import me.whereareiam.socialismus.module.roomster.common.member.Admissions;
import me.whereareiam.socialismus.module.roomster.common.member.Preferences;
import me.whereareiam.socialismus.service.CommandService;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.internal.CommandRegistrationHandler;
import org.incendo.cloud.suggestion.SuggestionProvider;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * The commands as Cloud reads them, with the arguments they pass on.
 */
class CommandRegistrarTest {
	private final RoomActions actions = mock(RoomActions.class);
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);
	private final RoomsterCommands commands = new RoomsterCommandsDefaults().supply(new RoomsterCommands());
	private final CommandManager<SocialismusSender> manager = new OpenManager();

	@BeforeEach
	void setUp() {
		CommandService service = mock(CommandService.class);
		doAnswer(invocation -> register(Arrays.copyOfRange(invocation.getArguments(), 1, invocation.getArguments().length)))
				.when(service).registerCommandInstances(any(), any(Object[].class));

		Injector injector = Guice.createInjector(new AbstractModule() {
			@Override
			protected void configure() {
				bind(RoomActions.class).toInstance(actions);
				bind(Rooms.class).toInstance(mock(Rooms.class));
				bind(RoomRoles.class).toInstance(mock(RoomRoles.class));
				bind(Preferences.class).toInstance(mock(Preferences.class));
				bind(Admissions.class).toInstance(mock(Admissions.class));
				bind(CommandService.class).toInstance(service);
				bind(RoomsterCommands.class).toInstance(commands);
			}
		});
		injector.getInstance(CommandRegistrar.class).registerCommands();
	}

	@Test
	void everyCommandOfTheFileExists() {
		Set<String> registered = manager.commands().stream()
				.map(command -> command.commandMeta().get(CommandantKeys.DEFINITION_ID))
				.collect(Collectors.toSet());

		assertEquals(commands.getCommands().keySet(), registered);
	}

	@Test
	void aRoomIsPrivateUnlessSaidOtherwise() {
		run("room create raid");
		run("room create market public");

		verify(actions).create(alice, "raid", RoomVisibility.PRIVATE);
		verify(actions).create(alice, "market", RoomVisibility.PUBLIC);
	}

	@Test
	void aRoomLeftOutIsTheCurrentOne() {
		run("room kick Bob");
		run("room kick Bob raid");

		verify(actions).kick(alice, "Bob", null);
		verify(actions).kick(alice, "Bob", "raid");
	}

	@Test
	void theWholeLineIsWritten() {
		run("g over here, all of you");

		verify(actions).write(alice, "over here, all of you");
	}

	@Test
	void theCommandAloneSwitchesTheChat() {
		run("g");

		verify(actions).switchChat(alice);
	}

	private void run(String line) {
		manager.commandExecutor().executeCommand(alice, line).join();
	}

	private Object register(Object... instances) {
		AnnotationParser<SocialismusSender> parser = new AnnotationParser<>(manager, SocialismusSender.class);
		parser.registerBuilderModifier(Definition.class, (definition, builder) -> builder.meta(CommandantKeys.DEFINITION_ID, definition.value()));
		parser.parse(instances);

		return null;
	}

	private static final class OpenManager extends CommandManager<SocialismusSender> {
		private OpenManager() {
			super(ExecutionCoordinator.simpleCoordinator(), CommandRegistrationHandler.nullCommandRegistrationHandler());
			parserRegistry().registerSuggestionProvider("crossPlayers", SuggestionProvider.noSuggestions());
		}

		@Override
		public boolean hasPermission(@NotNull SocialismusSender sender, @NotNull String permission) {
			return true;
		}
	}
}
