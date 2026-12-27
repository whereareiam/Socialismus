package me.whereareiam.socialismus.module.dialogue.common.sending;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.moderation.SpiedMessages;
import me.whereareiam.socialismus.service.spy.Spying;
import org.jetbrains.annotations.NotNull;

/**
 * What a sender's conditions allow their private messages, decided on the server they write on, the only one where
 * those conditions can be checked. The message carries the answers to whichever server delivers it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SenderPrivileges {
	private final DialogueConditions conditions;
	private final Spying spying;

	/**
	 * Returns whether a player's messages reach those who turned theirs off: {@code control.toggle.bypass}.
	 */
	public boolean bypassesToggle(@NotNull SocialismusPlayer player) {
		return conditions.bypassesToggle(player);
	}

	/**
	 * Returns whether a player cannot be ignored: {@code control.ignore.exempt}.
	 */
	public boolean exemptFromIgnore(@NotNull SocialismusPlayer player) {
		return conditions.exemptFromIgnore(player);
	}

	/**
	 * Returns whether staff never read a player's messages: {@code spy.exempt}.
	 */
	public boolean hiddenFromSpies(@NotNull SocialismusPlayer player) {
		return spying.hides(SpiedMessages.ID, player);
	}
}
