package me.whereareiam.socialismus.common.text;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.keystone.Condition;
import me.whereareiam.keystone.Recipient;
import me.whereareiam.keystone.common.configura.Conditions;
import me.whereareiam.keystone.integration.conditia.ConditiaConditions;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Who sees a part of a display, read with Socialismus's conditions: a part's {@code requires} is a list with the part
 * {@code recipient}, the player who reads it. Socialismus's Configura and messenger read displays with it. Conditia
 * is asked when a part is read, since Socialismus's Conditia itself reads its settings with that Configura.
 * <pre>{@code
 * bossbar:
 *   text: "<gold>VIP bonus on vote!"
 *   requires:
 *     - permission: socialismus.chirper.vip
 * }</pre>
 */
@Singleton
public class PartConditions implements Conditions {
	private final Provider<me.whereareiam.conditia.Conditions> conditions;
	private final Provider<PlayerRegistry> players;

	@Inject
	public PartConditions(@NotNull Provider<me.whereareiam.conditia.Conditions> conditions, @NotNull Provider<PlayerRegistry> players) {
		this.conditions = conditions;
		this.players = players;
	}

	@Override
	public @NotNull Condition read(@NotNull String path, @NotNull JsonNode requires) {
		return ConditiaConditions.of(conditions.get(), ConditionParts.RECIPIENT, this::player).read(path, requires);
	}

	private Optional<SocialismusPlayer> player(Recipient recipient) {
		if (recipient instanceof SenderRecipient sender && sender.sender() instanceof SocialismusPlayer player)
			return Optional.of(player);

		return recipient.uniqueId().flatMap(players.get()::getPlayerData);
	}
}
