package me.whereareiam.socialismus.model.sender;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * A sender that sends its texts through Socialismus's messenger, which the platform hands it when it creates the
 * sender. Players and consoles extend it.
 */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AbstractSocialismusSender implements SocialismusSender {
	private final @NotNull Messenger<SocialismusSender, Component> messenger;

	@Override
	public void send(@NotNull Message message) {
		messenger.send(this, message);
	}

	@Override
	public void send(@NotNull Display display) {
		messenger.send(this, display);
	}
}
