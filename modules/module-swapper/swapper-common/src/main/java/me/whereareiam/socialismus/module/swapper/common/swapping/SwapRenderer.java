package me.whereareiam.socialismus.module.swapper.common.swapping;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.service.text.TextService;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Makes what takes the place of a match.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SwapRenderer {
	private final TextService texts;

	/**
	 * Makes what takes the place of a match, picking one of the swap's contents.
	 *
	 * @param swapper the swapper
	 * @param swap    its swap
	 * @param typed   what the player typed
	 * @param writer  the player
	 * @return the replacement
	 */
	public @NotNull Replacement replacement(@NotNull Swapper swapper, @NotNull Swap swap, @NotNull String typed, @NotNull SocialismusPlayer writer) {
		List<String> contents = swap.getContent();
		Component content = render(contents.get(ThreadLocalRandom.current().nextInt(contents.size())), typed, writer);
		boolean styled = isStyled(content);
		if (swapper.getHover() == null || swapper.getHover().isEmpty()) return new Replacement(content, styled);

		Component hovered = Component.text()
				.hoverEvent(render(swapper.getHover(), typed, writer))
				.append(content)
				.build();

		return new Replacement(hovered, styled);
	}

	/**
	 * Makes the first content of a swap, for a player who looks at what they can write.
	 *
	 * @param swap   the swap
	 * @param typed  what a player would type
	 * @param viewer the player who looks
	 * @return the content
	 */
	public @NotNull Component content(@NotNull Swap swap, @NotNull String typed, @NotNull SocialismusPlayer viewer) {
		return render(swap.getContent().getFirst(), typed, viewer);
	}

	/**
	 * Makes every content of a swap, one after another, for a player who looks at what they can write.
	 *
	 * @param swap   the swap
	 * @param typed  what a player would type
	 * @param viewer the player who looks
	 * @return the contents
	 */
	public @NotNull Component contents(@NotNull Swap swap, @NotNull String typed, @NotNull SocialismusPlayer viewer) {
		Component contents = Component.empty();
		boolean first = true;
		for (String content : swap.getContent()) {
			if (!first) contents = contents.append(Component.space());
			contents = contents.append(render(content, typed, viewer));
			first = false;
		}

		return contents;
	}

	private Component render(String content, String typed, SocialismusPlayer viewer) {
		return texts.word(viewer, Display.chat(Content.of(content)).with("matched", typed));
	}

	private static boolean isStyled(Component content) {
		return content.hasStyling() || content.children().stream().anyMatch(SwapRenderer::isStyled);
	}

	/**
	 * What takes the place of a match.
	 *
	 * @param content the content
	 * @param styled  whether it has looks of its own, so nothing colours it afterwards
	 */
	public record Replacement(@NotNull Component content, boolean styled) {
	}
}
