package me.whereareiam.socialismus.module.chirper.api.model.announcer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.annotation.merge.Merge;
import me.whereareiam.configura.type.merge.WhenPresent;
import me.whereareiam.socialismus.module.chirper.api.type.OrderType;

import java.util.List;

@Getter
@ToString
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
public class Announcer {
    private boolean enabled;
    private List<String> announcements;
    private AnnouncerSettings settings;
    /**
     * What a player must meet to receive any announcement of this announcer, checked with the part recipient. While
     * nobody meets it, the next announcement waits for its turn.
     */
    @Merge(present = WhenPresent.KEEP_AS_WRITTEN)
    private Requirements requires;

    @Getter
    @ToString
    @NoArgsConstructor
    @SuperBuilder(toBuilder = true)
    public static class AnnouncerSettings {
        private OrderType order;
        private int minPlayers;
        private int interval;
        private int delay;
    }
}
