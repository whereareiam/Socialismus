package me.whereareiam.socialismus.module.warden.common.rule;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.RuleFiles;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;
import me.whereareiam.socialismus.module.warden.common.config.provider.RulesProvider;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultRuleFiles implements RuleFiles {
	private final RulesProvider files;
	private final WardenRules rules;

	@Override
	public boolean add(@NotNull String name, @NotNull List<WardenRule> rules) {
		if (!files.add(name, rules)) return false;

		this.rules.rebind();
		return true;
	}
}
