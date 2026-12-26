package me.whereareiam.socialismus.module.swapper.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.module.swapper.api.CatalogService;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.Catalog;
import me.whereareiam.socialismus.module.swapper.api.model.catalog.CatalogCommand;
import me.whereareiam.socialismus.service.CommandService;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Registers the command of every catalog.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CommandRegistrar {
	private final CommandService commandService;
	private final CatalogService catalogs;

	/**
	 * Registers the commands; a catalog without an alias, or with one another catalog took, is logged and gets none.
	 */
	public void registerCommands() {
		Set<String> ids = new HashSet<>();
		Set<String> taken = new HashSet<>();
		for (Catalog catalog : catalogs.catalogs()) {
			CatalogCommand command = catalog.getCommand();
			if (catalog.getId() == null || command == null || command.getAliases() == null || command.getAliases().isEmpty()) {
				Logger.warn("The catalog %s has no command, so nobody can open it", catalog.getId());
				continue;
			}

			List<String> aliases = command.getAliases().stream().map(alias -> alias.toLowerCase(Locale.ROOT)).toList();
			if (!ids.add(catalog.getId()) || aliases.stream().anyMatch(taken::contains)) {
				Logger.warn("The catalog %s is left out, as another one has its id or one of its aliases %s", catalog.getId(), aliases);
				continue;
			}

			taken.addAll(aliases);
			commandService.registerCommandInstance(
					"swapper:" + catalog.getId(),
					definition(command),
					new ShowCommand(catalogs, catalog.getId())
			);
		}
	}

	private static CommandDefinition definition(CatalogCommand command) {
		return CommandDefinition.builder()
				.aliases(command.getAliases())
				.permission(command.getPermission() == null ? "" : command.getPermission())
				.description(command.getDescription() == null ? "" : command.getDescription())
				.usage("{alias} [page]")
				.build();
	}
}
