package me.whereareiam.socialismus.command;

import com.google.inject.Injector;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.service.text.TextService;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Default;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.internal.CommandRegistrationHandler;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class DefaultCommandServiceTest {
	private final List<String> ran = new ArrayList<>();
	private final SocialismusSender sender = mock(SocialismusSender.class);
	private final CommandManager<SocialismusSender> manager = new TestManager();
	private final DefaultCommandService service = new DefaultCommandService(
			mock(TextService.class),
			Commands::new,
			() -> manager,
			mock(Injector.class)
	);

	@Test
	void oneClassServesACommandPerKey() {
		service.registerCommandInstance("list:emojis", definition("emojis", "emoji"), new ListCommand("emojis"));
		service.registerCommandInstance("list:phrases", definition("phrases"), new ListCommand("phrases"));

		run("emojis");
		run("emoji 2");
		run("phrases 3");

		assertEquals(List.of("emojis 1", "emojis 2", "phrases 3"), ran);
	}

	@Test
	void aDisabledDefinitionRegistersNothing() {
		CommandDefinition definition = definition("emojis");
		definition.setEnabled(false);

		service.registerCommandInstance("list:emojis", definition, new ListCommand("emojis"));

		assertEquals(0, service.getCommandCount());
	}

	@Test
	void aDeclaredDefinitionStillNamesItsCommand() {
		service.registerCommandInstance("declared", definition("renamed"), new DeclaredCommand());

		run("renamed");

		assertEquals(List.of("declared"), ran);
	}

	private void run(String input) {
		manager.commandExecutor().executeCommand(sender, input).join();
	}

	private static CommandDefinition definition(String... aliases) {
		return CommandDefinition.builder()
				.enabled(true)
				.aliases(List.of(aliases))
				.permission("")
				.usage("{alias} [page]")
				.build();
	}

	public final class ListCommand {
		private final String list;

		private ListCommand(String list) {
			this.list = list;
		}

		@Command("list [page]")
		public void show(SocialismusSender sender, @Argument("page") @Default("1") int page) {
			ran.add(list + " " + page);
		}
	}

	public final class DeclaredCommand {
		@Definition("declared")
		@Command("declared [page]")
		public void show(SocialismusSender sender, @Argument("page") @Default("1") int page) {
			ran.add("declared");
		}
	}

	private static final class TestManager extends CommandManager<SocialismusSender> {
		private TestManager() {
			super(ExecutionCoordinator.simpleCoordinator(), CommandRegistrationHandler.nullCommandRegistrationHandler());
		}

		@Override
		public boolean hasPermission(@NotNull SocialismusSender sender, @NotNull String permission) {
			return true;
		}
	}
}
