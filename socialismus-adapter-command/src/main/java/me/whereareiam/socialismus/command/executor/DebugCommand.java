package me.whereareiam.socialismus.command.executor;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.model.ExtensionDescriptor;
import me.whereareiam.chassis.model.InstalledExtension;
import me.whereareiam.chassis.type.ExtensionState;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.Constants;
import me.whereareiam.socialismus.command.text.CommandMessages;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.type.PlatformType;
import me.whereareiam.socialismus.type.PluginType;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DebugCommand {
	private final TextService texts;
	private final CommandMessages messages;
	private final Provider<Extensions> modules;

	@Definition("debug")
	@Command("socialismus debug")
	public void command(@NotNull SocialismusSender actor) {
		List<Value> modules = new ArrayList<>();
		for (InstalledExtension extension : this.modules.get().list()) {
			if (extension.getState() != ExtensionState.ENABLED) continue;

			ExtensionDescriptor module = extension.getDescriptor();
			if (!modules.isEmpty()) modules.add(Value.text("\n"));
			modules.add(Value.nested(messages.debug().module(
					module.getName(),
					module.getVersion().toString(),
					String.join(", ", module.getAuthors())
			)));
		}

		texts.messenger().send(actor, messages.debug().info(
				Constants.SERVER_VERSION.name(),
				Constants.VERSION,
				PlatformType.getType().name(),
				PluginType.getType().name(),
				System.getProperty("java.version"),
				System.getProperty("os.name"),
				Value.joined(modules)
		));
	}
}
