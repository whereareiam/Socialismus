package me.whereareiam.socialismus.module.roomster.common.news;

import org.jetbrains.annotations.NotNull;

/**
 * Takes news to the other servers, whose Roomster hands them to {@link Newsroom#deliver}.
 */
@FunctionalInterface
public interface RemoteNews {
	/**
	 * Sends news to every other server.
	 *
	 * @param news the news
	 */
	void send(@NotNull RoomNews news);
}
