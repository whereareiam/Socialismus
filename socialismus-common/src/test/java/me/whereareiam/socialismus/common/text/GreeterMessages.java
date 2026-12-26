package me.whereareiam.socialismus.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * The texts of a module, as {@link DefaultTextServiceTest} adds them.
 */
@Messages("greeter")
interface GreeterMessages {
	@Default("Welcome")
	Message welcome();

	@Default("Goodbye")
	Message goodbye();
}
