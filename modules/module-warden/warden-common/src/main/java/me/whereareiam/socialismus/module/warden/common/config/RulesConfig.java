package me.whereareiam.socialismus.module.warden.common.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.module.warden.api.model.rule.WardenRule;

import java.util.ArrayList;
import java.util.List;

/**
 * A file of {@code rules/}.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RulesConfig {
	private List<WardenRule> rules = new ArrayList<>();
}
