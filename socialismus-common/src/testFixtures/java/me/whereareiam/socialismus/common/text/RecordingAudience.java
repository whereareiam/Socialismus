package me.whereareiam.socialismus.common.text;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * An audience that keeps the chat lines it was shown, for a test's sender to return as its audience.
 *
 * <pre>{@code
 * RecordingAudience audience = new RecordingAudience();
 * when(bob.getAudience()).thenReturn(audience);
 * assertEquals(List.of("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | You no longer see global chat."), audience.shown());
 * }</pre>
 */
public final class RecordingAudience implements Audience {
	private final List<Component> lines = new ArrayList<>();

	@Override
	public void sendMessage(@NotNull Component message) {
		lines.add(message);
	}

	/**
	 * The chat lines shown, in order, as components.
	 *
	 * @return the lines
	 */
	public @NotNull List<Component> lines() {
		return lines;
	}

	/**
	 * The chat lines shown, in order, as plain text.
	 *
	 * @return the lines
	 */
	public @NotNull List<String> shown() {
		return lines.stream().map(TestTexts::plain).toList();
	}
}
