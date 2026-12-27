package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.moderation.SpiedMessages;
import me.whereareiam.socialismus.service.spy.Spying;
import org.jetbrains.annotations.NotNull;

/**
 * Decides what a sender's conditions allow their private message, on the server they write on, the only one where
 * those conditions can be checked: bypassing a recipient who turned messages off, not being ignored and staying hidden
 * from spies. The message carries the answers to whichever server delivers it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SenderPrivileges {
	private final DialogueConditions conditions;
	private final Spying spying;

	/**
	 * Records the sender's privileges on a message written on this server.
	 *
	 * @param message the message, whose sender is on this server
	 */
	public void grant(@NotNull Message message) {
		SocialismusPlayer sender = message.getSender();
		message.setBypassesToggle(conditions.bypassesToggle(sender));
		message.setExemptFromIgnore(conditions.exemptFromIgnore(sender));
		message.setHiddenFromSpies(spying.hides(SpiedMessages.ID, sender));
	}

	/**
	 * Returns whether a player cannot be ignored: {@code control.ignore.exempt}.
	 *
	 * @param player the player
	 * @return whether nobody ignores them
	 */
	public boolean exemptFromIgnore(@NotNull SocialismusPlayer player) {
		return conditions.exemptFromIgnore(player);
	}
}
