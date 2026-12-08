package me.whereareiam.socialismus.module.essentials.api.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What Essentials tells players, in {@code modules/essentials/languages/<language>/essentials.yml}.
 */
@Messages("essentials")
public interface EssentialsMessages {
	Features features();

	/**
	 * {@code /features}.
	 */
	interface Features {
		@Default({" ", "<gold><bold> Socialismus</bold> <white>Features", " ", "{features}", " "})
		Message list(Value features);

		@Default("  <dark_gray>- <green>{feature}")
		Message feature(String feature);

		@Default("  <red>No features available.")
		Message none();
	}
}
