package me.whereareiam.socialismus.module.essentials.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.api.feature.Features;
import me.whereareiam.socialismus.module.essentials.api.text.EssentialsMessages;
import org.incendo.cloud.annotations.Command;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code /socialismus features}: lists Essentials' features and which of them are on.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class FeaturesCommand {
	private final EssentialsMessages messages;
	private final Features features;

	@Definition("features")
	@Command("features")
	public void onCommand(SocialismusSender sender) {
		EssentialsMessages.Features texts = messages.features();

		List<Value> lines = new ArrayList<>();
		for (Feature feature : features.all()) {
			if (!lines.isEmpty()) lines.add(Value.text("\n"));
			lines.add(Value.nested(features.isRunning(feature.getId()) ? texts.on(feature.getId()) : texts.off(feature.getId())));
		}

		sender.send(texts.list(Value.joined(lines)));
	}
}
