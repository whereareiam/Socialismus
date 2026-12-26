package me.whereareiam.socialismus.module.warden.common.check;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddressesTest {
	@ParameterizedTest
	@ValueSource(strings = {
			"example.com", "https://example.museum/a?b=c", "play.example.me", "discord.gg/abc", "10.0.0.1", "10.0.0.1:25565",
			"mc.example.net:25565", "EXAMPLE.COM", "example.me/join", "пример.рф"
	})
	void anAddressIsFound(String address) {
		assertEquals(List.of(address), found("join " + address + " now"));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"ok.so what", "wait...what", "do.it", "version 1.21.11", "e.g. this", "3.5 hearts", "me@example.com", "999.1.1.1",
			"call.me later", "hello.world", "example.museum", "1.2.3.4.5"
	})
	void ordinaryTextIsNoAddress(String text) {
		assertEquals(List.of(), found(text));
	}

	@Test
	void theEndOfTheSentenceIsNotPartOfTheAddress() {
		assertEquals(List.of("example.com/a", "example.org"), found("(see example.com/a), or example.org."));
	}

	private static List<String> found(String text) {
		return Addresses.find(text).stream().map(part -> text.substring(part.start(), part.end())).toList();
	}
}
