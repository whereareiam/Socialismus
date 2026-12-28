package me.whereareiam.socialismus.module.essentials.feature.slowmode;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Messages;

/**
 * What the slow mode tells players, under {@code slow-mode} in {@code modules/essentials/languages/<language>.yml}.
 */
@Messages("essentials.slow-mode")
public interface SlowModeMessages {
	@Default("{@socialismus.messages.prefix}<white>Players now wait <gray>{duration}</gray> between two messages in <gray>{chat}</gray> chat.</white>")
	Message started(String chat, String duration);

	@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat is no longer slow.</white>")
	Message ended(String chat);

	@Default("{@socialismus.messages.prefix}<white>A slow mode lasts a positive time, such as <gray>30s</gray>.</white>")
	Message notPositive();

	Denied denied();

	/**
	 * Why a player waits, by the reason of the {@code cooldown} condition.
	 */
	interface Denied {
		Cooldown cooldown();
	}

	interface Cooldown {
		@Default("{@socialismus.messages.prefix}<white><gray>{chat}</gray> chat is slow at the moment, wait <gray>{remaining}</gray>.</white>")
		Message waiting(String chat, String remaining);
	}
}
