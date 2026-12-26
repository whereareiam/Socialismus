package me.whereareiam.socialismus.module.swapper.api.model.catalog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * A list players open with a command of its own to see what they can write, such as {@code /emojis}. A file in
 * {@code catalogs/} holds a list of them. A swapper no catalog shows is never listed.
 */
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Catalog {
	/**
	 * The catalog's name, such as {@code emojis}.
	 */
	private String id;

	/**
	 * The command that opens the catalog.
	 */
	private CatalogCommand command;

	/**
	 * The swappers whose swaps are listed, by their id, in this order.
	 */
	@Builder.Default
	private List<String> shows = new ArrayList<>();

	/**
	 * The message that lists them.
	 */
	@Builder.Default
	private CatalogMessage message = new CatalogMessage();
}
