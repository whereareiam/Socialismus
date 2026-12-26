package me.whereareiam.socialismus.logging;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LoggerTest {
	private final LoggingHelper log = mock(LoggingHelper.class);
	private final ErrorListener listener = mock(ErrorListener.class);
	private final RuntimeException failure = new IllegalStateException("broken");

	LoggerTest() {
		Logger.init(log);
	}

	@AfterEach
	void forget() {
		Logger.setErrorListener(null);
		Logger.init(null);
	}

	@Test
	void logsTheErrorAndPassesOnOnlyTheTemplate() {
		Logger.setErrorListener(listener);

		Logger.severe(failure, "Could not greet %s", "Alice");

		verify(log).severe("Could not greet Alice", failure);
		verify(listener).logged(failure, "Could not greet %s");
	}

	@Test
	void logsWithoutAListener() {
		assertDoesNotThrow(() -> Logger.severe(failure, "Could not greet %s", "Alice"));
	}
}
