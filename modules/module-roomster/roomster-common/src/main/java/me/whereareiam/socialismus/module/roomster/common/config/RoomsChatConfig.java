package me.whereareiam.socialismus.module.roomster.common.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.whereareiam.socialismus.model.chat.Chat;

/**
 * Roomster's {@code chat}: the one chat of all rooms.
 */
@Getter
@Setter
@ToString
public class RoomsChatConfig {
	/**
	 * The chat, written like any other of Socialismus. Its formats may show {@code {room}}.
	 */
	private Chat chat;
}
