package me.whereareiam.socialismus.module.roomster.common.condition;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Part;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static me.whereareiam.socialismus.model.condition.ConditionParts.RECIPIENT;
import static me.whereareiam.socialismus.model.condition.ConditionParts.SENDER;

/**
 * One generation of the bound lists of Roomster's settings.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class RoomsterPlaces implements AutoCloseable {
	private final Place privateRooms;
	private final Place publicRooms;
	private final Place invites;
	private final Place manage;
	private final List<BoundLimit> limits;
	private final List<Place> bound;

	static RoomsterPlaces bind(Conditions conditions, ConditionTexts texts, RoomsterSettings settings) {
		Binding binding = new Binding(conditions, texts, new ArrayList<>());
		try {
			List<BoundLimit> limits = new ArrayList<>();
			for (int index = 0; index < settings.getLimits().size(); index++) {
				RoomsterSettings.Limit limit = settings.getLimits().get(index);
				limits.add(new BoundLimit(limit, binding.open("limits[" + index + "].requires", limit.getRequires(), SENDER)));
			}

			return new RoomsterPlaces(
					binding.open("creation.privateRooms", settings.getCreation().getPrivateRooms(), SENDER),
					binding.open("creation.publicRooms", settings.getCreation().getPublicRooms(), SENDER),
					binding.open("invites.reaches", settings.getInvites().getReaches(), RECIPIENT, SENDER),
					binding.open("manage", settings.getManage(), SENDER),
					List.copyOf(limits),
					List.copyOf(binding.bound())
			);
		} catch (RuntimeException failure) {
			binding.bound().forEach(Place::close);
			throw failure;
		}
	}

	@Override
	public void close() {
		bound.forEach(Place::close);
	}

	record BoundLimit(RoomsterSettings.Limit limit, Place place) {
	}

	private record Binding(Conditions conditions, ConditionTexts texts, List<Place> bound) {
		Place open(String path, @Nullable Requirements requires, Part<?>... parts) {
			Place place = conditions.place(path, requires == null ? Requirements.none() : requires, parts);
			bound.add(texts.checked(place));

			return place;
		}
	}
}
