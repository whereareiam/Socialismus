package me.whereareiam.socialismus.common.text;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.commandant.message.CommandantMessages;
import me.whereareiam.configura.Configura;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.exception.DisplayFileException;
import me.whereareiam.semantica.Content;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.catalog.Catalog;
import me.whereareiam.semantica.catalog.Layer;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.format.adventure.Palette;
import me.whereareiam.semantica.format.adventure.TagPolicy;
import me.whereareiam.semantica.issue.Issue;
import me.whereareiam.semantica.source.file.ClasspathSource;
import me.whereareiam.semantica.source.file.FileSource;
import me.whereareiam.semantica.syntax.icu.IcuSyntax;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Holds Socialismus's Semantica, the texts of core, of Commandant and of each module, and the messenger the platform
 * builds over it. The messenger is built again on each reload, so the language settings take effect, and keeps the
 * display files of core and the modules; the one handed out stays the same and follows it. A network's translations, when
 * a plugin holds some, are asked before the language files. It has no texts until it is opened, which waits for the
 * migrations of the data directory.
 */
@Singleton
public class DefaultTextService implements TextService, EventListener {
	/**
	 * The tags the texts of files may hold: every one, also clicks and hovers, since the files are the
	 * administrator's. What a player wrote is a value of a text, whose tags are never read.
	 */
	public static final TagPolicy POLICY = TagPolicy.of(TagPolicy.Group.values());

	/**
	 * How the named styles of the texts look on a server without a network's palette: names and numbers are grey, so
	 * only the result of a notice has a strong colour.
	 */
	public static final Palette PALETTE = Palette.defaults().with(Map.of("name", "#AAAAAA", "number", "#AAAAAA"));

	/**
	 * The language the declared defaults are written in.
	 */
	private static final Locale DEFAULTS = Locale.ENGLISH;

	private static final String CORE = "socialismus";
	private static final String LANGUAGES = "languages";
	private static final String DISPLAY = "display.yml";

	private final Configura configura;
	private final Path dataPath;
	private final Provider<Settings> settings;
	private final MessengerFactory messengers;
	private final PartConditions conditions;
	private final ModulePlaceholders placeholders;
	private final Semantica semantica;
	private final Map<String, Path> displays = new ConcurrentHashMap<>();
	private final Messenger<SocialismusSender, Component> handedOut = new CurrentMessenger(this::current);
	private volatile Messenger<SocialismusSender, Component> messenger;

	@Inject
	public DefaultTextService(
			@NotNull Configura configura,
			@NotNull @Named("dataPath") Path dataPath,
			@NotNull Provider<Settings> settings,
			@NotNull MessengerFactory messengers,
			@NotNull PartConditions conditions,
			@NotNull ModulePlaceholders placeholders,
			@NotNull EventManager eventManager
	) {
		this.configura = configura;
		this.dataPath = dataPath;
		this.settings = settings;
		this.messengers = messengers;
		this.conditions = conditions;
		this.placeholders = placeholders;
		this.semantica = Semantica.builder()
				.syntax(new IcuSyntax())
				.defaultLocale(DEFAULTS)
				.authority(messengers.authority())
				.issues(issue -> Logger.warn("Texts: %s", issue))
				.build();
		displays.put(CORE, dataPath.resolve(DISPLAY));

		eventManager.register(this);
	}

	/**
	 * Writes the default texts of core and Commandant that the language files lack, and reads the files.
	 */
	public void open() {
		Path languages = dataPath.resolve(LANGUAGES);
		ClasspathSource core = ClasspathSource.of(SocialismusMessages.class, configura);
		ClasspathSource commandant = ClasspathSource.of(CommandantMessages.class, configura);
		writeMissing(languages, () -> core.writeMissing(languages));
		writeMissing(languages, () -> commandant.writeMissing(languages));

		semantica.replace(CORE,
				Layer.owned(CORE, core, Layer.DEFAULTS),
				Layer.owned(CORE, commandant, Layer.DEFAULTS),
				Layer.owned(CORE, FileSource.of(languages, configura), Layer.OVERRIDES)
		);
	}

