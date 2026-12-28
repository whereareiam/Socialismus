package me.whereareiam.socialismus.common.text;

import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.type.Format;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.platform.MessengerBuilder;
import me.whereareiam.semantica.Authority;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.format.adventure.Palette;
import me.whereareiam.semantica.format.adventure.StyleTag;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.config.Settings;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DefaultTextServiceTest {
	private static final Configura YAML = Config.builder().format(Format.YAML).build();

	@TempDir
	private Path data;

	private Authority network = Authority.NONE;
	private Semantica semantica;
	private DefaultTextService texts;

	@AfterEach
	void close() {
		if (texts != null) texts.close();
	}

	@Test
	void writesAModulesTextsIntoOneFilePerLanguage_WithoutItsId() throws IOException {
		add();

		Path written = module().resolve("en.yml");
		assertTrue(Files.exists(written), "The module's texts were not written");
		assertFalse(Files.exists(module().resolve("en")), "The module got a folder for one language too");
		assertEquals("Welcome", YAML.readNode(Files.newInputStream(written)).path("welcome").asText());
		assertEquals("Welcome", read("greeter.welcome"));
	}

	@Test
	void readsWhatAnAdminChanged_AndTheDefaultOfTheRest() throws IOException {
		write(module().resolve("en.yml"), "welcome: \"Hello\"");
		write(module().resolve("de.yml"), "welcome: \"Hallo\"");

		add();

		assertEquals("Hello", read("greeter.welcome"));
		assertEquals("Hallo", semantica.resolve(Message.of("greeter.welcome"), Locale.GERMAN).plain());
		assertEquals("Goodbye", read("greeter.goodbye"));
	}

	@Test
	void changesATextOutsideTheModulesIdInSocialismussOwnFiles() throws IOException {
		write(data.resolve("languages/en/socialismus/conditions.yml"), "denied: {greeter: {below: \"Play longer\"}}");

		add();

		assertEquals("Play longer", read("socialismus.conditions.denied.greeter.below"));
		assertFalse(Files.readString(module().resolve("en.yml")).contains("Too new"), "The module's file holds a text it cannot change");
	}

	@Test
	void takesANetworksTextFirst_AndItsOwnWhereTheNetworkHasNone() throws IOException {
		network = (message, locale) -> message.getKey().equals("greeter.welcome") && locale.equals(Locale.GERMAN)
				? Value.text("Willkommen")
				: null;
		write(module().resolve("de.yml"), "welcome: \"Hallo\"\ngoodbye: \"Bis dann\"");

		add();

		assertEquals("Willkommen", semantica.resolve(Message.of("greeter.welcome"), Locale.GERMAN).plain());
		assertEquals("Bis dann", semantica.resolve(Message.of("greeter.goodbye"), Locale.GERMAN).plain());
		assertEquals("Welcome", read("greeter.welcome"));
	}

	@Test
	void namesItsOwnTextsAfterItself_InTheirKeysAndTheirFiles() {
		add();

		assertTrue(texts.has("socialismus.messages.prefix"));
		assertTrue(Files.exists(data.resolve("languages/en/socialismus/messages.yml")), "The prefix was not written");
	}

	@Test
	void showsNamesAndNumbersInGrey_SoOnlyTheResultStandsOut() {
		assertEquals(0xAAAAAA, DefaultTextService.PALETTE.look(StyleTag.NAME).color());
		assertEquals(0xAAAAAA, DefaultTextService.PALETTE.look(StyleTag.NUMBER).color());
		assertEquals(Palette.defaults().look(StyleTag.BAD), DefaultTextService.PALETTE.look(StyleTag.BAD));
	}

	@Test
	void readsAndWritesNothingUntilItIsOpened() throws IOException {
		write(data.resolve("languages/en/socialismus/chat.yml"), "closed: \"{@nowhere.prefix}Closed\"");

		make();

		assertFalse(texts.has("socialismus.messages.prefix"));
		assertFalse(Files.exists(data.resolve("languages/en/socialismus/messages.yml")));
	}

	@Test
	void reportsATextThatPullsInAMissingOne_AndReadsTheOthers() throws IOException {
		LoggingHelper log = mock(LoggingHelper.class);
		Logger.init(log);
		write(data.resolve("languages/en/socialismus/chat.yml"), "mine: \"{@nowhere.prefix}Closed\"\nother: \"Open\"");

		add();

		verify(log, atLeastOnce()).warn(anyString(), any(Object[].class));
		assertEquals("Open", read("socialismus.chat.other"));
	}

	private void add() {
		make();
		texts.open();
		texts.add("greeter", GreeterMessages.class, data.resolve("modules/greeter"));
	}

	private void make() {
		MessengerBuilder<SocialismusSender, Component, ?> builder = builder();
		texts = new DefaultTextService(YAML, data, Settings::new, factory(builder), mock(PartConditions.class), mock(ModulePlaceholders.class), mock(EventManager.class));
	}

	private MessengerFactory factory(MessengerBuilder<SocialismusSender, Component, ?> builder) {
		return new MessengerFactory() {
			@Override
			public MessengerBuilder<SocialismusSender, Component, ?> begin() {
				return builder;
			}

			@Override
			public Authority authority() {
				return network;
			}
		};
	}

	private Path module() {
		return data.resolve("modules/greeter/languages");
	}

	private String read(String key) {
		return semantica.resolve(Message.of(key), Locale.ENGLISH).plain();
	}

	// A builder that keeps the texts it is given and builds a messenger that shows nothing.
	@SuppressWarnings("unchecked")
	private MessengerBuilder<SocialismusSender, Component, ?> builder() {
		Messenger<SocialismusSender, Component> messenger = mock(Messenger.class, RETURNS_DEEP_STUBS);

		return mock(MessengerBuilder.class, call -> switch (call.getMethod().getName()) {
			case "semantica" -> {
				semantica = call.getArgument(0);
				yield call.getMock();
			}
			case "build" -> messenger;
			default -> call.getMock();
		});
	}

	private static void write(Path file, String text) throws IOException {
		Files.createDirectories(file.getParent());
		Files.writeString(file, text);
	}
}
