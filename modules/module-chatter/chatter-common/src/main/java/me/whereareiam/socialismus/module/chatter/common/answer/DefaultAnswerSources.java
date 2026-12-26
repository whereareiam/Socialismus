package me.whereareiam.socialismus.module.chatter.common.answer;

import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSource;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSources;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Singleton
public class DefaultAnswerSources implements AnswerSources {
	private static final Pattern ID = Pattern.compile("[a-z0-9-]+:[a-z0-9-]+");

	private final Map<String, AnswerSource> sources = new ConcurrentHashMap<>();

	@Override
	public void register(@NotNull String id, @NotNull AnswerSource source) {
		if (!ID.matcher(id).matches())
			throw new IllegalArgumentException("An answer source is named <module id>:<name> in lower case, not " + id);
		if (sources.putIfAbsent(id, source) != null)
			throw new IllegalArgumentException("Another answer source is named " + id);
	}

	@Override
	public void unregister(@NotNull String id) {
		sources.remove(id);
	}

	@Override
	public @NotNull Optional<AnswerSource> find(@NotNull String id) {
		return Optional.ofNullable(sources.get(id));
	}
}
