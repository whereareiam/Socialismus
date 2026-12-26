package me.whereareiam.socialismus.platform.paper.renderer;

import io.papermc.paper.chat.ChatRenderer;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * Renders a message as another renderer does, and tells when the line of its last viewer is rendered. Paper renders
 * each viewer's line right before sending it, one after another, so the lines of all others are out by then.
 */
@RequiredArgsConstructor
public class DeliveryRenderer implements ChatRenderer {
	private final ChatRenderer renderer;
	private final Set<Audience> viewers;
	private final Runnable delivered;

	private int rendered;

	@Override
	public @NotNull Component render(
			@NotNull Player source,
			@NotNull Component sourceDisplayName,
			@NotNull Component message,
			@NotNull Audience viewer
	) {
		Component line = renderer.render(source, sourceDisplayName, message, viewer);
		if (++rendered == viewers.size()) delivered.run();

		return line;
	}
}
