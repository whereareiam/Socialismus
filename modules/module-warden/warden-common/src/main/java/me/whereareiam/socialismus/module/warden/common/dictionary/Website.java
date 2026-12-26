package me.whereareiam.socialismus.module.warden.common.dictionary;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A web address without what does not tell sites apart: its scheme, {@code www.}, port and case.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class Website {
	private static final Pattern SCHEME = Pattern.compile("^[a-z][a-z0-9+.-]*://");

	private final @NotNull String host;
	private final @NotNull String path;

	static @NotNull Website of(@NotNull String address) {
		String bare = SCHEME.matcher(address.strip().toLowerCase(Locale.ROOT)).replaceFirst("");
		int end = bare.indexOf('/');
		String authority = end < 0 ? bare : bare.substring(0, end);
		String path = end < 0 ? "" : bare.substring(end);

		// https://youtube.com@evil.com leads to evil.com.
		String host = authority.substring(authority.lastIndexOf('@') + 1).replaceFirst(":\\d+$", "").replaceFirst("^www\\.", "");

		return new Website(host, path.endsWith("/") ? path.substring(0, path.length() - 1) : path);
	}

	boolean covers(@NotNull Website other) {
		boolean sameSite = other.host.equals(host) || other.host.endsWith("." + host);

		return sameSite && (other.path.equals(path) || other.path.startsWith(path + "/") || path.isEmpty());
	}
}
