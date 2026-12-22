package me.whereareiam.socialismus.platform.neoforge.logging;

import com.google.inject.Inject;
import com.google.inject.Provider;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.config.Settings;
import org.slf4j.Logger;

@RequiredArgsConstructor(onConstructor_ = @Inject)
public class NeoForgeLoggingHelper implements LoggingHelper {
	private final Logger logger;
	private final Provider<Settings> settings;

	@Override
	public void info(String message, Object... objects) {
		if (settings.get().getLevel() >= 2)
			logger.info(String.format(message, objects));
	}

	@Override
	public void warn(String message, Object... objects) {
		if (settings.get().getLevel() >= 1)
			logger.warn(String.format(message, objects));
	}

	@Override
	public void severe(String message, Throwable throwable) {
		if (settings.get().getLevel() >= 0)
			logger.error(message, throwable);
	}

	@Override
	public void severe(String message, Object... objects) {
		if (settings.get().getLevel() >= 0)
			logger.error(String.format(message, objects));
	}

	@Override
	public void debug(String message, Object... objects) {
		if (settings.get().getLevel() >= 3)
			logger.info(String.format(message, objects));
	}
}
