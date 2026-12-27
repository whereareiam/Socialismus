package me.whereareiam.socialismus.module.warden.common.rule;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidDictionaryException;
import me.whereareiam.socialismus.module.warden.api.exception.InvalidRuleException;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.common.check.DefaultChecks;
import me.whereareiam.socialismus.module.warden.common.dictionary.DefaultDictionaries;
import me.whereareiam.socialismus.module.warden.common.offence.DefaultOffenceService;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Warden's rules as they are in force now: bound when Warden is enabled, after every reload, and when a module offers
 * a check or takes one away. Before that, there is none.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class WardenRules implements EventListener {
	private final RuleBinder binder;
	private final DefaultChecks checks;
	private final DefaultOffenceService offences;
	private final Provider<List<WardenRule>> rules;
	private final Provider<List<WrittenDictionary>> dictionaries;
	private final Provider<WardenSettings> settings;

	private volatile RuleBook book = RuleBook.empty();

	/**
	 * Binds the rules, replacing those bound before.
	 *
	 * @throws ConditionException         when a list cannot be bound; the previous rules stay
	 * @throws InvalidRuleException       when a rule cannot work as it is written; the previous rules stay
	 * @throws InvalidDictionaryException when a dictionary cannot work as it is written; the previous rules stay
	 */
	public synchronized void bind() {
		replace(binder.bind(rules.get(), DefaultDictionaries.of(dictionaries.get()), settings.get(), offences.forgetAfter()));
		checks.onChange(this::rebind);
	}

	/**
	 * Takes every rule out of force until they are bound again.
	 */
	public synchronized void close() {
		checks.onChange(() -> {
		});
		replace(RuleBook.empty());
	}

	/**
	 * Returns the rules in force.
	 *
	 * @return the rules
	 */
	public @NotNull RuleBook book() {
		return book;
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		rebind();
	}

	/**
	 * Binds the rules again; when they cannot be, those in force stay and the console says why.
	 */
	public void rebind() {
		try {
			bind();
		} catch (ConditionException | InvalidRuleException | InvalidDictionaryException failure) {
			Logger.severe("Keeping Warden's rules as they were: %s", failure.getMessage());
		}
	}

	private void replace(RuleBook next) {
		RuleBook previous = book;
		book = next;
		previous.close(next);
	}
}
