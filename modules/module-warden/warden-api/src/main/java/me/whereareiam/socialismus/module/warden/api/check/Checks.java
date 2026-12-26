package me.whereareiam.socialismus.module.warden.api.check;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * The checks rules may name. Warden has {@code words}, {@code links}, {@code repeated}, {@code flood} and
 * {@code caps}, and offers this as the resource {@link me.whereareiam.socialismus.module.warden.api.WardenResources#CHECKS}:
 * a module registers its own while it is enabled and unregisters them when it stops. A rule whose check is not
 * registered is off.
 */
public interface Checks {
	/**
	 * Offers a check to the rules.
	 *
	 * @param name  its name, the module's id and a name, such as {@code mymodule:toxicity}
	 * @param check the check
	 * @throws IllegalArgumentException when the name has no module's id, or another check has it
	 */
	void register(@NotNull String name, @NotNull Check<?> check);

	/**
	 * Takes a check away; without one of that name nothing happens.
	 *
	 * @param name the check's name
	 */
	void unregister(@NotNull String name);

	/**
	 * Finds a check.
	 *
	 * @param name the check's name
	 * @return the check
	 */
	@NotNull Optional<Check<?>> find(@NotNull String name);
}
