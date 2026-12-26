package me.whereareiam.socialismus.module.essentials.api.feature;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A part of Essentials an administrator turns on and off in its own file, {@code modules/essentials/features/<id>},
 * also while the server runs: {@code /socialismus reload} starts what was turned on and stops what was turned off.
 */
public interface Feature {
	/**
	 * Returns the feature's id, which names its file and what {@code /socialismus features} lists.
	 *
	 * @return the id
	 */
	@NotNull String getId();

	/**
	 * Returns whether the feature's file, as it was read last, turns it on.
	 *
	 * @return whether it should run
	 */
	boolean isEnabled();

	/**
	 * Starts the feature.
	 *
	 * @throws RuntimeException when its file cannot be used, such as a list that names an unknown condition; nothing
	 *                          of it runs then
	 */
	void start();

	/**
	 * Takes over its file, which was read again while the feature runs.
	 *
	 * @throws RuntimeException when the file cannot be used; the feature runs on as it was
	 */
	void reload();

	/**
	 * Stops the feature, so nothing of it affects a player.
	 */
	void stop();

	/**
	 * Returns the feature's commands, objects with Cloud's annotations. They are registered once, whether the feature
	 * runs or not, so one that needs it says that it is off.
	 *
	 * @return the commands
	 */
	default @NotNull List<Object> commands() {
		return List.of();
	}
}
