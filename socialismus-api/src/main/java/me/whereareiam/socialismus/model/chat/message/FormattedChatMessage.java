package me.whereareiam.socialismus.model.chat.message;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import me.whereareiam.socialismus.model.attribute.AttributeKey;
import me.whereareiam.semantica.Content;

/**
 * A chat message with the format its chat chose for it. The format stays text until it is shown, so each reader gets
 * it in their own language; see {@link me.whereareiam.socialismus.service.chat.render.ChatRenderService}.
 */
@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true)
@SuperBuilder(toBuilder = true)
public class FormattedChatMessage extends ChatMessage {
	/**
	 * The format the message is shown with, rendered for each reader.
	 */
	private Content format;

	public static FormattedChatMessage from(ChatMessage msg, Content format, boolean vanillaSending) {
		FormattedChatMessage formatted = FormattedChatMessage.builder()
				.id(msg.getId())
				.sender(msg.getSender())
				.recipients(msg.getRecipients())
				.content(msg.getContent())
				.chat(msg.getChat())
				.cancelled(msg.isCancelled())
				.vanillaSending(vanillaSending)
				.senderOnly(msg.isSenderOnly())
				.confidential(msg.isConfidential())
				.format(format)
				.build();
		msg.getAttributes().forEach((key, value) -> copy(formatted, key, value));

		return formatted;
	}

	private static <T> void copy(ChatMessage target, AttributeKey<T> key, Object value) {
		target.setAttribute(key, key.getType().cast(value));
	}
}