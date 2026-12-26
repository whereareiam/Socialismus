package me.whereareiam.socialismus.module.warden.api.model.dictionary;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * A file of {@code dictionaries/}: one named list.
 */
@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WrittenDictionary {
	/**
	 * The name rules use it by.
	 */
	private String id;

	/**
	 * Whether words are also found in disguise, such as {@code b.a.d}, {@code b4d} or {@code baaad}.
	 */
	private boolean disguised;

	/**
	 * What is in it.
	 */
	@Builder.Default
	private List<WrittenEntry> entries = new ArrayList<>();
}
