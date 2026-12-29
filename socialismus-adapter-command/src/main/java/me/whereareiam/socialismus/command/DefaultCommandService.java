package me.whereareiam.socialismus.command;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.commandant.Commandant;
import me.whereareiam.commandant.cooldown.CommandCooldowns;
import me.whereareiam.commandant.key.CommandantKeys;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.commandant.exception.ExceptionHandlerRegistrar;
import me.whereareiam.socialismus.command.definition.CommandDefinitionAdapter;
import me.whereareiam.socialismus.command.executor.*;
import me.whereareiam.socialismus.command.executor.SpyCommand;
import me.whereareiam.socialismus.command.suggestion.ChatSuggestionProvider;
import me.whereareiam.socialismus.command.suggestion.CrossPlayerProvider;
import me.whereareiam.socialismus.command.suggestion.PlayerSuggestionProvider;
import me.whereareiam.socialismus.command.suggestion.SpySuggestionProvider;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.lifecycle.StartupPhase;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.model.config.Commands;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.service.CommandService;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.internal.CommandRegistrationHandler;
import org.incendo.cloud.meta.CommandMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Implementation of DefaultCommandService for managing and registering commands.
 * Registers the commands of the core, their cooldowns and their exception handlers when the runtime starts; Commandant
 * tells senders about refused commands and cooldowns through Socialismus's messenger.
 */
@Singleton
public class DefaultCommandService implements CommandService, RuntimeLifecycle {
	private final TextService texts;
	private final Provider<Commands> commandsProvider;
	private final Provider<CommandManager<SocialismusSender>> commandManagerProvider;
	private final Injector injector;

	private final Map<String, CommandDefinition> registeredDefinitions = new HashMap<>();
	private CommandCooldowns<SocialismusSender> cooldowns;
	private AnnotationParser<SocialismusSender> annotationParser;

	@Inject
	public DefaultCommandService(
			@NotNull TextService texts,
			@NotNull Provider<Commands> commandsProvider,
			@NotNull Provider<CommandManager<SocialismusSender>> commandManagerProvider,
			@NotNull Injector injector
	) {
		this.texts = texts;
		this.commandsProvider = commandsProvider;
		this.commandManagerProvider = commandManagerProvider;
		this.injector = injector;
	}

	@Override
	public void registerCommand(@NotNull String key, @NotNull CommandDefinition definition, @NotNull Class<?> commandClass) {
		registerCommandInstance(key, definition, injector.getInstance(commandClass));
	}

	@Override
	public void registerCommands(@NotNull Map<String, CommandDefinition> definitions, @NotNull Class<?>... commandClasses) {
		Object[] instances = new Object[commandClasses.length];
		for (int i = 0; i < commandClasses.length; i++) {
			instances[i] = injector.getInstance(commandClasses[i]);
		}

		registerCommandInstances(definitions, instances);
	}

	@Override
	public void registerCommandInstance(@NotNull String key, @NotNull CommandDefinition definition, @NotNull Object commandInstance) {
		registeredDefinitions.put(key, definition);

		// A command without @Definition is described by the key it is registered under, so one class can serve several.
		CommandMeta described = CommandMeta.builder().with(CommandantKeys.DEFINITION_ID, key).build();
		register(createAnnotationParser(described), commandInstance);
	}

	@Override
	public void registerCommandInstances(@NotNull Map<String, CommandDefinition> definitions, @NotNull Object... commandInstances) {
		registeredDefinitions.putAll(definitions);
		registerInternal(commandInstances);
	}

	@Override
	public int getCommandCount() {
		return commandManagerProvider.get().commands().size();
	}

	@Override
	public @NotNull Map<String, CommandDefinition> getRegisteredDefinitions() {
		Map<String, CommandDefinition> allDefinitions = new HashMap<>(registeredDefinitions);
		Commands commands = commandsProvider.get();
		if (commands != null && commands.getCommands() != null) {
			commands.getCommands().forEach(allDefinitions::putIfAbsent);
		}

		return allDefinitions;
	}

	@Override
	public @NotNull StartupPhase phase() {
		return StartupPhase.RUNTIME;
	}

	@Override
	public void initialize() {
		CommandManager<SocialismusSender> commandManager = commandManagerProvider.get();

		cooldowns = CommandCooldowns.register(commandManager, texts.messenger(), SocialismusSender::send);
		registerSuggestionProviders(commandManager);
		registerInternal(
				injector.getInstance(MainCommand.class),
				injector.getInstance(HelpCommand.class),
				injector.getInstance(DebugCommand.class),
				injector.getInstance(ReloadCommand.class),
				injector.getInstance(ClearCommand.class),
				injector.getInstance(ToggleCommand.class),
				injector.getInstance(SpyCommand.class)
		);
		ExceptionHandlerRegistrar.register(commandManager, SocialismusSender::send);
	}

