package me.whereareiam.socialismus.common.text;

import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The texts of files may hold clicks and hovers, which show and use the values of the text.
 */
class AdministratorTagsTest {
	private final TestTexts texts = TestTexts.of();
	private final SocialismusPlayer alice = texts.sending(mock(SocialismusPlayer.class));

	@Test
	void aClickAndAHoverUseTheValuesOfTheText() {
		Component text = render("<click:suggest_command:'/msg {name} '><hover:show_text:'<gray>Message {name}'>@{name}</hover></click>", "Bob");

		assertEquals("@Bob", TestTexts.plain(text));
		assertEquals(ClickEvent.suggestCommand("/msg Bob "), first(text, Component::clickEvent));
		assertEquals("Message Bob", TestTexts.plain((Component) first(text, Component::hoverEvent).value()));
	}

	@Test
	void whatAPlayerWroteIsNeverATag() {
		String written = "<click:run_command:'/op me'>x</click>";

		assertEquals("says " + written, TestTexts.plain(render("says {name}", written)));
	}

	private Component render(String content, String name) {
		when(alice.getUniqueId()).thenReturn(new UUID(0, 1));

		return texts.word(alice, Display.chat(Content.of(content)).with("name", name));
	}

	private static <T> T first(Component component, Function<Component, T> property) {
		T value = property.apply(component);
		if (value != null) return value;

		return component.children().stream().map(child -> first(child, property)).filter(Objects::nonNull).findFirst().orElse(null);
	}
}
