package ru.fastplace;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import ru.fastplace.mixin.MinecraftAccessor;

public class FastPlaceClient implements ClientModInitializer {
	// Интервал между блоками в тиках (20 тиков = 1 секунда) для скоростей 0..4
	private static final double[] INTERVALS = {1.0, 1.5, 2.0, 3.0, 4.0};

	private KeyMapping menuKey;
	private KeyMapping toggleKey;
	private double progress;

	@Override
	public void onInitializeClient() {
		FastPlaceConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("fastplace", "main"));
		menuKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.fastplace.menu", InputConstants.KEY_O, category));
		toggleKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.fastplace.toggle", InputConstants.KEY_V, category));

		ClientTickEvents.START_CLIENT_TICK.register(this::tick);
	}

	private void tick(Minecraft client) {
		while (toggleKey.consumeClick()) {
			FastPlaceConfig.enabled = !FastPlaceConfig.enabled;
			FastPlaceConfig.save();
			if (client.player != null) {
				client.player.sendOverlayMessage(Component.translatable(
						FastPlaceConfig.enabled ? "message.fastplace.on" : "message.fastplace.off",
						FastPlaceConfig.speed));
			}
		}

		while (menuKey.consumeClick()) {
			if (client.gui.screen() == null) {
				client.gui.setScreen(new SpeedScreen());
			}
		}

		// Мод только меняет паузу между обычными нажатиями ПКМ и только для блоков
		if (!FastPlaceConfig.enabled || client.player == null || client.gui.screen() != null
				|| !client.options.keyUse.isDown()
				|| !(client.player.getMainHandItem().getItem() instanceof BlockItem
				|| client.player.getOffhandItem().getItem() instanceof BlockItem)) {
			progress = 0;
			return;
		}

		double interval = INTERVALS[FastPlaceConfig.speed];
		progress += 1;
		boolean place = progress >= interval;
		if (place) {
			progress -= interval;
		}
		// Дальше игра сама уменьшит задержку на 1 и поставит блок, если получился 0
		((MinecraftAccessor) client).fastplace$setRightClickDelay(place ? 0 : 2);
	}
}
