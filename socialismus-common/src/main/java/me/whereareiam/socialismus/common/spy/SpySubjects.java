package me.whereareiam.socialismus.common.spy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.plugin.PluginReloadedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.spy.SpySubject;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * The subjects staff can watch, by id. Their conditions are bound when they are added and again after every reload; a
 * subject whose lists cannot be bound then keeps those it had.
 */
@Singleton
public class SpySubjects implements EventListener {
	private final Map<String, BoundSubject> subjects = new ConcurrentSkipListMap<>();
	private final Conditions conditions;
	private final ConditionTexts texts;

	@Inject
	public SpySubjects(@NotNull Conditions conditions, @NotNull ConditionTexts texts, @NotNull EventManager eventManager) {
		this.conditions = conditions;
		this.texts = texts;

		eventManager.register(this);
	}

	synchronized void add(@NotNull SpySubject subject) {
		BoundSubject before = subjects.put(subject.id(), BoundSubject.bind(conditions, texts, subject));
		if (before != null) before.close();
	}

	synchronized void remove(@NotNull String id) {
		BoundSubject before = subjects.remove(id);
		if (before != null) before.close();
	}

	@NotNull Optional<BoundSubject> find(@NotNull String id) {
		return Optional.ofNullable(subjects.get(id.toLowerCase(Locale.ROOT)));
	}

	@NotNull Collection<BoundSubject> all() {
		return List.copyOf(subjects.values());
	}

	@SocialisticEvent
	public void onReloaded(PluginReloadedEvent event) {
		for (BoundSubject bound : all()) {
			try {
				add(bound.getSubject());
			} catch (ConditionException exception) {
				Logger.severe("Keeping who may spy on %s as it was: %s", bound.getSubject().id(), exception.getMessage());
			}
		}
	}
}
