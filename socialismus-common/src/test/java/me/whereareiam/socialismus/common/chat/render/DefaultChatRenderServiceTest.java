package me.whereareiam.socialismus.common.chat.render;

import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.chat.render.ChatRenderContext;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.service.chat.render.ChatMessageTransformer;
import me.whereareiam.socialismus.service.chat.render.ChatPlaceholderResolver;
import me.whereareiam.socialismus.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultChatRenderServiceTest {
	private final TestTexts texts = TestTexts.of();
	private final SocialismusPlayer alice = player("Alice");
	private final SocialismusPlayer bob = player("Bob");

	@Test
	void renderMessageAppliesTransformersInPriorityOrder() {
		FormattedChatMessage message = message("{message}", "base");

		DefaultChatRenderService service = new DefaultChatRenderService(
				() -> Set.of(
						new SuffixTransformer("-low", -10),
						new SuffixTransformer("-high", 10)
				),
				Set::of,
				texts
		);

		Component rendered = service.renderMessage(message, bob);
		assertEquals("base-low-high", ComponentUtil.toPlain(rendered));
	}

	@Test
	void renderFormatUsesHighestPriorityResolver() {
		FormattedChatMessage message = message("hello {foo} {bar} {message}", "ignored");

		DefaultChatRenderService service = new DefaultChatRenderService(
				Set::of,
				() -> Set.of(
						new SimpleResolver("foo", Component.text("low"), 1),
						new SimpleResolver("foo", Component.text("high"), 5),
						new SimpleResolver("bar", Component.text("bar"), 0)
				),
				texts
		);

		Component rendered = service.renderFormat(message, bob, Component.text("%2$s"));
		assertEquals("hello high bar %2$s", ComponentUtil.toPlain(rendered));
	}

	@Test
	void renderCombinesFormatAndTransformedMessage() {
		FormattedChatMessage message = message(">> {message} <<", "msg");

		DefaultChatRenderService service = new DefaultChatRenderService(
				() -> Set.of(new SuffixTransformer("X", 0)),
				Set::of,
				texts
		);

		Component rendered = service.render(message, bob);
		assertEquals(">> msgX <<", ComponentUtil.toPlain(rendered));
	}

	@Test
	void aFormatNamesItsWriter_AndNeverReadsWhatTheyWroteAsMarkup() {
		FormattedChatMessage message = message("<gray>{playerName}:</gray> {message}", "<red>hi");

		DefaultChatRenderService service = new DefaultChatRenderService(Set::of, Set::of, texts);

		assertEquals("Alice: <red>hi", ComponentUtil.toPlain(service.render(message, bob)));
	}

	private FormattedChatMessage message(String format, String content) {
		return FormattedChatMessage.builder()
				.sender(alice)
				.content(Component.text(content))
				.format(Content.of(format))
				.build();
	}

	private static SocialismusPlayer player(String name) {
		SocialismusPlayer player = mock(SocialismusPlayer.class);
		when(player.getUsername()).thenReturn(name);
		when(player.getUniqueId()).thenReturn(UUID.randomUUID());
		when(player.getAudience()).thenReturn(new RecordingAudience());

		return player;
	}

	private static final class SuffixTransformer implements ChatMessageTransformer {
		private final String suffix;
		private final int priority;

		private SuffixTransformer(String suffix, int priority) {
			this.suffix = suffix;
			this.priority = priority;
		}

		@Override
		public Component transform(ChatRenderContext context, Component message) {
			return Component.text(ComponentUtil.toPlain(message) + suffix);
		}

		@Override
		public int priority() {
			return priority;
		}
	}

	private static final class SimpleResolver implements ChatPlaceholderResolver {
		private final String key;
		private final Component component;
		private final int priority;

		private SimpleResolver(String key, Component component, int priority) {
			this.key = key;
			this.component = component;
			this.priority = priority;
		}

		@Override
		public String key() {
			return key;
		}

		@Override
		public Component resolve(ChatRenderContext context) {
			return component;
		}

		@Override
		public int priority() {
			return priority;
		}
	}
}
