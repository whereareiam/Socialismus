package me.whereareiam.socialismus.module.roomster.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.ChatFormat;
import me.whereareiam.socialismus.model.chat.ChatParameters;
import me.whereareiam.socialismus.module.roomster.common.config.RoomsChatConfig;

import java.util.List;

/**
 * A chat without triggers: players write in it with {@code /g}, unless an admin gives it a symbol.
 */
@Singleton
public class RoomsChatDefaults implements DefaultsProvider<RoomsChatConfig> {
	@Override
	public RoomsChatConfig supply(RoomsChatConfig config) {
		config.setChat(new Chat(
				"rooms",
				0,
				true,
				ChatParameters.builder().styles(List.of("basic", "full")).build(),
				List.of(),
				List.of(new ChatFormat(Content.of("{clear}<gray>[<green>{room}</green>] {playerName}: <white>{message}"), Requirements.none())),
				Requirements.none(),
				ConditionLines.of(ConditionLines.line("roomster:member", "recipient", "message"))
		));

		return config;
	}
}
