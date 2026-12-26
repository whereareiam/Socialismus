package me.whereareiam.socialismus.module.warden.common.check;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.warden.api.check.Check;
import me.whereareiam.socialismus.module.warden.api.check.Checks;
import me.whereareiam.socialismus.module.warden.common.check.spam.FloodCheck;
import me.whereareiam.socialismus.module.warden.common.check.spam.RepeatedCheck;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Singleton
public class DefaultChecks implements Checks {
	private static final Pattern NAME = Pattern.compile("[a-z0-9-]+:[a-z0-9-]+");

	private final Map<String, Check<?>> checks = new ConcurrentHashMap<>();
	private volatile Runnable listener = () -> {
	};

	@Inject
	public DefaultChecks(@NotNull Clock clock) {
		checks.put("words", new WordsCheck());
		checks.put("links", new LinksCheck());
		checks.put("caps", new CapsCheck());
		checks.put("repeated", new RepeatedCheck(clock));
		checks.put("flood", new FloodCheck(clock));
	}

	@Override
	public void register(@NotNull String name, @NotNull Check<?> check) {
		if (!NAME.matcher(name).matches())
			throw new IllegalArgumentException("A check is named <module id>:<name> in lower case, not " + name);
		if (checks.putIfAbsent(name, check) != null)
			throw new IllegalArgumentException("Another check is named " + name);

		listener.run();
	}

	@Override
	public void unregister(@NotNull String name) {
		// Warden's own have no module's id and stay.
		if (NAME.matcher(name).matches() && checks.remove(name) != null) listener.run();
	}

	@Override
	public @NotNull Optional<Check<?>> find(@NotNull String name) {
		return Optional.ofNullable(checks.get(name));
	}

	/**
	 * Calls a listener whenever a module offers a check or takes one away.
	 *
	 * @param listener the listener
	 */
	public void onChange(@NotNull Runnable listener) {
		this.listener = listener;
	}
}
