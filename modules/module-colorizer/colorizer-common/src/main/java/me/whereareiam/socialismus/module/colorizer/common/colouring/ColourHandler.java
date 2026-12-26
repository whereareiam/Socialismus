package me.whereareiam.socialismus.module.colorizer.common.colouring;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.module.colorizer.common.palette.DefaultColorizerService;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;

/**
 * Colours what players write in the palette they chose. The colours they type stay, and a palette whose
 * {@code requires} they no longer meet has no effect until they do again.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class ColourHandler implements WritingHandler {
	private final DefaultColorizerService palettes;
	private final ColouredPlaces places;

	@Override
	public @NotNull WritingStep step() {
		return WritingStep.COLOUR;
	}

	@Override
	public void handle(@NotNull Writing writing) {
		if (!places.contain(writing)) return;

		palettes.wornBy(writing.sender()).ifPresent(worn -> {
			writing.restyle(Colouring.colour(writing.content(), worn.gradient(), writing.kept()));
			if (worn.verdict() != null) writing.whenSent(worn.verdict());
		});
	}
}
