package me.whereareiam.socialismus.common.condition.type.message;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhraseTest {
	@ParameterizedTest
	@CsvSource(delimiter = ';', textBlock = """
			claim land;            land? claim!;            true
			claim land;            claim;                   false
			claim land;            reclaim land;            false
			claim* land;           claiming the land;       true
			claim*|protect* land;  protected LAND;          true
			claim*|protect* land;  sell land;               false
			whats ip;              What's the IP?;          true
			whats ip;              What’s the IP?;          true
			e-mail;                my e mail;               true
			e-mail;                mail e;                  false
			e-mail*;               the e-mails;             true
			straße;                Die STRASSE;             false
			остров;                Как найти ОСТРОВ?;       true
			""")
	void fitsWholeWordsInAnyOrder(String entry, String message, boolean fits) {
		assertEquals(fits, new Phrase(entry).fits(Phrase.words(message)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "  ", "claim |", "claim|", "*", "claim ?"})
	void refusesAnEntryWithoutAWord(String entry) {
		assertThrows(IllegalArgumentException.class, () -> new Phrase(entry));
	}

	@Test
	void readsAsItWasWritten() {
		assertEquals("how claim*|protect* land", new Phrase("how claim*|protect* land").toString());
	}
}
