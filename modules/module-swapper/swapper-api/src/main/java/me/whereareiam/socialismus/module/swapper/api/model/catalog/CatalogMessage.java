package me.whereareiam.socialismus.module.swapper.api.model.catalog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * How a catalog looks in the chat. In {@code entry} and {@code locked}, {@code {written}} is the first way to write a
 * swap and {@code {content}} the first of what takes its place; {@code {forms}} and {@code {contents}} are all of them.
 */
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class CatalogMessage {
	/**
	 * The lines of the message. The line with {@code {entries}} is repeated for every row of swaps, and the one with
	 * {@code {pages}} is left out when there is one page only.
	 */
	@Builder.Default
	private List<String> format = new ArrayList<>(List.of("{entries}", "{pages}"));

	/**
	 * A swap the player may use. Clicking it puts its {@code {written}} into the player's chat box.
	 */
	@Builder.Default
	private String entry = "{content} {written}";

	/**
	 * A swap the player may not use; when absent, such swaps are not listed.
	 */
	private @Nullable String locked;

	/**
	 * What stands between two swaps of a row.
	 */
	@Builder.Default
	private String separator = "   ";

	/**
	 * How many swaps stand in one row.
	 */
	@Builder.Default
	private int perRow = 1;

	/**
	 * Whether the swaps of a page stand in columns, all as wide as its widest swap, instead of one right after another.
	 */
	@Builder.Default
	private boolean columns = false;

	/**
	 * How many swaps a page lists, over all its rows.
	 */
	@Builder.Default
	private int perPage = 10;
}
