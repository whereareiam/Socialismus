package me.whereareiam.socialismus.module.colorizer.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;

import java.util.ArrayList;
import java.util.List;

/**
 * A colour or gradient players can write in. A file in {@code palettes/} holds a list of them.
 */
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Palette {
	/**
	 * The palette's name, such as {@code sunset}, which players see and type.
	 */
	private String id;

	/**
	 * Whether the palette is offered; the messages of players who chose a disabled one have no colour of their own.
	 */
	@Builder.Default
	private boolean enabled = true;

	/**
	 * Its colours, as {@code "#ff5f6d"} or by name, such as {@code gold}: one colours the whole message, several run
	 * through it as a gradient.
	 */
	@Builder.Default
	private List<String> colors = new ArrayList<>();

	/**
	 * What a player must meet to choose the palette and to write in it, checked with the part sender.
	 */
	@Builder.Default
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements requires = Requirements.none();
}
