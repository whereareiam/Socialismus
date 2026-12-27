package me.whereareiam.socialismus.module.chatter.common.rule;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.chatter.api.AnswerFiles;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.common.config.provider.AnswersProvider;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultAnswerFiles implements AnswerFiles {
	private final AnswersProvider files;
	private final ChatterRules rules;

	@Override
	public boolean add(@NotNull String name, @NotNull List<AnswerRule> answers) {
		if (!files.add(name, answers)) return false;

		rules.rebind();
		return true;
	}
}
