package me.whereareiam.socialismus.module.warden.common.check;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.writing.Writing;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds web and server addresses in a text, with or without {@code https://}. A name without it counts only when it
 * ends like a real one, so a missing space after a full stop, as in {@code ok.so}, is no address.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class Addresses {
	private static final Pattern ADDRESS = Pattern.compile(
			"(?<![\\p{L}\\p{N}_@.-])(?:"
					+ "(?<url>[a-z][a-z0-9+.-]*://[^\\s<>\"]+)"
					+ "|(?<ip>\\d{1,3}(?:\\.\\d{1,3}){3})(?![\\d.]*\\d)(?<ipend>(?::\\d{1,5})?(?:/[^\\s<>\"]*)?)"
					+ "|(?<host>(?:[\\p{L}\\p{N}-]++\\.)+(?<ending>\\p{L}{2,24}))(?![\\p{L}\\p{N}@])(?<end>(?::\\d{1,5})?(?:/[^\\s<>\"]*)?)"
					+ ")",
			Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
	);
	private static final String TRAILING = ".,;:!?)]}'\"";
	/**
	 * Endings of names found in chat; one missing here still counts with {@code https://}, a path or a port.
	 */
	private static final Set<String> ENDINGS = Set.of(
			"com", "net", "org", "info", "biz", "xyz", "online", "site", "store", "shop", "club", "fun", "pro", "live",
			"app", "dev", "cloud", "games", "game", "gg", "io", "co", "tv", "cc", "eu", "uk", "us", "ca", "au", "de",
			"at", "ch", "fr", "nl", "pl", "ru", "su", "ua", "by", "kz", "cz", "sk", "hu", "ro", "bg", "gr", "tr", "es",
			"pt", "it", "se", "fi", "dk", "ee", "lv", "lt", "br", "ar", "mx", "cl", "cn", "jp", "kr", "in", "id", "vn",
			"th", "tk", "ml", "ga", "cf", "gq", "me", "link", "top", "vip", "wtf", "lol", "world", "network", "space",
			"website", "tech", "zone", "ink", "ly", "be", "sh", "рф"
	);
	/**
	 * Endings that are also words, which a sentence without a space after its full stop runs into.
	 */
	private static final Set<String> WORDS = Set.of(
			"at", "be", "by", "fun", "game", "games", "in", "it", "live", "lol", "me", "pro", "so", "top", "us", "wtf", "world"
	);

	static @NotNull List<Writing.Part> find(@NotNull String text) {
		List<Writing.Part> found = new ArrayList<>();
		Matcher matcher = ADDRESS.matcher(text);
		while (matcher.find())
			if (isAddress(matcher)) found.add(new Writing.Part(matcher.start(), end(text, matcher)));

		return found;
	}

	private static boolean isAddress(Matcher matcher) {
		if (matcher.group("url") != null) return true;
		if (matcher.group("ip") != null)
			return Arrays.stream(matcher.group("ip").split("\\.")).allMatch(number -> Integer.parseInt(number) <= 255);
		if (matcher.group("end").length() > 1) return true;

		String ending = matcher.group("ending").toLowerCase(Locale.ROOT);
		if (!ENDINGS.contains(ending)) return false;

		return !WORDS.contains(ending) || matcher.group("host").chars().filter(character -> character == '.').count() > 1;
	}

	// The full stop or bracket after an address belongs to the sentence.
	private static int end(String text, Matcher matcher) {
		int end = matcher.end();
		while (end > matcher.start() + 1 && TRAILING.indexOf(text.charAt(end - 1)) >= 0) end--;

		return end;
	}
}
