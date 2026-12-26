package me.whereareiam.socialismus.integration.statistics.error;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatisticsErrorsTest {
	@ParameterizedTest
	@ValueSource(strings = {
			"Could not parse \"<red>hello Bob\"",
			"For input string: \"meet me at spawn\"",
			"Cannot read the chat of Alice",
			"Index 5 out of bounds for length 3, wrote Alice",
			"Alice",
			"two\nlines",
			"Cannot invoke \"String.length()\" because \"<local1>\" is null\nAlice"
	})
	void hidesWhatMayQuoteAPlayer(String message) {
		assertEquals("[message hidden]", StatisticsErrors.MESSAGES.apply(message));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"Cannot invoke \"String.length()\" because \"<local1>\" is null",
			"Cannot invoke \"String.length()\" because the return value of \"a.B.name()\" is null",
			"Cannot read field \"name\" because \"this.chat\" is null",
			"Cannot load from int array because \"<local2>\" is null",
			"Index 5 out of bounds for length 3",
			"'boolean com.google.gson.JsonObject.isEmpty()'",
			"'void a.B.<init>(java.lang.String, int)'"
	})
	void keepsWhatJavaSaysAboutTheCode(String message) {
		assertEquals(message, StatisticsErrors.MESSAGES.apply(message));
	}
}
