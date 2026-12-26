package me.whereareiam.socialismus.module.essentials.common.feature;

import lombok.Getter;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.type.Format;
import me.whereareiam.socialismus.common.condition.ConditionConfiguration;
import me.whereareiam.socialismus.common.condition.NamedPermissions;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.common.writing.DefaultWritings;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Written;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Socialismus around a feature in tests: its real conditions, stores, texts and way of written text, with players who
 * write in chats and to each other.
 */
@Getter
public final class TestWriting {
	private static final WritingPlace<PrivateText> PRIVATE = WritingPlace.of("dialogue:private", PrivateText.class);

	private final TestTexts texts;
	private final ConditionTexts conditionTexts;
	private final Conditions conditions;
	private final Stores stores = new DefaultStores(new SerializationServiceAdapter());
	private final Writings writings = new DefaultWritings(new GeneratedChatMessages());
	private final Map<SocialismusPlayer, RecordingAudience> audiences = new HashMap<>();

	/**
	 * Sets everything up.
	 *
	 * @param anchors a class of each jar whose texts a test reads, such as a feature's messages
	 */
	public TestWriting(@NotNull Class<?>... anchors) {
		Logger.init(mock(LoggingHelper.class));
		Config.setConfigured(Config.builder().format(Format.YAML).feature(new ConditiaFeature()).build());
		texts = TestTexts.of(anchors);
		conditionTexts = texts.conditionTexts();
		conditions = new ConditionConfiguration().provideConditions(
				Config.configured(),
				Set::of,
				() -> mock(PlayerRegistry.class),
				stores,
				new NamedPermissions()
		);
	}

	/**
	 * Makes a player with some permissions.
	 */
	public @NotNull SocialismusPlayer player(@NotNull String... permissions) {
		SocialismusPlayer player = mock(SocialismusPlayer.class);
		RecordingAudience audience = new RecordingAudience();
		when(player.getUniqueId()).thenReturn(UUID.randomUUID());
		when(player.getAudience()).thenReturn(audience);
		for (String permission : permissions) when(player.hasPermission(permission)).thenReturn(true);
		audiences.put(player, audience);

		return texts.sending(player);
	}

	/**
	 * Has a player write in a chat; a text nobody refuses is sent.
	 *
	 * @return whether it was sent
	 */
	public boolean chats(@NotNull SocialismusPlayer player, @NotNull String chat) {
		return writes(ChatMessage.PLACE, ChatMessage.builder()
				.sender(player)
				.content(Component.text("hi"))
				.chat(Chat.builder().id(chat).build())
				.build());
	}

	/**
	 * Has a player write a private message; a text nobody refuses is sent.
	 *
	 * @return whether it was sent
	 */
	public boolean whispers(@NotNull SocialismusPlayer player) {
		return writes(PRIVATE, new PrivateText(player));
	}

	/**
	 * Returns what a player was told so far.
	 */
	public @NotNull List<String> told(@NotNull SocialismusPlayer player) {
		return audiences.get(player).shown();
	}

	private <T extends Written> boolean writes(WritingPlace<T> place, T written) {
		if (writings.process(place, written).isRefused()) return false;

		written.recordings().record();
		return true;
	}

	private record PrivateText(SocialismusPlayer getSender, Recordings recordings) implements Written {
		private PrivateText(SocialismusPlayer sender) {
			this(sender, new Recordings());
		}

		@Override
		public @NotNull Component getContent() {
			return Component.text("hi");
		}

		@Override
		public void setContent(@NotNull Component content) {
			throw new UnsupportedOperationException("No feature changes a text");
		}
	}
}