	/**
	 * Leaves the commands registered: the server removes them with the plugin.
	 */
	@Override
	public void shutdown() {
		if (cooldowns != null) cooldowns.close();
		cooldowns = null;
	}

	private void registerInternal(@NotNull Object @NotNull ... commandInstances) {
		if (annotationParser == null) annotationParser = createAnnotationParser(CommandMeta.empty());

		register(annotationParser, commandInstances);
	}

	private void register(@NotNull AnnotationParser<SocialismusSender> parser, @NotNull Object @NotNull ... commandInstances) {
		Collection<Command<SocialismusSender>> parsed = parser.parse(commandInstances);
		processParsedCommands(parsed, commandManagerProvider.get());
	}

	private void processParsedCommands(
			@NotNull Collection<Command<SocialismusSender>> parsedCommands,
			@NotNull CommandManager<SocialismusSender> commandManager
	) {
		CommandDefinitionAdapter adapter = new CommandDefinitionAdapter(texts);
		List<String> rootAliases = resolveRootAliases(lookupDefinition("main"));

		for (Command<SocialismusSender> command : parsedCommands) {
			String definitionId = command.commandMeta().optional(CommandantKeys.DEFINITION_ID).orElse(null);
			CommandDefinition definition = definitionId != null ? lookupDefinition(definitionId) : null;
			boolean sharedRootCommand = definition != null
					&& ("main".equals(definitionId) || isSubcommand(definition));

			Commandant.process(command, commandManager)
					.withDefinition(definition, adapter, sharedRootCommand ? rootAliases : List.of())
					.register();
		}
	}

	private @NotNull AnnotationParser<SocialismusSender> createAnnotationParser(@NotNull CommandMeta undeclared) {
		AnnotationParser<SocialismusSender> parser = new AnnotationParser<>(
				new RecordingCommandManager(commandManagerProvider.get()),
				SocialismusSender.class,
				parameters -> undeclared
		);
		parser.registerBuilderModifier(
				Definition.class,
				(annotation, builder) -> builder.meta(CommandantKeys.DEFINITION_ID, annotation.value())
		);
		return parser;
	}

	private CommandDefinition lookupDefinition(@NotNull String key) {
		CommandDefinition registered = registeredDefinitions.get(key);
		if (registered != null) return registered;

		Commands commands = commandsProvider.get();
		if (commands == null || commands.getCommands() == null) return null;

		return commands.getCommands().get(key);
	}

	private boolean isSubcommand(@NotNull CommandDefinition definition) {
		String usage = definition.getUsage();
		return usage != null && usage.contains("{command}");
	}

	private @NotNull List<String> resolveRootAliases(@Nullable CommandDefinition definition) {
		if (definition == null || definition.getAliases() == null || definition.getAliases().isEmpty())
			return List.of();

		LinkedHashSet<String> resolved = new LinkedHashSet<>();
		for (String alias : definition.getAliases()) {
			if (alias == null) continue;
			String trimmed = alias.trim();
			if (!trimmed.isEmpty()) resolved.add(trimmed);
		}

		return List.copyOf(resolved);
	}

	/**
	 * Registers suggestion providers using Cloud's AnnotationParser with the real command manager.
	 * This ensures suggestions are registered before commands that reference them.
	 */
	private void registerSuggestionProviders(@NotNull CommandManager<SocialismusSender> commandManager) {
		AnnotationParser<SocialismusSender> parser = new AnnotationParser<>(commandManager, SocialismusSender.class);
		parser.parse(
				injector.getInstance(PlayerSuggestionProvider.class),
				injector.getInstance(CrossPlayerProvider.class),
				injector.getInstance(ChatSuggestionProvider.class),
				injector.getInstance(SpySuggestionProvider.class)
		);
	}

	private static final class RecordingCommandManager extends CommandManager<SocialismusSender> {
		private final CommandManager<SocialismusSender> realManager;

		private RecordingCommandManager(@NotNull CommandManager<SocialismusSender> realManager) {
			super(ExecutionCoordinator.simpleCoordinator(), CommandRegistrationHandler.nullCommandRegistrationHandler());
			this.realManager = realManager;
		}

		@Override
		public boolean hasPermission(@NotNull SocialismusSender sender, @NotNull String permission) {
			return true;
		}

		@Override
		public @NotNull org.incendo.cloud.parser.ParserRegistry<SocialismusSender> parserRegistry() {
			return realManager.parserRegistry();
		}
	}
}
