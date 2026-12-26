package me.whereareiam.socialismus.integration.statistics.error;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.integration.statistics.OfficialModules;
import me.whereareiam.socialismus.integration.statistics.StatisticsPlatform;
import me.whereareiam.statistica.error.ErrorPolicy;
import me.whereareiam.statistica.error.Scrub;
import org.jetbrains.annotations.NotNull;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.sql.SQLInvalidAuthorizationSpecException;
import java.sql.SQLTransientConnectionException;

/**
 * Which of Socialismus's errors are reported, and what is hidden from them.
 * <p>
 * Errors of Socialismus and of its own modules are reported; a third-party module's are not. A database or network
 * that cannot be reached is a server's setup, not a bug, and is left out.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class StatisticsErrors {
	/**
	 * Hides every message Java itself did not write. Socialismus handles what players write, so the message of any
	 * exception may quote it, as a failed parse does. What Java says about a {@code null}, an index or a missing method
	 * names only code and numbers, and explains the error best.
	 */
	static final Scrub MESSAGES = Scrub.of("(?s)\\A(?!(?:"
			+ "Cannot [a-z ]+ (?:\"[^\"]*\" )?because (?:the return value of )?\"[^\"]*\" is null"
			+ "|Index -?\\d+ out of bounds for length \\d+"
			+ "|'[\\w.$\\[\\]]+ [\\w.$<>]+\\([\\w.$\\[\\], ]*\\)'"
			+ ")\\z).+\\z", "[message hidden]");

	private final @NotNull StatisticsPlatform platform;
	private final @NotNull OfficialModules modules;

	/**
	 * Returns the policy of Socialismus's error reports.
	 *
	 * @return the policy
	 */
	public @NotNull ErrorPolicy policy() {
		ErrorPolicy.Builder policy = ErrorPolicy.builder();
		platform.classLoaders().forEach(policy::owner);

		return policy
				.owners(modules::classLoaders)
				.scrub(MESSAGES)
				.ignore(ConnectException.class)
				.ignore(NoRouteToHostException.class)
				.ignore(SocketTimeoutException.class)
				.ignore(UnknownHostException.class)
				.ignore(SQLInvalidAuthorizationSpecException.class)
				.ignore(SQLTransientConnectionException.class)
				.build();
	}
}
