package me.whereareiam.socialismus.common.chat.render;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.chat.render.ChatRenderContext;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.render.ChatMessageTransformer;
import me.whereareiam.socialismus.service.chat.render.ChatPlaceholderResolver;
import me.whereareiam.socialismus.service.chat.render.ChatRenderService;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;

import java.util.*;

@Singleton
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public class DefaultChatRenderService implements ChatRenderService {
	private static final String MESSAGE = "message";

	private final Provider<Set<ChatMessageTransformer>> transformersProvider;
	private final Provider<Set<ChatPlaceholderResolver>> resolversProvider;
	private final TextService texts;

	@Override
	public Component render(FormattedChatMessage message, SocialismusPlayer recipient) {
		return renderFormat(message, recipient, renderMessage(message, recipient));
	}

	@Override
	public Component renderMessage(FormattedChatMessage message, SocialismusPlayer recipient) {
		Component content = message != null && message.getContent() != null
				? message.getContent()
				: Component.empty();
		if (message == null) {
			return content;
		}

		ChatRenderContext context = new ChatRenderContext(message, recipient);
		List<ChatMessageTransformer> transformers = new ArrayList<>(transformersProvider.get());
		transformers.sort(Comparator
				.comparingInt(ChatMessageTransformer::priority)
				.thenComparing(t -> t.getClass().getName()));

		for (ChatMessageTransformer transformer : transformers) {
			Component transformed = transformer.transform(context, content);
			if (transformed != null) {
				content = transformed;
			}
		}

		return content;
	}

	@Override
	public Component renderFormat(FormattedChatMessage message, SocialismusPlayer recipient, Component content) {
		if (message == null || message.getFormat() == null) return content;

		Display line = Display.chat(message.getFormat())
				.about(texts.recipient(message.getSender()))
				.with("playerName", message.getSender().getUsername());

		ChatRenderContext context = new ChatRenderContext(message, recipient);
		for (Map.Entry<String, ChatPlaceholderResolver> resolver : selectResolvers(resolversProvider.get()).entrySet()) {
			if (MESSAGE.equals(resolver.getKey())) continue;

			Component replacement = resolver.getValue().resolve(context);
			if (replacement != null) line = line.with(resolver.getKey(), texts.value(replacement));
		}

		return texts.word(recipient, line.with(MESSAGE, texts.value(content)));
	}

	private Map<String, ChatPlaceholderResolver> selectResolvers(Set<ChatPlaceholderResolver> resolvers) {
		Map<String, ChatPlaceholderResolver> selected = new HashMap<>();
		if (resolvers == null) return selected;

		for (ChatPlaceholderResolver resolver : resolvers) {
			if (resolver == null) continue;
			String key = resolver.key();
			if (key == null || key.isBlank()) continue;

			ChatPlaceholderResolver existing = selected.get(key);
			if (existing == null) {
				selected.put(key, resolver);
				continue;
			}

			int priority = resolver.priority();
			int existingPriority = existing.priority();
			if (priority > existingPriority) {
				selected.put(key, resolver);
			} else if (priority == existingPriority
					&& resolver.getClass().getName().compareTo(existing.getClass().getName()) < 0) {
				selected.put(key, resolver);
			}
		}

		return selected;
	}
}
