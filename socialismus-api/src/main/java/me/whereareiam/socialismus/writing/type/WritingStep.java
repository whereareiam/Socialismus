package me.whereareiam.socialismus.writing.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The steps a text a player wrote goes through, in their order, before it is sent. Moderation comes before swaps, so
 * it judges what the player typed: a swap neither hides a link nor adds one the player would be refused for. Colours
 * come last, so they split no word a step before them looks for.
 */
@Getter
@RequiredArgsConstructor
public enum WritingStep {
	/**
	 * Decides whether the player may write here now, such as in a locked chat, whatever the text says.
	 */
	ADMIT(true),

	/**
	 * Judges what the text says: refuses it, or replaces parts of it.
	 */
	MODERATE(true),

	/**
	 * Replaces words by others, such as a shortcut by an emoji.
	 */
	SWAP(false),

	/**
	 * Marks the players the text names.
	 */
	TAG(false),

	/**
	 * Colours the text, without changing what it says.
	 */
	COLOUR(false);

	/**
	 * Whether the step protects others from the text. A text one of its handlers failed to check is refused; at the
	 * other steps it goes on without the handler that failed.
	 */
	private final boolean check;
}
