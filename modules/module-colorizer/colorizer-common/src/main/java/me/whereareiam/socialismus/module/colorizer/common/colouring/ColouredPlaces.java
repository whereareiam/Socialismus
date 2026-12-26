package me.whereareiam.socialismus.module.colorizer.common.colouring;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerSettings;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The places of {@code settings} whose messages are coloured.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ColouredPlaces implements EventListener {
	private static final String EVERY = "*";

	private final Provider<ColorizerSettings> settings;
	private final Writings writings;

	/**
	 * Returns whether what is written there is coloured.
	 *
	 * @param writing the text, with its place and channel
	 * @return whether it is
	 */
	public boolean contain(@NotNull Writing writing) {
		ColorizerSettings current = settings.get();

		return names(current.getPlaces(), writing) && !names(current.getExcluded(), writing);
	}

	private static boolean names(List<String> written, Writing writing) {
		if (written == null) return false;

		String place = writing.getPlace().getName();
		return written.contains(EVERY)
				|| written.contains(place)
				|| writing.channel().map(channel -> written.contains(place + "/" + channel)).orElse(false);
	}

	/**
	 * Warns of every place in {@code settings} that no player can write in.
	 */
	public void check() {
		ColorizerSettings current = settings.get();
		Set<String> known = writings.places().stream().map(WritingPlace::getName).collect(Collectors.toSet());

		Stream.of(current.getPlaces(), current.getExcluded())
				.filter(written -> written != null)
				.flatMap(List::stream)
				.filter(written -> !EVERY.equals(written) && !known.contains(place(written)))
				.distinct()
				.forEach(written -> Logger.warn("Colorizer's settings name the place %s, which is none of those players write in: %s", written, known));
	}

	private static String place(String written) {
		return written.contains("/") ? written.substring(0, written.indexOf('/')) : written;
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		check();
	}
}
