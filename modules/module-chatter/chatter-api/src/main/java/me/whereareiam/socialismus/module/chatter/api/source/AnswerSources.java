package me.whereareiam.socialismus.module.chatter.api.source;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * The answer sources rules may name, by id. Chatter offers it as the resource
 * {@link me.whereareiam.socialismus.module.chatter.api.ChatterResources#SOURCES}; a module registers its sources while it is
 * enabled and unregisters them when it stops. A rule whose source is not registered is passed over.
 */
public interface AnswerSources {
	/**
	 * Offers a source to the rules.
	 *
	 * @param id     its id, the module's id and a name, such as {@code chatterplus:ai}
	 * @param source the source
	 * @throws IllegalArgumentException when the id has no module's id, or another source has it
	 */
	void register(@NotNull String id, @NotNull AnswerSource source);

	/**
	 * Takes a source away; without one of that id nothing happens.
	 *
	 * @param id the source's id
	 */
	void unregister(@NotNull String id);

	/**
	 * Finds a source.
	 *
	 * @param id the source's id
	 * @return the source
	 */
	@NotNull Optional<AnswerSource> find(@NotNull String id);
}
