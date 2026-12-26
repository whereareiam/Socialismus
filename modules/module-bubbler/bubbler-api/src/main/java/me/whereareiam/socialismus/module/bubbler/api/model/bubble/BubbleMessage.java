package me.whereareiam.socialismus.module.bubbler.api.model.bubble;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import me.whereareiam.socialismus.model.condition.Recordings;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.bubbler.api.type.ActivatorType;
import me.whereareiam.socialismus.writing.WritingPlace;
import me.whereareiam.socialismus.writing.Written;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Queue;

/**
 * Represents a complete bubble message ready for display.
 * Contains the sender, recipients, bubble configuration, and formatted content.
 */
@Getter
@Setter
@ToString
@SuperBuilder(toBuilder = true)
public class BubbleMessage implements Written {
  /**
   * Bubbles as a place where players write: those raised by {@code /socialismus bubble}. A bubble raised by a chat
   * message shows what was written, and checked, in chat.
   */
  public static final WritingPlace<BubbleMessage> PLACE = WritingPlace.of("bubbler:bubble", BubbleMessage.class);

  private final SocialismusPlayer sender;
  private Collection<SocialismusPlayer> recipients;

  private Bubble bubble;
  private Queue<BubbleGroup> groups;

  private Component content;
  private ActivatorType activatorType;
  /**
   * The id of the chat whose message raised the bubble; {@code null} when another activator raised it.
   */
  private String chat;
  private boolean cancelled;

  /**
   * What is recorded once the bubble is shown.
   */
  @Builder.Default
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  @ToString.Exclude
  private Recordings recordings = new Recordings();

  @Override
  public @NotNull Recordings recordings() {
    return recordings;
  }
}
