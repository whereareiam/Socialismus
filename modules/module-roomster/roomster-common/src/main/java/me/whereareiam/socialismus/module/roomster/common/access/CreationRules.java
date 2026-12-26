package me.whereareiam.socialismus.module.roomster.common.access;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.model.RoomName;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.writing.Writings;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Who may make rooms and what these may be called, telling the player when it is refused.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class CreationRules {
	private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}-]+");

	private final RoomsterConditions conditions;
	private final ConditionTexts texts;
	private final Provider<RoomsterSettings> settings;
	private final RoomsterMessages messages;
	private final Writings writings;

	/**
	 * Checks whether a player may make rooms of a kind.
	 *
	 * @param player     the player
	 * @param visibility the kind
	 * @return what to record once they made one, empty when they may not
	 */
	public Optional<Verdict.Passed> allows(SocialismusPlayer player, RoomVisibility visibility) {
		return switch (conditions.creates(player, visibility)) {
			case Verdict.Passed passed -> Optional.of(passed);
			case Verdict.Failed failed -> {
				texts.denied(failed, "roomster", Map.of()).ifPresentOrElse(player::send, () -> player.send(messages.rooms().notCreatable()));
				yield Optional.empty();
			}
			case Verdict.Broken broken -> {
				player.send(messages.rooms().notCreatable());
				yield Optional.empty();
			}
		};
	}

	/**
	 * Checks what a player wants to call a room, first its shape, then as any text players write.
	 *
	 * @param player the player
	 * @param typed  the name as they typed it
	 * @return the name the room gets, empty when it may not be called so
	 */
	public Optional<RoomName> name(SocialismusPlayer player, String typed) {
		RoomName name = new RoomName(player, typed);
		if (!fits(name)) return Optional.empty();
		if (writings.process(RoomName.PLACE, name).isRefused()) return Optional.empty();

		// What a handler put in place of a word may be no name anymore.
		return fits(name) ? Optional.of(name) : Optional.empty();
	}

	private boolean fits(RoomName name) {
		RoomsterSettings.Names names = settings.get().getNames();
		String text = name.text();
		int length = text.codePointCount(0, text.length());
		if (length >= names.getMinimum() && length <= names.getMaximum() && NAME.matcher(text).matches()) return true;

		name.getSender().send(messages.rooms().nameInvalid(names.getMinimum(), names.getMaximum()));

		return false;
	}
}
