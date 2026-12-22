package me.whereareiam.socialismus.common.condition;

import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.SettingsReader;
import me.whereareiam.conditia.model.Node;
import me.whereareiam.socialismus.common.condition.type.PermissionCondition;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Reads the settings of every condition, whichever file or module it stands in, and notes the permissions they name.
 */
@RequiredArgsConstructor
final class PermissionNotingReader implements SettingsReader {
	private final SettingsReader reader;
	private final NamedPermissions permissions;

	@Override
	public <S> @NotNull S read(@NotNull Class<S> settings, @NotNull Node value, @NotNull Optional<String> main) {
		S read = reader.read(settings, value, main);
		if (read instanceof PermissionCondition.Settings named) permissions.add(named.permissions());

		return read;
	}
}