	@Override
	public @NotNull Messenger<SocialismusSender, Component> messenger() {
		return handedOut;
	}

	private Messenger<SocialismusSender, Component> current() {
		Messenger<SocialismusSender, Component> current = messenger;
		if (current != null) return current;

		synchronized (this) {
			if (messenger == null) messenger = build();
			return messenger;
		}
	}

	@Override
	public @NotNull TextSource add(@NotNull String owner, @NotNull Class<?> anchor, @NotNull Path folder) {
		Objects.requireNonNull(owner, "owner");

		ClasspathSource defaults = ClasspathSource.of(anchor, configura);
		Path languages = folder.resolve(LANGUAGES);
		writeMissing(languages, () -> defaults.writeMissing(languages, owner));
		semantica.replace(owner,
				Layer.owned(owner, defaults, Layer.DEFAULTS),
				Layer.owned(owner, FileSource.builder(languages, configura).prefix(owner).build(), Layer.OVERRIDES)
		);
		Path display = folder.resolve(DISPLAY);
		displays.put(owner, display);
		addDisplay(current(), owner, display);

		return () -> {
			if (!displays.remove(owner, display)) return;

			semantica.remove(owner);
			current().displays().remove(owner);
		};
	}

	@Override
	public @NotNull String plain(@NotNull Message message) {
		return PlainWords.of(messenger(), message);
	}

	@Override
	public boolean has(@NotNull String key) {
		return written(semantica, key);
	}

	// A blank text says nothing, so it leaves its place to the next key, such as a feature's denied text to
	// Socialismus's own.
	static boolean written(Semantica semantica, String key) {
		Catalog catalog = semantica.getCatalog();

		return Stream.of(semantica.getDefaultLocale(), Locale.ROOT)
				.map(locale -> catalog.entry(locale, key))
				.flatMap(Optional::stream)
				.anyMatch(entry -> !entry.source().isBlank());
	}

	@Override
	public @NotNull List<String> check(@NotNull Content content) {
		return semantica.check(content).stream().map(Issue::toString).toList();
	}

	/**
	 * Reads the language files again and builds the messenger anew, with the language settings as they are now.
	 *
	 * @param event the reload
	 */
	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		semantica.reload();
		synchronized (this) {
			messenger = build();
		}
	}

	/**
	 * Stops watching the language files.
	 */
	public void close() {
		semantica.close();
	}

	private Messenger<SocialismusSender, Component> build() {
		Settings.Language language = settings.get().getLanguage();
		Locale fallback = language != null && language.getFallback() != null
				? Locale.forLanguageTag(language.getFallback())
				: DEFAULTS;
		boolean clientLanguage = language == null || language.getPlayers() != Settings.Language.Players.FALLBACK;

		Messenger<SocialismusSender, Component> built = messengers.begin()
				.semantica(semantica)
				.policy(POLICY)
				.palette(PALETTE)
				.languages(languages -> languages.fallback(fallback).clientLanguage(clientLanguage))
				.placeholders(filled -> filled.add(placeholders))
				.conditions(conditions)
				.build();
		displays.forEach((owner, file) -> addDisplay(built, owner, file));

		return built;
	}

	private static void writeMissing(Path languages, DefaultsWriter writer) {
		try {
			writer.write();
		} catch (IOException exception) {
			Logger.warn("The default texts cannot be written to %s: %s", languages, exception.getMessage());
		}
	}

	private static void addDisplay(Messenger<SocialismusSender, Component> messenger, String owner, Path file) {
		try {
			messenger.displays().add(owner, file);
		} catch (DisplayFileException exception) {
			Logger.warn("The display file %s cannot be read, its texts are shown in the chat: %s", file, exception.getMessage());
		}
	}

	/**
	 * Writes the default texts a languages folder lacks.
	 */
	@FunctionalInterface
	private interface DefaultsWriter {
		void write() throws IOException;
	}
}
