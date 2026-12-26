package me.whereareiam.socialismus.module.swapper.common.swapping;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.SwapSound;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperConditions;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.writing.ContentEdits;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Swaps what players write, wherever they write it. What the writer may not use stays as typed, and they are told
 * why; what a used swapper's conditions record, and its sound, wait until the text was sent.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SwapHandler implements WritingHandler {
	private static final String TEXTS = "swapper";

	private final SwapperConditions swappers;
	private final SwapRenderer renderer;
	private final ConditionTexts texts;

	@Override
	public @NotNull WritingStep step() {
		return WritingStep.SWAP;
	}

	@Override
	public void handle(@NotNull Writing writing) {
		SocialismusPlayer writer = writing.sender();
		String text = writing.text();
		Swapping swapping = Swapping.of(swappers.current(), writer, text, writing::isChangeable);

		swapping.refusals().forEach(refusal -> texts.denied(refusal.verdict(), TEXTS, Map.of("written", refusal.typed()))
				.ifPresent(writer::send));
		if (swapping.getMatches().isEmpty()) return;

		writing.replace(swapping.getMatches().stream().map(match -> edit(match, text, writer)).toList());
		for (Swapper swapper : swapping.used()) {
			writing.whenSent(swapping.verdict(swapper));
			play(writing, swapper.getSound());
		}
	}

	private ContentEdits.Edit edit(SwapMatcher.Match match, String text, SocialismusPlayer writer) {
		String typed = text.substring(match.start(), match.end());
		SwapRenderer.Replacement replacement = renderer.replacement(match.swapper(), match.swap(), typed, writer);

		return new ContentEdits.Edit(match.start(), match.end(), replacement.content(), replacement.styled());
	}

	private static void play(Writing writing, SwapSound sound) {
		if (sound == null || sound.getSound() == null || sound.getSound().isEmpty()) return;

		writing.whenSent(() -> writing.sender().playSound(sound.getSound(), sound.getVolume(), sound.getPitch()));
	}
}
