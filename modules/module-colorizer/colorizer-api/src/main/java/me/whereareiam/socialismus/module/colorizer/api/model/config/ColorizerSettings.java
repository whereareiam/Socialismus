package me.whereareiam.socialismus.module.colorizer.api.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Colorizer's {@code settings}: where the colours players choose are used. A place is written by its name, such as
 * {@code chat} or {@code dialogue:private}, one of its channels after a slash, such as {@code chat/staff}, and
 * {@code *} means every place.
 */
@Getter
@Setter
@ToString
public class ColorizerSettings {
	/**
	 * The places and channels whose messages are coloured.
	 */
	private List<String> places = new ArrayList<>();

	/**
	 * The places and channels left out of {@code places}.
	 */
	private List<String> excluded = new ArrayList<>();
}
