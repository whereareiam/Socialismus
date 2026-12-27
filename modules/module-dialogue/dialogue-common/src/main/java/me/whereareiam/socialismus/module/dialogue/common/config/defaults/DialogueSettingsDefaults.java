package me.whereareiam.socialismus.module.dialogue.common.config.defaults;

import com.google.inject.Singleton;
import me.whereareiam.configura.merge.defaults.DefaultsProvider;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.common.moderation.SpiedMessages;
import me.whereareiam.socialismus.service.spy.SpySettings;

import java.time.Duration;
import java.util.List;

@Singleton
public class DialogueSettingsDefaults implements DefaultsProvider<DialogueSettings> {
	@Override
	public DialogueSettings supply(DialogueSettings config) {
		// Default values
		DialogueSettings.Messaging.Reply reply = new DialogueSettings.Messaging.Reply();
		reply.setTimeout(Duration.ofMinutes(5));

		DialogueSettings.Messaging.Conversations conversations = new DialogueSettings.Messaging.Conversations();
		conversations.setTtl(Duration.ofHours(24));
		conversations.setMaxConversations(10);

		DialogueSettings.Messaging.Offline offline = new DialogueSettings.Messaging.Offline();
		offline.setEnabled(true);
		offline.setMaxMessages(50);
		offline.setMaxPerSender(10);
		offline.setMaxAge(Duration.ofDays(30));
		offline.setSummaryDelay(Duration.ofSeconds(2));

		DialogueSettings.Messaging messaging = new DialogueSettings.Messaging();
		messaging.setReply(reply);
		messaging.setConversations(conversations);
		messaging.setOffline(offline);
		messaging.setConversationMode(true);
		messaging.setConfirmation(Duration.ofSeconds(3));
		messaging.setStyles(List.of("basic", "full"));

		config.setMessaging(messaging);

		DialogueSettings.Control.Toggle toggle = new DialogueSettings.Control.Toggle();
		toggle.setEnabled(true);
		toggle.setBypass(ConditionLists.permission("socialismus.dialogue.toggle.bypass"));

		DialogueSettings.Control.Ignore ignore = new DialogueSettings.Control.Ignore();
		ignore.setEnabled(true);
		ignore.setIncludesChat(false);
		ignore.setExempt(ConditionLists.permission("socialismus.dialogue.ignore.exempt"));

		DialogueSettings.Control control = new DialogueSettings.Control();
		control.setToggle(toggle);
		control.setIgnore(ignore);
		config.setControl(control);

		config.setSpy(SpySettings.defaults(SpiedMessages.ID, true, SpySettings.Repeat.JOIN));

		return config;
	}
}
