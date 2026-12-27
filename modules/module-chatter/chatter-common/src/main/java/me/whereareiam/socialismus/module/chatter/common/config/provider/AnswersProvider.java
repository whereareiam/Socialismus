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
import org.jetbrains.annotations.NotNull;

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

	/**
	 * Adds a file of answers, unless there is one of that name, and reads the folder again.
	 *
	 * @param name    the file's name without its ending
	 * @param answers its answers
	 * @return whether it was written
	 */
	public boolean add(@NotNull String name, @NotNull List<AnswerRule> answers) {
		if (!ConfigFolder.add(configura(), getPath(), name, new AnswersConfig(answers))) return false;

		reload();
		return true;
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
