package me.whereareiam.socialismus.module.colorizer.common.colouring;

import lombok.Getter;
import lombok.Setter;
import me.whereareiam.socialismus.common.writing.DefaultWritings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.model.config.ColorizerSettings;
import me.whereareiam.socialismus.module.colorizer.common.palette.DefaultColorizerService;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Written;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.colours;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.locked;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.logging;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.palette;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.player;
import static me.whereareiam.socialismus.module.colorizer.testing.TestColorizer.service;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Messages on their way through Socialismus's own writings.
 */
class ColourHandlerTest {
	private static final WritingPlace<Line> CHAT = WritingPlace.of("chat", Line.class);
	private static final WritingPlace<Line> PRIVATE = WritingPlace.of("dialogue:private", Line.class);

	private final Set<String> permissions = new CopyOnWriteArraySet<>(Set.of("vip"));
	private final SocialismusPlayer alice = player("Alice", permissions);
	private final ColorizerSettings settings = new ColorizerSettings();
	private final DefaultWritings writings = new DefaultWritings(new GeneratedChatMessages());
	private DefaultColorizerService service;

	@BeforeEach
	void setUp() {
		logging();
		settings.setPlaces(List.of("*"));
		service = service(List.of(palette("red", "#ff0000"), locked("blue", "vip", "#0000ff")));
		writings.add(new ColourHandler(service, new ColouredPlaces(() -> settings, writings)));
	}

	@Test
	void withoutAChoiceAMessageStaysAsItIs() {
		assertEquals(List.of("hello=none"), said(CHAT, "global", Component.text("hello")));
	}

	@Test
	void aMessageHasTheChosenColorAndTypedColorsWin() {
		service.choose(alice, service.palette("red").orElseThrow());

		assertEquals(
				List.of("hello =#ff0000", "there=#ffaa00"),
				said(CHAT, "global", Component.text("hello ").append(Component.text("there", NamedTextColor.GOLD)))
		);
	}

	@Test
	void aChoiceHasNoEffectWhileItsRequirementsAreNotMet() {
		service.choose(alice, service.palette("blue").orElseThrow());
		assertEquals(List.of("hello=#0000ff"), said(CHAT, "global", Component.text("hello")));

		permissions.clear();
		assertEquals(List.of("hello=none"), said(CHAT, "global", Component.text("hello")));

		permissions.add("vip");
		assertEquals(List.of("hello=#0000ff"), said(CHAT, "global", Component.text("hello")));
	}

	@Test
	void aGivenPaletteStaysWhateverItRequires() {
		permissions.clear();
		service.give(alice.getUniqueId(), service.palette("blue").orElseThrow());

		assertEquals(List.of("hello=#0000ff"), said(CHAT, "global", Component.text("hello")));
	}

	@Test
	void onlyThePlacesOfTheSettingsAreColored() {
		service.choose(alice, service.palette("red").orElseThrow());
		settings.setPlaces(List.of("chat"));
		settings.setExcluded(List.of("chat/staff"));

		assertEquals(List.of("hello=#ff0000"), said(CHAT, "global", Component.text("hello")));
		assertEquals(List.of("hello=none"), said(CHAT, "staff", Component.text("hello")));
		assertEquals(List.of("hello=none"), said(PRIVATE, null, Component.text("hello")));
	}

	@Test
	void oneChannelOfAPlaceCanBeColoredAlone() {
		service.choose(alice, service.palette("red").orElseThrow());
		settings.setPlaces(List.of("chat/global", "dialogue:private"));

		assertEquals(List.of("hello=#ff0000"), said(CHAT, "global", Component.text("hello")));
		assertEquals(List.of("hello=none"), said(CHAT, "local", Component.text("hello")));
		assertEquals(List.of("hello=#ff0000"), said(PRIVATE, null, Component.text("hello")));
	}

	private List<String> said(WritingPlace<Line> place, String channel, Component content) {
		Line line = new Line(alice, channel, content);
		writings.process(place, line);

		return colours(line.getContent());
	}

	@Getter
	private static final class Line implements Written {
		private final SocialismusPlayer sender;
		private final String channel;
		private final Recordings recordings = new Recordings();
		@Setter
		private Component content;

		private Line(SocialismusPlayer sender, String channel, Component content) {
			this.sender = sender;
			this.channel = channel;
			this.content = content;
		}

		@Override
		public @NotNull Recordings recordings() {
			return recordings;
		}

		@Override
		public @NotNull Optional<String> channel() {
			return Optional.ofNullable(channel);
		}
	}
}
