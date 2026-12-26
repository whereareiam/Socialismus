package me.whereareiam.socialismus.module.chatter.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.module.chatter.api.type.AnswerAudience;
import me.whereareiam.socialismus.module.chatter.api.type.QuestionVisibility;

import java.util.ArrayList;
import java.util.List;

/**
 * What Chatter answers and when: a question that meets {@code requires} is answered with {@code display}. A file in
 * {@code answers/} holds a list of rules.
 */
@Getter
@ToString
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AnswerRule {
	/**
	 * The rule's name, the same on every server of a network.
	 */
	private String id;

	/**
	 * Whether the rule answers.
	 */
	@Builder.Default
	private boolean enabled = true;

	/**
	 * Which rule answers when several fit: the higher priority, and the earlier rule among equals.
	 */
	private int priority;

	/**
	 * Whether the others see the question; {@code HIDE} leaves it to its asker.
	 */
	@Builder.Default
	private QuestionVisibility question = QuestionVisibility.SHOW;

	/**
	 * Who sees the answer to a question written in chat.
	 */
	@Builder.Default
	private AnswerAudience audience = AnswerAudience.ASKER;

	/**
	 * The {@link me.whereareiam.socialismus.module.chatter.api.source.AnswerSource} that writes {@code {answer}}, by its
	 * id, such as {@code chatterplus:ai}; without one the display is the whole answer.
	 */
	private String source;

	/**
	 * How the answer is shown: chat, action bar, title, boss bar and sound. It knows {@code {player}}, the asker's
	 * name, and with a source {@code {answer}}.
	 */
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Display display;

	/**
	 * Commands the console runs with the answer, on the server the question was asked on; {@code {player}} is the
	 * asker's name.
	 */
	@Builder.Default
	private List<String> commands = new ArrayList<>();

	/**
	 * What the question and its asker must meet, checked with the parts sender and message.
	 */
	@Builder.Default
	@Merge(present = WhenPresent.KEEP_AS_WRITTEN)
	private Requirements requires = Requirements.none();
}
