package me.whereareiam.socialismus.module.essentials.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.essentials.api.feature.FeatureManager;
import me.whereareiam.socialismus.module.essentials.api.model.feature.Feature;
import me.whereareiam.socialismus.module.essentials.api.text.EssentialsMessages;
import me.whereareiam.socialismus.service.text.TextService;
import org.incendo.cloud.annotations.Command;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class FeaturesCommand {
	private static final String COMMAND_NAME = "features";
	private final TextService texts;
	private final EssentialsMessages messages;
	private final FeatureManager featureManager;

	@Definition(COMMAND_NAME)
	@Command("features")
	public void onCommand(SocialismusPlayer player) {
		EssentialsMessages.Features texts = messages.features();
		Map<String, Feature> features = featureManager.getActiveFeatures();

		List<Value> lines = new ArrayList<>();
		for (String feature : features.keySet()) {
			if (!lines.isEmpty()) lines.add(Value.text("\n"));
			lines.add(Value.nested(texts.feature(feature)));
		}

		this.texts.messenger().send(player, texts.list(lines.isEmpty() ? Value.nested(texts.none()) : Value.joined(lines)));
	}
}
