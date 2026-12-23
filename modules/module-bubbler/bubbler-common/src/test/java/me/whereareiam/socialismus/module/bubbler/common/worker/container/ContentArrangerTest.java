package me.whereareiam.socialismus.module.bubbler.common.worker.container;

import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.bubbler.api.model.bubble.Bubble;
import me.whereareiam.socialismus.module.bubbler.api.model.bubble.BubbleLine;
import me.whereareiam.socialismus.module.bubbler.api.model.bubble.BubbleMessage;
import me.whereareiam.socialismus.module.bubbler.api.type.ActivatorType;
import me.whereareiam.socialismus.module.bubbler.api.type.AnimationType;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContentArrangerTest {
	private final SocialismusPlayer alice = mock(SocialismusPlayer.class);

	@SuppressWarnings("unchecked")
	private final ContentArranger arranger = new ContentArranger(mock(WorkerProcessor.class), TestTexts.of());

	@BeforeEach
	void setUp() {
		Logger.init(mock(LoggingHelper.class));
		when(alice.getUsername()).thenReturn("Alice");

		when(alice.getUniqueId()).thenReturn(UUID.randomUUID());
	}

	@Test
	void showsWhatTheSenderWroteAsItCame_NeverAsFormattingOrPlaceholders() {
		BubbleMessage message = message(Component.text("<red>%player_name%</red>"));

		arranger.arrangeContent(message);

		assertEquals("> <red>%player_name%</red>", plain(lines(message).getFirst()));
	}

	@Test
	void keepsTheFormattingTheChatGaveTheMessage() {
		BubbleMessage message = message(MiniMessage.miniMessage().deserialize("<bold>loud</bold> calm"));

		arranger.arrangeContent(message);

		Component line = lines(message).getFirst();
		assertEquals("> loud calm", plain(line));
		assertEquals("<gray>> <bold>loud</bold> calm", MiniMessage.miniMessage().serialize(line).replace("</gray>", ""));
	}

	@Test
	void breaksLinesByTheCharactersPlayersSee_NotByTheirColours() {
		BubbleMessage message = message(MiniMessage.miniMessage().deserialize("<rainbow>twenty letters here</rainbow>"));

		arranger.arrangeContent(message);

		assertEquals(List.of("> twenty letters here"), lines(message).stream().map(ContentArrangerTest::plain).toList());
	}

	@Test
	void breaksBetweenWords_AndAWordWiderThanALineWithinIt() {
		BubbleMessage message = message(Component.text("one two three four five six seven " + "x".repeat(35)));

		arranger.arrangeContent(message);

		assertEquals(
				List.of("> one two three four five six", "> seven " + "x".repeat(24) + "-", "> " + "x".repeat(11)),
				lines(message).reversed().stream().map(ContentArrangerTest::plain).toList()
		);
	}

	private BubbleMessage message(Component content) {
		Bubble bubble = Bubble.builder()
				.display(Bubble.Display.builder().maxLinesCount(5).maxLineWidth(30).build())
				.format(Bubble.Format.builder()
						.format("<gray>> {message}")
						.initialFormat("")
						.finalFormat("")
						.queuedFormat("")
						.separatorFormat("-")
						.build())
				.style(Bubble.Style.builder().animation(AnimationType.POPOUT).build())
				.build();

		return BubbleMessage.builder()
				.sender(alice)
				.bubble(bubble)
				.content(content)
				.activatorType(ActivatorType.CHAT)
				.build();
	}

	private static List<Component> lines(BubbleMessage message) {
		return message.getGroups().peek().getLines().stream().map(BubbleLine::getContent).toList();
	}

	private static String plain(Component component) {
		return PlainTextComponentSerializer.plainText().serialize(component);
	}
}
