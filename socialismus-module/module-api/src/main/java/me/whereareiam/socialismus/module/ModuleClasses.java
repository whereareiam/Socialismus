package me.whereareiam.socialismus.module;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * The main classes of the modules, through which the rest of Socialismus tells which module a class came with.
 */
public interface ModuleClasses {
	/**
	 * Finds the main class a module was last loaded with.
	 *
	 * @param id the module's id
	 * @return its main class, or empty when no module of that id is loaded
	 */
	@NotNull Optional<Class<?>> main(@NotNull String id);
}
