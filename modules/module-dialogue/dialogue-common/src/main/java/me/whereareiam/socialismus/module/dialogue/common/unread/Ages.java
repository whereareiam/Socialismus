package me.whereareiam.socialismus.module.dialogue.common.unread;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Words how long ago a message was sent, in its largest unit.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Ages {
	private final DialogueMessages messages;

	/**
	 * Words an age.
	 *
	 * @param age how long ago
	 * @return the words, such as {@code 19 h ago}
	 */
	public @NotNull Message of(@NotNull Duration age) {
		DialogueMessages.Age texts = messages.unread().age();
		if (age.toDays() > 0) return texts.days(age.toDays());
		if (age.toHours() > 0) return texts.hours(age.toHours());

		return age.toMinutes() > 0 ? texts.minutes(age.toMinutes()) : texts.now();
	}
}
