package me.whereareiam.socialismus.module.chatter.common.rule;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.module.chatter.api.exception.InvalidRuleException;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSources;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * Chatter's rules as they are bound now: bound when Chatter is enabled and again after every reload. Before that,
 * there is none.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ChatterRules implements EventListener {
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final AnswerSources sources;
	private final Provider<List<AnswerRule>> rules;
	private volatile RuleBook book = RuleBook.empty();

	/**
	 * Binds the rules, replacing those bound before.
	 *
	 * @throws ConditionException   when a list cannot be bound; the previous rules stay
	 * @throws InvalidRuleException when a rule cannot work as it is written; the previous rules stay
	 */
	public synchronized void bind() {
		replace(RuleBook.bind(conditions, texts, rules.get()));
	}

	/**
	 * Closes every rule, so none answers until they are bound again.
	 */
	public synchronized void close() {
		replace(RuleBook.empty());
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		rebind();
	}

	/**
	 * Binds the rules again; when they cannot be, those bound before stay and the console says why.
	 */
	public void rebind() {
		try {
			bind();
		} catch (ConditionException | InvalidRuleException exception) {
			Logger.severe("Keeping Chatter's answers as they were: %s", exception.getMessage());
		}
	}

	/**
	 * Finds the rule that answers a question.
	 *
	 * @param question the question, with its asker as sender
	 * @return what was found
	 */
	public @NotNull RuleBook.Search search(@NotNull ChatMessage question) {
		return book.search(question, id -> sources.find(id).isPresent());
	}

	/**
	 * Finds an enabled rule by its id.
	 *
	 * @param id the rule's id
	 * @return the rule
	 */
	public @NotNull Optional<AnswerRule> rule(@NotNull String id) {
		return book.rule(id);
	}

	private void replace(RuleBook next) {
		RuleBook previous = book;
		book = next;
		previous.close(next);
	}
}
