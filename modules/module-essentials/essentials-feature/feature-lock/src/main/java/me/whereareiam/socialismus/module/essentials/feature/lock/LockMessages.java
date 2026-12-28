package me.whereareiam.socialismus.module.essentials.feature.lock;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What the lock tells players, under {@code lock} in {@code modules/essentials/languages/<language>.yml}.
 */
@Messages("essentials.lock")
public interface LockMessages {
	@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat is locked at the moment.</white>")
	Message refused(String chat);

	@Default("{@socialismus.messages.prefix}<white>You locked <gray>{chat}</gray> chat.</white>")
	Message locked(String chat);

	@Default("{@socialismus.messages.prefix}<white>You unlocked <gray>{chat}</gray> chat.</white>")
	Message unlocked(String chat);

	@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat was already locked by <gray>{by}</gray>.</white>")
	Message alreadyLocked(String chat, String by);

	@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat is not locked.</white>")
	Message notLocked(String chat);
}
