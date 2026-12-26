package me.whereareiam.socialismus.module.chatter.common.answer;

import com.google.inject.Singleton;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Where answers everyone reads go besides this server, set while SocialismusNetwork is installed.
 */
@Singleton
public class RemoteAnswers {
	private volatile Publisher publisher;

	/**
	 * Sends answers through a publisher from now on, or nowhere.
	 *
	 * @param publisher the publisher, {@code null} for none
	 */
	public void use(@Nullable Publisher publisher) {
		this.publisher = publisher;
	}

	/**
	 * Shows an answer to the readers of its question on other servers.
	 *
	 * @param message the id of the question's message
	 * @param answer  the answer
	 */
	public void publish(int message, @NotNull Answer answer) {
		Publisher current = publisher;
		if (current != null) current.publish(message, answer);
	}

	/**
	 * Takes answers to other servers.
	 */
	@FunctionalInterface
	public interface Publisher {
		/**
		 * Sends an answer.
		 *
		 * @param message the id of the question's message
		 * @param answer  the answer
		 */
		void publish(int message, @NotNull Answer answer);
	}
}
