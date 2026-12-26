package me.whereareiam.socialismus.writing;

import lombok.Getter;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A text a player wrote, on its way through the {@linkplain WritingHandler handlers}. Parts are named by where they
 * stand in {@link #text()}:
 *
 * <pre>{@code
 * int at = writing.text().indexOf("badword");
 * if (at >= 0 && writing.isChangeable(at, at + 7))
 *     writing.replace(List.of(new ContentEdits.Edit(at, at + 7, Component.text("***"))));
 * }</pre>
 */
public final class Writing {
	/**
	 * Where the text was written.
	 */
	@Getter
	private final @NotNull WritingPlace<?> place;
	private final Written written;
	private List<Part> kept = List.of();

	/**
	 * Whether the text was refused, so nobody gets it.
	 */
	@Getter
	private boolean refused;

	/**
	 * Takes up a text.
	 *
	 * @param place   where it was written
	 * @param written what holds it
	 * @param <T>     what holds the text there
	 */
	public <T extends Written> Writing(@NotNull WritingPlace<T> place, @NotNull T written) {
		this.place = place;
		this.written = written;
	}

	/**
	 * Returns the player who wrote the text.
	 *
	 * @return the player
	 */
	public @NotNull SocialismusPlayer sender() {
		return written.getSender();
	}

	/**
	 * Returns which part of the place the text was written in, such as the id of its chat.
	 *
	 * @return the channel, empty where the place has none
	 */
	public @NotNull Optional<String> channel() {
		return written.channel();
	}

	/**
	 * Returns whether the text is meant only for those it is sent to, because of its place or by itself. Whoever
	 * reports on the text, such as to the staff, leaves it out then.
	 *
	 * @return whether nobody else may be shown it
	 */
	public boolean isConfidential() {
		return place.isConfidential() || written.isConfidential();
	}

	/**
	 * Returns what holds the text, for a handler that knows the place.
	 *
	 * @param place the place
	 * @param <T>   what holds the text there
	 * @return what holds the text, empty when it was written elsewhere
	 */
	public <T extends Written> @NotNull Optional<T> in(@NotNull WritingPlace<T> place) {
		return this.place.equals(place) ? Optional.of(place.getType().cast(written)) : Optional.empty();
	}

	/**
	 * Returns the text with its looks.
	 *
	 * @return the content
	 */
	public @NotNull Component content() {
		return written.getContent();
	}

	/**
	 * Returns what the text says, without its looks.
	 *
	 * @return the text
	 */
	public @NotNull String text() {
		return ContentEdits.plain(content());
	}

	/**
	 * Returns whether a part can be replaced: it is text, and no handler before {@linkplain ContentEdits.Edit#kept()
	 * keeps} any of it.
	 *
	 * @param start where the part starts in the text
	 * @param end   where it ends, exclusive
	 * @return whether it can be replaced
	 */
	public boolean isChangeable(int start, int end) {
		return kept.stream().noneMatch(part -> part.overlaps(start, end)) && ContentEdits.changeable(content(), start, end);
	}

	/**
	 * Returns the parts the handlers before keep as they are, such as the tag of a player.
	 *
	 * @return the parts, in the order of the text
	 */
	public @NotNull List<Part> kept() {
		return kept;
	}

	/**
	 * Replaces parts of the text; each replacement takes on the looks of where its part started.
	 *
	 * @param edits the replacements, none overlapping another and each {@linkplain #isChangeable changeable}
	 * @throws IllegalArgumentException when parts overlap or one is not changeable; nothing is replaced then
	 */
	public void replace(@NotNull List<ContentEdits.Edit> edits) {
		List<ContentEdits.Edit> ordered = edits.stream()
				.sorted(Comparator.comparingInt(ContentEdits.Edit::start))
				.toList();
		int end = 0;
		for (ContentEdits.Edit edit : ordered) {
			if (edit.start() < end || !isChangeable(edit.start(), edit.end()))
				throw new IllegalArgumentException("The part from " + edit.start() + " to " + edit.end() + " cannot be replaced");
			end = edit.end();
		}

		written.setContent(ContentEdits.apply(content(), ordered));
		kept = keptAfter(ordered);
	}

	/**
	 * Gives the text other looks, such as colours.
	 *
	 * @param content the content, which says the same
	 * @throws IllegalArgumentException when it says something else
	 */
	public void restyle(@NotNull Component content) {
		if (!ContentEdits.plain(content).equals(text()))
			throw new IllegalArgumentException("Other looks may not change what the text says");

		written.setContent(content);
	}

	/**
	 * Refuses the text without a word, for a handler that told the writer itself.
	 */
	public void refuse() {
		refused = true;
	}

	/**
	 * Refuses the text and tells its writer why.
	 *
	 * @param reason why
	 */
	public void refuse(@NotNull Message reason) {
		refuse();
		sender().send(reason);
	}

	/**
	 * Refuses the text and tells its writer why, such as the reason of a failed condition.
	 *
	 * @param reason why
	 */
	public void refuse(@NotNull Display reason) {
		refuse();
		sender().send(reason);
	}

	/**
	 * Records what a passed verdict records, such as the use of a cooldown, once the text was sent.
	 *
	 * @param verdict the verdict
	 */
	public void whenSent(@NotNull Verdict verdict) {
		written.recordings().add(verdict);
	}

	/**
	 * Does something once the text was sent, and never when it was refused.
	 *
	 * @param action what to do
	 */
	public void whenSent(@NotNull Runnable action) {
		written.recordings().add(action);
	}

	private List<Part> keptAfter(List<ContentEdits.Edit> edits) {
		List<Part> parts = new ArrayList<>();
		for (Part part : kept) parts.add(part.moved(shift(edits, part.start())));
		for (ContentEdits.Edit edit : edits) {
			if (!edit.kept() || edit.length() == 0) continue;

			int start = edit.start() + shift(edits, edit.start());
			parts.add(new Part(start, start + edit.length()));
		}
		parts.sort(Comparator.comparingInt(Part::start));

		return List.copyOf(parts);
	}

	// How far the replacements before a place move it.
	private static int shift(List<ContentEdits.Edit> edits, int before) {
		return edits.stream()
				.filter(edit -> edit.end() <= before)
				.mapToInt(edit -> edit.length() - (edit.end() - edit.start()))
				.sum();
	}

	/**
	 * A part of the text.
	 *
	 * @param start where it starts
	 * @param end   where it ends, exclusive
	 */
	public record Part(int start, int end) {
		/**
		 * Returns whether another part shares any of this one.
		 *
		 * @param start where the other starts
		 * @param end   where it ends, exclusive
		 * @return whether they overlap
		 */
		public boolean overlaps(int start, int end) {
			return start < this.end && this.start < end;
		}

		private Part moved(int by) {
			return new Part(start + by, end + by);
		}
	}
}
