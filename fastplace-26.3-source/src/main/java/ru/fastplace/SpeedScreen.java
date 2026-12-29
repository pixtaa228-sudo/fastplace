package ru.fastplace;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SpeedScreen extends Screen {
	public SpeedScreen() {
		super(Component.translatable("screen.fastplace.title"));
	}

	@Override
	protected void init() {
		int x = width / 2 - 100;
		int y = height / 2 - 70;
		addRenderableWidget(new StringWidget(x, y - 20, 200, 12, title, font));

		for (int level = 4; level >= 0; level--) {
			final int value = level;
			Component label = Component.translatable("screen.fastplace.speed." + level);
			if (level == FastPlaceConfig.speed) {
				label = Component.literal("> ").append(label).append(" <");
			}
			addRenderableWidget(Button.builder(label, button -> {
				FastPlaceConfig.speed = value;
				FastPlaceConfig.save();
				rebuildWidgets();
			}).bounds(x, y + (4 - level) * 24, 200, 20).build());
		}

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
				.bounds(x, y + 128, 200, 20).build());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
