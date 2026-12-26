package me.whereareiam.socialismus.module.warden.common.config.defaults;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenEntry;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Map;

/**
 * The files Warden writes when {@code dictionaries/} is empty. {@code slurs} is empty: which words a server never
 * tolerates is for its admins to say.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DictionariesDefaults {
	/**
	 * Returns the default files by name.
	 *
	 * @return the files
	 */
	public static @NotNull Map<String, WrittenDictionary> files() {
		return Map.of(
				"insults", dictionary("insults", true,
						"arsehole", "asshole", "bastard", "bitch", "bullshit", "cunt", "dickhead", "dumbass", "fuck",
						"fucked", "fucker", "fucking", "motherfucker", "piss off", "prick", "shit", "shitty", "slut",
						"twat", "wanker", "whore"),
				"slurs", dictionary("slurs", true),
				"harmless", dictionary("harmless", false, "Scunthorpe", "Moby Dick"),
				"websites", dictionary("websites", false, "example.com")
		);
	}

	private static WrittenDictionary dictionary(String id, boolean disguised, String... entries) {
		return WrittenDictionary.builder()
				.id(id)
				.disguised(disguised)
				.entries(Arrays.stream(entries).map(WrittenEntry::of).toList())
				.build();
	}
}
