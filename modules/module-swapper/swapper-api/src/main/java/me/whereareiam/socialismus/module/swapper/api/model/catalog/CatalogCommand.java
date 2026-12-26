package me.whereareiam.socialismus.module.swapper.api.model.catalog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * The command that opens a catalog. A changed command applies after a restart.
 */
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogCommand {
	/**
	 * What players may type after the slash, such as {@code emojis}.
	 */
	@Builder.Default
	private List<String> aliases = new ArrayList<>();

	/**
	 * The permission a player needs, everyone when empty.
	 */
	@Builder.Default
	private String permission = "";

	/**
	 * What {@code /socialismus help} says about the command.
	 */
	@Builder.Default
	private String description = "";
}
