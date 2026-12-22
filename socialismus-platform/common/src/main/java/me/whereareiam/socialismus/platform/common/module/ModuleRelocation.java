package me.whereareiam.socialismus.platform.common.module;

import me.whereareiam.chassis.ExtensionTransformer;
import me.whereareiam.chassis.model.ExtensionDescriptor;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Rewrites the names a module's jar gives to libraries to those the platform has them under. A module is one jar for
 * every platform, while a platform may relocate a library the others do not, such as Adventure in the BUKKIT jar.
 */
public final class ModuleRelocation implements ExtensionTransformer {
	private final String id;
	private final Map<String, String> packages;

	/**
	 * Creates the transformer.
	 *
	 * @param id       names the rewrite, which modules rewritten before are kept under
	 * @param packages the packages as the module's jar names them, such as {@code net.kyori.adventure}, and their
	 *                 names on the platform
	 */
	public ModuleRelocation(@NotNull String id, @NotNull Map<String, String> packages) {
		this.id = id;
		this.packages = packages.entrySet().stream()
				.collect(Collectors.toUnmodifiableMap(entry -> path(entry.getKey()), entry -> path(entry.getValue())));
	}

	private final Remapper remapper = new Remapper() {
		@Override
		public String map(String internalName) {
			return relocate(internalName);
		}
	};

	@Override
	public @NotNull String getId() {
		return id;
	}

	@Override
	public @NotNull String getVersion() {
		return "1";
	}

	@Override
	public @NotNull Path transform(@NotNull ExtensionDescriptor extension, @NotNull Path input, @NotNull Path output) throws IOException {
		try (ZipInputStream in = new ZipInputStream(Files.newInputStream(input));
			 ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(output))) {
			for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
				byte[] bytes = in.readAllBytes();
				String name = entry.getName();
				if (name.endsWith(".class")) {
					bytes = relocateClass(bytes);
					name = relocate(name);
				} else if (name.startsWith("META-INF/services/")) {
					bytes = relocateDotted(new String(bytes, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
					name = "META-INF/services/" + relocateDotted(name.substring("META-INF/services/".length()));
				}

				out.putNextEntry(new ZipEntry(name));
				out.write(bytes);
				out.closeEntry();
			}
		}

		return output;
	}

	private byte[] relocateClass(byte[] bytes) {
		ClassReader reader = new ClassReader(bytes);
		ClassWriter writer = new ClassWriter(0);
		reader.accept(new ClassRemapper(writer, remapper), 0);
		return writer.toByteArray();
	}

	private String relocate(String path) {
		for (Map.Entry<String, String> relocation : packages.entrySet())
			if (path.startsWith(relocation.getKey()))
				return relocation.getValue() + path.substring(relocation.getKey().length());

		return path;
	}

	private String relocateDotted(String text) {
		for (Map.Entry<String, String> relocation : packages.entrySet())
			text = text.replace(relocation.getKey().replace('/', '.'), relocation.getValue().replace('/', '.'));

		return text;
	}

	private static String path(String name) {
		return name.replace('.', '/') + '/';
	}
}
