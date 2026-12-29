package me.whereareiam.socialismus.common.text;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.Recipient;
import me.whereareiam.semantica.Message;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Words texts nobody in particular reads: in the messenger's fallback language and without styles.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class PlainWords {
	private static final Recipient NOBODY = new Nobody();

	static @NotNull String of(@NotNull Messenger<?, Component> messenger, @NotNull Message message) {
		return PlainTextComponentSerializer.plainText().serialize(messenger.word(NOBODY, message));
	}

	private static final class Nobody implements Recipient {
		@Override
		public @NotNull String name() {
			return "";
		}

		@Override
		public @NotNull Optional<UUID> uniqueId() {
			return Optional.empty();
		}

		@Override
		public @NotNull Optional<Locale> clientLanguage() {
			return Optional.empty();
		}

		@Override
		public @NotNull Audience audience() {
			return Audience.empty();
		}
	}
}
