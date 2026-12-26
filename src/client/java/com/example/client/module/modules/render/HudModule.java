package com.example.client.module.modules.render;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.example.client.ExampleModClient;
import com.example.client.event.events.Render2DEvent;
import com.example.client.module.Category;
import com.example.client.module.Module;
import com.example.client.setting.BooleanSetting;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.World;

/**
 * Renders the client watermark, FPS counter, coordinates, and active modules ArrayList.
 */
public class HudModule extends Module {
	private static final int BG_COLOR = 0xB812121A;
	private static final int ACCENT_COLOR = 0xFF6366F1;
	private static final int ACCENT_SECONDARY = 0xFF818CF8;
	private static final int TEXT_PRIMARY = 0xFFF1F5F9;
	private static final int TEXT_MUTED = 0xFF94A3B8;

	private final BooleanSetting watermark = addSetting(
			new BooleanSetting("Watermark", "Show the client title badge.", true)
	);
	private final BooleanSetting arrayList = addSetting(
			new BooleanSetting("ArrayList", "Show enabled modules in the top-right corner.", true)
	);
	private final BooleanSetting showFps = addSetting(
			new BooleanSetting("FPS", "Show current frames per second.", true)
	);
	private final BooleanSetting showCoords = addSetting(
			new BooleanSetting("Coordinates", "Show player XYZ coordinates.", true)
	);
	private final BooleanSetting netherCoords = addSetting(
			new BooleanSetting("Nether Coords", "Show converted Overworld/Nether coordinates.", true)
	);

	public HudModule() {
		super("HUD", "Displays active modules, FPS, and coordinates on screen.", Category.RENDER);
		setEnabled(true);
	}

	@Override
	protected void onEnable() {
		listen(Render2DEvent.class, this::onRender2D);
	}

	private void onRender2D(Render2DEvent event) {
		if (mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) {
			return;
		}
		DrawContext context = event.getContext();
		renderTopLeft(context);
		if (arrayList.isEnabled()) {
			renderArrayList(context);
		}
	}

	private void renderTopLeft(DrawContext context) {
		int x = 6;
		int y = 6;

		if (watermark.isEnabled()) {
			String brand = "FabricClient";
			String ver = " 1.21.4";
			int width = mc.textRenderer.getWidth(brand + ver) + 12;
			int height = 16;

			context.fill(x, y, x + width, y + height, BG_COLOR);
			context.fill(x, y, x + 2, y + height, ACCENT_COLOR);
			context.drawTextWithShadow(mc.textRenderer, brand, x + 6, y + 4, TEXT_PRIMARY);
			context.drawTextWithShadow(mc.textRenderer, ver, x + 6 + mc.textRenderer.getWidth(brand), y + 4, ACCENT_SECONDARY);
			y += height + 4;
		}

		if (showFps.isEnabled()) {
			String label = "FPS ";
			String val = String.valueOf(mc.getCurrentFps());
			drawInfoBadge(context, x, y, label, val);
			y += 14;
		}

		if (showCoords.isEnabled() && mc.player != null && mc.world != null) {
			double px = mc.player.getX();
			double py = mc.player.getY();
			double pz = mc.player.getZ();
			String coords = String.format(Locale.ROOT, "%.1f, %.1f, %.1f", px, py, pz);
			drawInfoBadge(context, x, y, "XYZ ", coords);
			y += 14;

			if (netherCoords.isEnabled()) {
				if (mc.world.getRegistryKey() == World.OVERWORLD) {
					String nether = String.format(Locale.ROOT, "%.1f, %.1f", px / 8.0, pz / 8.0);
					drawInfoBadge(context, x, y, "Nether ", nether);
				} else if (mc.world.getRegistryKey() == World.NETHER) {
					String overworld = String.format(Locale.ROOT, "%.1f, %.1f", px * 8.0, pz * 8.0);
					drawInfoBadge(context, x, y, "Overworld ", overworld);
				}
			}
		}
	}

	private void drawInfoBadge(DrawContext context, int x, int y, String label, String value) {
		int width = mc.textRenderer.getWidth(label + value) + 10;
		int height = 12;
		context.fill(x, y, x + width, y + height, BG_COLOR);
		context.fill(x, y, x + 2, y + height, ACCENT_COLOR);
		context.drawTextWithShadow(mc.textRenderer, label, x + 5, y + 2, TEXT_MUTED);
		context.drawTextWithShadow(mc.textRenderer, value, x + 5 + mc.textRenderer.getWidth(label), y + 2, TEXT_PRIMARY);
	}

	private void renderArrayList(DrawContext context) {
		List<Module> enabled = ExampleModClient.getModuleManager().getEnabledModules();
		if (enabled.isEmpty()) {
			return;
		}

		enabled.sort(Comparator.comparingInt(this::getDisplayWidth).reversed());

		int screenWidth = context.getScaledWindowWidth();
		int y = 6;
		int rowHeight = 13;

		for (int i = 0; i < enabled.size(); i++) {
			Module module = enabled.get(i);
			String name = module.getName();
			String suffix = module.getSuffix();
			int textWidth = getDisplayWidth(module);
			int boxWidth = textWidth + 10;
			int x = screenWidth - boxWidth - 6;

			int accent = blendAccent(i, enabled.size());
			context.fill(x, y, x + boxWidth, y + rowHeight, BG_COLOR);
			context.fill(x + boxWidth - 2, y, x + boxWidth, y + rowHeight, accent);

			context.drawTextWithShadow(mc.textRenderer, name, x + 4, y + 3, TEXT_PRIMARY);
			if (suffix != null && !suffix.isEmpty()) {
				context.drawTextWithShadow(
						mc.textRenderer,
						" " + suffix,
						x + 4 + mc.textRenderer.getWidth(name),
						y + 3,
						TEXT_MUTED
				);
			}
			y += rowHeight;
		}
	}

	private int getDisplayWidth(Module module) {
		String suffix = module.getSuffix();
		if (suffix == null || suffix.isEmpty()) {
			return mc.textRenderer.getWidth(module.getName());
		}
		return mc.textRenderer.getWidth(module.getName() + " " + suffix);
	}

	private int blendAccent(int index, int total) {
		if (total <= 1) {
			return ACCENT_COLOR;
		}
		float t = (float) index / (float) (total - 1);
		int r = (int) (99 + (139 - 99) * t);
		int g = (int) (102 + (92 - 102) * t);
		int b = (int) (241 + (246 - 241) * t);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}
}
