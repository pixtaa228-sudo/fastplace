package ru.fastplace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class FastPlaceConfig {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fastplace.properties");

	public static boolean enabled = false;
	public static int speed = 2;

	public static void load() {
		if (!Files.exists(FILE)) return;
		try (var in = Files.newInputStream(FILE)) {
			Properties p = new Properties();
			p.load(in);
			enabled = Boolean.parseBoolean(p.getProperty("enabled", "false"));
			speed = Math.clamp(Integer.parseInt(p.getProperty("speed", "2")), 0, 4);
		} catch (IOException | NumberFormatException e) {
			System.err.println("[fastplace] config error: " + e);
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("enabled", String.valueOf(enabled));
		p.setProperty("speed", String.valueOf(speed));
		try (var out = Files.newOutputStream(FILE)) {
			p.store(out, null);
		} catch (IOException e) {
			System.err.println("[fastplace] config error: " + e);
		}
	}
}
