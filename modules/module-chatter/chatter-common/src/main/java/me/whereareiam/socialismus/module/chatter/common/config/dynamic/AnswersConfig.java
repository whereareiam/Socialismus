package me.whereareiam.socialismus.module.chatter.common.config.dynamic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;

import java.util.ArrayList;
import java.util.List;

/**
 * A file of {@code answers/}.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AnswersConfig {
	private List<AnswerRule> answers = new ArrayList<>();
}
