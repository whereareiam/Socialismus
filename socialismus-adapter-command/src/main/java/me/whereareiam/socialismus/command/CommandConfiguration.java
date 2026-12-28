package me.whereareiam.socialismus.command;

import com.google.inject.AbstractModule;
import com.google.inject.multibindings.Multibinder;
import me.whereareiam.socialismus.command.text.CommandMessages;
import me.whereareiam.socialismus.command.text.GeneratedCommandMessages;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.service.CommandService;

public class CommandConfiguration extends AbstractModule {
	@Override
	protected void configure() {
		bind(CommandService.class).to(DefaultCommandService.class);
		bind(CommandMessages.class).toInstance(new GeneratedCommandMessages());

		// Started after the chats, which the common configuration binds before
		Multibinder<RuntimeLifecycle> lifecycles = Multibinder.newSetBinder(binder(), RuntimeLifecycle.class);
		lifecycles.addBinding().to(DefaultCommandService.class);
		lifecycles.addBinding().to(ChatCommandRegistrar.class);
	}
}
