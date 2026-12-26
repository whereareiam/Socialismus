package me.whereareiam.socialismus.module.swapper.api.model.swapper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * A sound the writer of swapped text hears.
 */
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwapSound {
	/**
	 * The sound's key, such as {@code minecraft:entity.experience_orb.pickup}.
	 */
	private String sound;

	/**
	 * How loud it plays.
	 */
	@Builder.Default
	private float volume = 1.0f;

	/**
	 * How high it plays, from {@code 0.5} to {@code 2.0}.
	 */
	@Builder.Default
	private float pitch = 1.0f;
}
