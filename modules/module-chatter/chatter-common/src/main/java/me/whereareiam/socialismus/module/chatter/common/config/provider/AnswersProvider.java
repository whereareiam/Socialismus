package me.whereareiam.socialismus.module.chatter.common.config.provider;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.config.ConfigFolder;
import me.whereareiam.socialismus.config.ConfigProvider;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.common.config.defaults.AnswersDefaults;
import me.whereareiam.socialismus.module.chatter.common.config.dynamic.AnswersConfig;
import me.whereareiam.socialismus.registry.base.Registry;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * The rules of every file in {@code answers/}; an empty folder gets {@code default}.
 */
@Singleton
public class AnswersProvider extends ConfigProvider<List<AnswerRule>> {
	@Inject
	public AnswersProvider(@Named("workingPath") Path workingPath, Registry<Reloadable> registry) {
		super(workingPath, "answers", listType(), registry);
	}

	@Override
	protected List<AnswerRule> load() {
		return ConfigFolder.read(configura(), getPath(), AnswersConfig.class, () -> AnswersDefaults.files(configura()))
				.stream()
				.flatMap(file -> file.getAnswers() == null ? Stream.empty() : file.getAnswers().stream())
				.toList();
	}

	@SuppressWarnings("unchecked")
	private static Class<? extends List<AnswerRule>> listType() {
		return (Class<? extends List<AnswerRule>>) (Class<?>) List.class;
	}
}
