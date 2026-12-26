package me.whereareiam.socialismus.module.essentials.api.feature;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The features of Essentials and which of them run.
 */
public interface Features {
	/**
	 * Returns every feature, running or not.
	 *
	 * @return the features, by their ids
	 */
	@NotNull List<Feature> all();

	/**
	 * Returns whether a feature runs.
	 *
	 * @param id the feature's id
	 * @return whether it runs
	 */
	boolean isRunning(@NotNull String id);
}
