package me.whereareiam.socialismus.module.dialogue.common.store;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;

import java.time.Instant;

/**
 * That a player ignores someone, as it is stored.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class IgnoredEntry {
	/**
	 * Whom they ignore.
	 */
	private Participant ignored;

	/**
	 * Since when, which orders the list a player is shown.
	 */
	private Instant since;
}
