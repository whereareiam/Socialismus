package me.whereareiam.socialismus.module.chirper.api;

import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chirper.api.model.announcement.Announcement;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public interface AnnouncementBroadcaster {
    void broadcast(Announcement announcement);

    void broadcast(Announcement announcement, boolean simplified);

    /**
     * Broadcasts an announcement to those of the given players who meet its conditions.
     *
     * @param announcement the announcement
     * @param players      the players it may reach
     * @return whether it reaches any of them
     */
    boolean broadcast(@NotNull Announcement announcement, @NotNull Collection<SocialismusPlayer> players);
}
