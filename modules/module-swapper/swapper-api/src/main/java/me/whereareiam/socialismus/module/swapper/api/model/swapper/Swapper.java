package me.whereareiam.socialismus.module.swapper.api.model.swapper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A group of swaps that look, sound and are allowed alike, such as the emojis of a server. A file in {@code swappers/}
 * holds a list of them.
 */
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Swapper {
	/**
	 * The swapper's name, such as {@code emojis}, by which a catalog shows it.
	 */
	private String id;

	/**
	 * Whether the swapper is used; what a disabled one swaps stays as typed.
	 */
	@Builder.Default
	private boolean enabled = true;

	/**
	 * What readers see when they point at swapped text, where {@code {matched}} is what the player typed; nothing when
	 * absent.
	 */
	private @Nullable String hover;

	/**
	 * What the writer hears once their text was sent; nothing when absent.
	 */
	private @Nullable SwapSound sound;

	/**
	 * How far a character of the swaps' contents moves the text on where a font of a resource pack draws it, in the
	 * game's pixels, so a catalog can put it in columns; when absent, 10, a picture as high as a line and the pixel after
	 * it.
	 */
	private @Nullable Integer glyphWidth;

	/**
	 * Whether players who meet {@code requires} are offered the written forms while they type in chat.
	 */
	@Builder.Default
	private boolean suggest = true;

	/**
	 * What is swapped for what.
	 */
	@Builder.Default
	private List<Swap> swaps = new ArrayList<>();

	/**
	 * What the writer must meet for the swaps, checked with the part sender. Otherwise the text stays as typed and the
	 * writer is told why.
	 */
	@Builder.Default
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements requires = Requirements.none();
}
