package me.whereareiam.socialismus.module.swapper.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.SwapperService;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.service.completion.ChatCompletionSource;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/**
 * Offers players the texts that are swapped for them, such as {@code :smile:}, while they type in chat.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class WrittenCompletions implements ChatCompletionSource {
	private final SwapperService service;

	@Override
	public @NotNull Collection<String> words(@NotNull SocialismusPlayer player) {
		return service.usableSwappers(player).stream()
				.filter(Swapper::isSuggest)
				.flatMap(swapper -> swapper.getSwaps() == null ? Stream.empty() : swapper.getSwaps().stream())
				.map(swap -> swap.getWritten() == null ? List.<String>of() : swap.getWritten())
				.flatMap(List::stream)
				.toList();
	}
}
