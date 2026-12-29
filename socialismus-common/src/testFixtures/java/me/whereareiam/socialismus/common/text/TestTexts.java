package me.whereareiam.socialismus.common.text;

import me.whereareiam.commandant.message.CommandantMessages;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.type.Format;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.Recipient;
import me.whereareiam.keystone.common.DefaultMessenger;
import me.whereareiam.keystone.common.MessengerOptions;
import me.whereareiam.keystone.common.Platform;
import me.whereareiam.keystone.common.render.PlatformText;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.keystone.platform.format.AdventureV5Format;
import me.whereareiam.semantica.Content;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.catalog.Layer;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.issue.Issue;
import me.whereareiam.semantica.source.file.ClasspathSource;
import me.whereareiam.semantica.syntax.icu.IcuSyntax;
import me.whereareiam.socialismus.common.condition.DefaultConditionTexts;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

/**
 * Socialismus's texts in tests: the real Semantica, with the defaults core, Commandant and the given classes declare,
 * and Keystone's messenger over the senders a test makes, in English. What the console is told is kept in
 * {@link #log()}.
 *
 * <pre>{@code
 * TestTexts texts = TestTexts.of(DialogueMessages.class);
 * new DialogueNotices(texts, new GeneratedDialogueMessages()).samePlayer(alice);
 * verify(alice.getAudience()).sendMessage(...);
 * assertEquals("You cannot send a message to yourself", TestTexts.plain(texts.word(alice, ...)));
 * }</pre>
 */
public final class TestTexts implements TextService {
	private final Semantica semantica;
	private final Messenger<SocialismusSender, Component> messenger;
	private final List<String> log = new ArrayList<>();

	private TestTexts(Semantica semantica) {
		this.semantica = semantica;
		this.messenger = new DefaultMessenger<>(new TestPlatform(), PlatformText.ADVENTURE, SenderRecipient::new, MessengerOptions.builder()
				.semantica(semantica)
				.format(new AdventureV5Format())
				.policy(DefaultTextService.POLICY)
				.palette(DefaultTextService.PALETTE)
				.fallback(Locale.ENGLISH)
				.build());
	}

	/**
	 * Builds the texts of core and Commandant, and those the given classes' jars or class folders declare.
	 *
	 * @param anchors a class of each further jar, such as a module's messages
	 * @return the texts
	 */
	public static @NotNull TestTexts of(@NotNull Class<?>... anchors) {
		Configura configura = Config.builder().format(Format.JSON).build();
		Semantica.Builder builder = Semantica.builder()
				.syntax(new IcuSyntax())
				.defaultLocale(Locale.ENGLISH)
				.layer(Layer.of(ClasspathSource.of(SocialismusMessages.class, configura), Layer.DEFAULTS))
				.layer(Layer.of(ClasspathSource.of(CommandantMessages.class, configura), Layer.DEFAULTS))
				.watch(false);
		for (Class<?> anchor : anchors) builder.layer(Layer.of(ClasspathSource.of(anchor, configura), Layer.DEFAULTS));

		return new TestTexts(builder.build());
	}

	/**
	 * Returns a component's text without its styles, to compare what a sender was shown.
	 *
	 * @param component the component
	 * @return the text
	 */
	public static @NotNull String plain(@NotNull Component component) {
		return PlainTextComponentSerializer.plainText().serialize(component);
	}

	/**
	 * Words failed conditions with these texts, as Socialismus does.
	 *
	 * @return the condition texts
	 */
	public @NotNull ConditionTexts conditionTexts() {
		return new DefaultConditionTexts(this);
	}

	/**
	 * Has a mocked sender show the texts it is sent through these texts' messenger, as a platform's sender does.
	 *
	 * <pre>{@code
	 * SocialismusPlayer sender = texts.sending(mock(SocialismusPlayer.class));
	 * }</pre>
	 *
	 * @param sender the mock
	 * @param <S>    its type
	 * @return the mock
	 */
	public <S extends SocialismusSender> @NotNull S sending(@NotNull S sender) {
		doAnswer(call -> {
			messenger.send(sender, call.<Message>getArgument(0));
			return null;
		}).when(sender).send(any(Message.class));
		doAnswer(call -> {
			messenger.send(sender, call.<Display>getArgument(0));
			return null;
		}).when(sender).send(any(Display.class));

		return sender;
	}

	@Override
	public @NotNull Messenger<SocialismusSender, Component> messenger() {
		return messenger;
	}

	@Override
	public @NotNull TextSource add(@NotNull String owner, @NotNull Class<?> anchor, @NotNull Path folder) {
		return () -> {
		};
	}

	@Override
	public @NotNull String plain(@NotNull Message message) {
		return PlainWords.of(messenger(), message);
	}

	@Override
	public boolean has(@NotNull String key) {
		return DefaultTextService.written(semantica, key);
	}

	@Override
	public @NotNull List<String> check(@NotNull Content content) {
		return semantica.check(content).stream().map(Issue::toString).toList();
	}

	/**
	 * Checks what the help says of commands: each description and each argument's name refers to a declared text.
	 *
	 * @param definitions the commands, such as those a module's defaults define
	 * @return what is wrong, each with its command; empty when nothing is
	 */
	public @NotNull List<String> checkHelp(@NotNull Map<String, CommandDefinition> definitions) {
		List<String> problems = new ArrayList<>();
		definitions.forEach((id, definition) -> Stream.concat(Stream.of(definition.getDescription()), definition.getArguments().values().stream())
				.filter(text -> !text.startsWith("{@") || !check(Content.of(text)).isEmpty())
				.forEach(text -> problems.add(id + ": " + text)));

		return problems;
	}

	/**
	 * The lines written to the console, in order.
	 *
	 * @return the lines
	 */
	public @NotNull List<String> log() {
		return log;
	}

	private final class TestPlatform implements Platform {
		@Override
		public @NotNull Recipient console() {
			return new Recipient() {
				@Override
				public @NotNull String name() {
					return "CONSOLE";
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

				@Override
				public boolean isConsole() {
					return true;
				}
			};
		}

		@Override
		public void log(@NotNull String line) {
			log.add(line);
		}

		@Override
		public @NotNull ComponentFlattener flattener() {
			return ComponentFlattener.basic();
		}

		@Override
		public void later(@NotNull Duration delay, @NotNull Runnable task) {
			task.run();
		}
	}
}
