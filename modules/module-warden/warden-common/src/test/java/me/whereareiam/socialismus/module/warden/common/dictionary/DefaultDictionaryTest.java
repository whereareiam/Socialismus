package me.whereareiam.socialismus.module.warden.common.dictionary;

import me.whereareiam.socialismus.module.warden.api.dictionary.Dictionary;
import me.whereareiam.socialismus.module.warden.api.model.dictionary.WrittenDictionary;
import me.whereareiam.socialismus.module.warden.common.TestWarden;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultDictionaryTest {
	@Test
	void wordsAndPhrasesAreFoundWhole_AndPartsInsideOthers() {
		Dictionary dictionary = dictionary("{ id: a, entries: [cat, free diamonds, c++, { text: dog, part: true }, { pattern: \"b+u+g\" }] }");

		assertEquals(List.of("Cat"), found(dictionary, "Cat, category, concat"));
		assertEquals(List.of("free  Diamonds"), found(dictionary, "get free  Diamonds!"));
		assertEquals(List.of("c++"), found(dictionary, "i write c++."));
		assertEquals(List.of("dog"), found(dictionary, "a hotdogs"));
		assertEquals(List.of("bbUug"), found(dictionary, "debbUug"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"badword", "BadWord", "b.a.d.w.o.r.d", "b4dw0rd", "baaadwooord", "b a d w o r d", "b@d-word", "bádwörd", "bаdword", "b_a_d_w_o_r_d"})
	void aDisguisedWordIsFound(String written) {
		Dictionary dictionary = dictionary("{ id: a, disguised: true, entries: [badword] }");

		assertEquals(List.of(written), found(dictionary, "you " + written + "!"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"as soon as possible", "has set", "a silly game", "class", "assassin", "bass"})
	void ordinaryTextIsNoDisguise(String text) {
		assertEquals(List.of(), found(dictionary("{ id: a, disguised: true, entries: [ass, asset] }"), text));
	}

	@Test
	void aWebsiteCoversItsSubdomains_AndAPathOnlyWhatIsBelowIt() {
		Dictionary dictionary = dictionary("{ id: a, entries: [example.com, \"forum.net/rules\", { pattern: \".*\\\\.gov\" }] }");

		assertTrue(dictionary.lists("https://www.Example.com/shop?a=b"));
		assertTrue(dictionary.lists("play.example.com:25565"));
		assertTrue(dictionary.lists("forum.net/rules/1"));
		assertTrue(dictionary.lists("nasa.gov"));
		assertFalse(dictionary.lists("notexample.com"));
		assertFalse(dictionary.lists("example.com.evil.net"));
		assertFalse(dictionary.lists("https://example.com@evil.net"));
		assertFalse(dictionary.lists("forum.net/other"));
	}

	@Test
	void aLongDictionaryIsSearchedOnTheChatThread() {
		String entries = IntStream.range(0, 3000).mapToObj(number -> "w" + Integer.toString(number * 7919, 36) + "rd").collect(Collectors.joining(", "));
		Dictionary dictionary = dictionary("{ id: a, disguised: true, entries: [" + entries + "] }");
		String text = "a message as long as the game lets a player write it ".repeat(5).substring(0, 256);

		assertTimeout(Duration.ofSeconds(2), () -> IntStream.range(0, 20).forEach(ignored -> dictionary.find(text)));
	}

	private static Dictionary dictionary(String yaml) {
		return DefaultDictionary.of(TestWarden.read(yaml, WrittenDictionary.class));
	}

	private static List<String> found(Dictionary dictionary, String text) {
		return dictionary.find(text).stream().map(part -> text.substring(part.start(), part.end())).toList();
	}
}
