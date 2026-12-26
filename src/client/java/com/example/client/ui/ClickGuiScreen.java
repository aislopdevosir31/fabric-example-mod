package com.example.client.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.client.ExampleModClient;
import com.example.client.module.Category;
import com.example.client.module.Module;
import com.example.client.setting.BooleanSetting;
import com.example.client.setting.NumberSetting;
import com.example.client.setting.Setting;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import org.lwjgl.glfw.GLFW;

/**
 * Modern dark-themed draggable ClickGUI opened with Right Shift.
 * Supports dragging category headers, left-clicking modules to toggle,
 * right-clicking modules to expand settings, and middle-clicking to bind keys.
 */
public class ClickGuiScreen extends Screen {
	private static final int PANEL_WIDTH = 138;
	private static final int HEADER_HEIGHT = 20;
	private static final int MODULE_HEIGHT = 17;
	private static final int BOOL_SETTING_HEIGHT = 16;
	private static final int SLIDER_SETTING_HEIGHT = 22;
	private static final int EMPTY_ROW_HEIGHT = 16;

	// Dark modern palette
	private static final int OVERLAY_BG = 0x7A08090F;
	private static final int PANEL_BG = 0xE612131C;
	private static final int HEADER_BG = 0xF5191B28;
	private static final int SETTING_BG = 0xE80E0F17;
	private static final int BORDER_COLOR = 0xFF282B3D;
	private static final int ACCENT = 0xFF6366F1;
	private static final int ACCENT_LIGHT = 0xFF818CF8;
	private static final int MODULE_ACTIVE_BG = 0xAA232645;
	private static final int MODULE_HOVER_BG = 0xAA1F2233;
	private static final int TEXT_PRIMARY = 0xFFF1F5F9;
	private static final int TEXT_SECONDARY = 0xFFCBD5E1;
	private static final int TEXT_MUTED = 0xFF7A8399;
	private static final int SWITCH_OFF_BG = 0xFF2A2E42;
	private static final int SLIDER_TRACK_BG = 0xFF25283B;
	private static final int FOOTER_BG = 0xCC12131C;

	private static final List<CategoryPanel> PANELS = new ArrayList<>();
	private static final Set<Module> EXPANDED_MODULES = new HashSet<>();

	private CategoryPanel draggingPanel;
	private double dragOffsetX;
	private double dragOffsetY;

	private NumberSetting draggingSlider;
	private int draggingSliderX;
	private int draggingSliderWidth;

	private Module bindingModule;
	private Module hoveredModule;

	public ClickGuiScreen() {
		super(Text.literal("FabricClient ClickGUI"));
		ensurePanelsInitialized();
	}

	private static void ensurePanelsInitialized() {
		if (!PANELS.isEmpty()) {
			return;
		}
		int startX = 18;
		int startY = 24;
		int gap = 10;
		Category[] categories = Category.values();
		for (int i = 0; i < categories.length; i++) {
			PANELS.add(new CategoryPanel(categories[i], startX + i * (PANEL_WIDTH + gap), startY));
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, this.width, this.height, OVERLAY_BG);
		hoveredModule = null;

		for (CategoryPanel panel : PANELS) {
			renderPanel(context, panel, mouseX, mouseY);
		}

		renderFooter(context);
	}

	private void renderPanel(DrawContext context, CategoryPanel panel, int mouseX, int mouseY) {
		List<Module> modules = ExampleModClient.getModuleManager().getModulesByCategory(panel.category);
		int x = panel.x;
		int y = panel.y;

		// Calculate full body height so border wraps cleanly around everything
		int bodyHeight = 0;
		if (!panel.collapsed) {
			if (modules.isEmpty()) {
				bodyHeight = EMPTY_ROW_HEIGHT;
			} else {
				for (Module module : modules) {
					bodyHeight += MODULE_HEIGHT;
					if (EXPANDED_MODULES.contains(module)) {
						for (Setting<?> setting : module.getSettings()) {
							bodyHeight += getSettingHeight(setting);
						}
					}
				}
			}
		}

		int totalHeight = HEADER_HEIGHT + bodyHeight;

		// Soft shadow
		context.fill(x + 2, y + 2, x + PANEL_WIDTH + 2, y + totalHeight + 2, 0x44000000);

		// Panel background & border
		context.fill(x, y, x + PANEL_WIDTH, y + totalHeight, PANEL_BG);
		context.fill(x, y, x + PANEL_WIDTH, y + HEADER_HEIGHT, HEADER_BG);
		context.fill(x, y, x + PANEL_WIDTH, y + 2, ACCENT);

		// Category title and module count
		String title = panel.category.getDisplayName();
		String countText = panel.collapsed ? "+" : String.valueOf(modules.size());
		context.drawTextWithShadow(this.textRenderer, title, x + 7, y + 6, TEXT_PRIMARY);
		int countW = this.textRenderer.getWidth(countText);
		context.drawText(this.textRenderer, countText, x + PANEL_WIDTH - countW - 7, y + 6, TEXT_MUTED, false);

		// Divider under header
		if (!panel.collapsed) {
			context.fill(x, y + HEADER_HEIGHT - 1, x + PANEL_WIDTH, y + HEADER_HEIGHT, BORDER_COLOR);
		}

		int cursorY = y + HEADER_HEIGHT;
		if (!panel.collapsed) {
			if (modules.isEmpty()) {
				context.drawText(this.textRenderer, "No modules", x + 8, cursorY + 4, TEXT_MUTED, false);
			} else {
				for (Module module : modules) {
					cursorY = renderModuleRow(context, module, x, cursorY, mouseX, mouseY);
				}
			}
		}

		context.drawBorder(x, y, PANEL_WIDTH, totalHeight, BORDER_COLOR);
	}

	private int renderModuleRow(DrawContext context, Module module, int x, int y, int mouseX, int mouseY) {
		boolean hovered = isInside(mouseX, mouseY, x, y, PANEL_WIDTH, MODULE_HEIGHT);
		if (hovered) {
			hoveredModule = module;
		}

		if (module.isEnabled()) {
			context.fill(x + 1, y, x + PANEL_WIDTH - 1, y + MODULE_HEIGHT, MODULE_ACTIVE_BG);
			context.fill(x + 1, y, x + 3, y + MODULE_HEIGHT, ACCENT);
		} else if (hovered) {
			context.fill(x + 1, y, x + PANEL_WIDTH - 1, y + MODULE_HEIGHT, MODULE_HOVER_BG);
		}

		String label = (bindingModule == module) ? "Binding..." : module.getName();
		int textColor = (bindingModule == module) ? ACCENT_LIGHT : (module.isEnabled() ? TEXT_PRIMARY : TEXT_SECONDARY);
		context.drawTextWithShadow(this.textRenderer, label, x + 8, y + 5, textColor);

		if (!module.getSettings().isEmpty()) {
			boolean expanded = EXPANDED_MODULES.contains(module);
			String arrow = expanded ? "-" : "+";
			int arrowW = this.textRenderer.getWidth(arrow);
			context.drawText(this.textRenderer, arrow, x + PANEL_WIDTH - arrowW - 7, y + 5, TEXT_MUTED, false);
		} else if (module.getKeyCode() != GLFW.GLFW_KEY_UNKNOWN) {
			String bind = module.getKeyName();
			int bindW = this.textRenderer.getWidth(bind);
			context.drawText(this.textRenderer, bind, x + PANEL_WIDTH - bindW - 7, y + 5, TEXT_MUTED, false);
		}

		y += MODULE_HEIGHT;

		if (EXPANDED_MODULES.contains(module) && !module.getSettings().isEmpty()) {
			for (Setting<?> setting : module.getSettings()) {
				if (setting instanceof BooleanSetting boolSetting) {
					y = renderBooleanSetting(context, boolSetting, x, y, mouseX, mouseY);
				} else if (setting instanceof NumberSetting numSetting) {
					y = renderSliderSetting(context, numSetting, x, y, mouseX, mouseY);
				}
			}
			context.fill(x + 1, y - 1, x + PANEL_WIDTH - 1, y, BORDER_COLOR);
		}

		return y;
	}

	private int renderBooleanSetting(DrawContext context, BooleanSetting setting, int x, int y, int mouseX, int mouseY) {
		boolean hovered = isInside(mouseX, mouseY, x, y, PANEL_WIDTH, BOOL_SETTING_HEIGHT);
		context.fill(x + 1, y, x + PANEL_WIDTH - 1, y + BOOL_SETTING_HEIGHT, hovered ? MODULE_HOVER_BG : SETTING_BG);
		context.fill(x + 5, y, x + 6, y + BOOL_SETTING_HEIGHT, BORDER_COLOR);

		context.drawText(this.textRenderer, setting.getName(), x + 10, y + 4, setting.isEnabled() ? TEXT_PRIMARY : TEXT_MUTED, false);

		// Toggle pill switch
		int switchW = 20;
		int switchH = 9;
		int sx = x + PANEL_WIDTH - switchW - 7;
		int sy = y + 3;
		context.fill(sx, sy, sx + switchW, sy + switchH, setting.isEnabled() ? ACCENT : SWITCH_OFF_BG);
		int knobX = setting.isEnabled() ? sx + switchW - 8 : sx + 1;
		context.fill(knobX, sy + 1, knobX + 7, sy + switchH - 1, setting.isEnabled() ? TEXT_PRIMARY : TEXT_MUTED);

		return y + BOOL_SETTING_HEIGHT;
	}

	private int renderSliderSetting(DrawContext context, NumberSetting setting, int x, int y, int mouseX, int mouseY) {
		boolean hovered = isInside(mouseX, mouseY, x, y, PANEL_WIDTH, SLIDER_SETTING_HEIGHT);
		context.fill(x + 1, y, x + PANEL_WIDTH - 1, y + SLIDER_SETTING_HEIGHT, hovered ? MODULE_HOVER_BG : SETTING_BG);
		context.fill(x + 5, y, x + 6, y + SLIDER_SETTING_HEIGHT, BORDER_COLOR);

		String valueText = setting.getFormattedValue();
		context.drawText(this.textRenderer, setting.getName(), x + 10, y + 3, TEXT_SECONDARY, false);
		int valW = this.textRenderer.getWidth(valueText);
		context.drawText(this.textRenderer, valueText, x + PANEL_WIDTH - valW - 7, y + 3, ACCENT_LIGHT, false);

		// Slider track
		int trackX = x + 10;
		int trackY = y + 14;
		int trackW = PANEL_WIDTH - 17;
		int trackH = 4;

		context.fill(trackX, trackY, trackX + trackW, trackY + trackH, SLIDER_TRACK_BG);
		int filledW = (int) Math.round(trackW * setting.getPercentage());
		if (filledW > 0) {
			context.fill(trackX, trackY, trackX + filledW, trackY + trackH, ACCENT);
		}
		int knobX = Math.max(trackX, Math.min(trackX + trackW - 4, trackX + filledW - 2));
		context.fill(knobX, trackY - 1, knobX + 4, trackY + trackH + 1, TEXT_PRIMARY);

		return y + SLIDER_SETTING_HEIGHT;
	}

	private void renderFooter(DrawContext context) {
		String info;
		if (bindingModule != null) {
			info = "Press a key for " + bindingModule.getName() + " (ESC / BACKSPACE to clear)";
		} else if (hoveredModule != null) {
			info = hoveredModule.getName() + " [" + hoveredModule.getKeyName() + "] - " + hoveredModule.getDescription();
		} else {
			info = "LMB: Toggle  |  RMB: Settings / Collapse  |  MMB: Keybind  |  Drag Header to Move";
		}
		int textW = this.textRenderer.getWidth(info);
		int barW = textW + 16;
		int barH = 16;
		int bx = (this.width - barW) / 2;
		int by = this.height - barH - 8;

		context.fill(bx, by, bx + barW, by + barH, FOOTER_BG);
		context.drawBorder(bx, by, barW, barH, BORDER_COLOR);
		context.drawText(this.textRenderer, info, bx + 8, by + 4, TEXT_SECONDARY, false);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		// Iterate in reverse so top-rendered panels capture clicks first
		for (int i = PANELS.size() - 1; i >= 0; i--) {
			CategoryPanel panel = PANELS.get(i);
			int x = panel.x;
			int y = panel.y;

			// Header interaction
			if (isInside(mouseX, mouseY, x, y, PANEL_WIDTH, HEADER_HEIGHT)) {
				if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
					draggingPanel = panel;
					dragOffsetX = mouseX - panel.x;
					dragOffsetY = mouseY - panel.y;
					// Bring clicked panel to front
					PANELS.remove(i);
					PANELS.add(panel);
					return true;
				} else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
					panel.collapsed = !panel.collapsed;
					return true;
				}
			}

			if (panel.collapsed) {
				continue;
			}

			int cursorY = y + HEADER_HEIGHT;
			List<Module> modules = ExampleModClient.getModuleManager().getModulesByCategory(panel.category);
			for (Module module : modules) {
				if (isInside(mouseX, mouseY, x, cursorY, PANEL_WIDTH, MODULE_HEIGHT)) {
					if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
						bindingModule = null;
						module.toggle();
						return true;
					} else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
						if (!module.getSettings().isEmpty()) {
							if (!EXPANDED_MODULES.add(module)) {
								EXPANDED_MODULES.remove(module);
							}
						}
						return true;
					} else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
						bindingModule = (bindingModule == module) ? null : module;
						return true;
					}
				}
				cursorY += MODULE_HEIGHT;

				if (EXPANDED_MODULES.contains(module)) {
					for (Setting<?> setting : module.getSettings()) {
						int sh = getSettingHeight(setting);
						if (isInside(mouseX, mouseY, x, cursorY, PANEL_WIDTH, sh) && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
							if (setting instanceof BooleanSetting boolSetting) {
								boolSetting.toggle();
								return true;
							} else if (setting instanceof NumberSetting numSetting) {
								int trackX = x + 10;
								int trackW = PANEL_WIDTH - 17;
								draggingSlider = numSetting;
								draggingSliderX = trackX;
								draggingSliderWidth = trackW;
								updateSlider(mouseX);
								return true;
							}
						}
						cursorY += sh;
					}
				}
			}
		}

		bindingModule = null;
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if (draggingSlider != null) {
			updateSlider(mouseX);
			return true;
		}
		if (draggingPanel != null) {
			int newX = (int) Math.round(mouseX - dragOffsetX);
			int newY = (int) Math.round(mouseY - dragOffsetY);
			draggingPanel.x = Math.max(0, Math.min(this.width - PANEL_WIDTH, newX));
			draggingPanel.y = Math.max(0, Math.min(this.height - HEADER_HEIGHT, newY));
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		draggingPanel = null;
		draggingSlider = null;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (bindingModule != null) {
			if (keyCode == GLFW.GLFW_KEY_ESCAPE
					|| keyCode == GLFW.GLFW_KEY_DELETE
					|| keyCode == GLFW.GLFW_KEY_BACKSPACE) {
				bindingModule.setKeyCode(GLFW.GLFW_KEY_UNKNOWN);
			} else {
				bindingModule.setKeyCode(keyCode);
			}
			bindingModule = null;
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
			this.close();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	private void updateSlider(double mouseX) {
		if (draggingSlider == null || draggingSliderWidth <= 0) {
			return;
		}
		double pct = (mouseX - draggingSliderX) / draggingSliderWidth;
		draggingSlider.setFromPercentage(pct);
	}

	private int getSettingHeight(Setting<?> setting) {
		if (setting instanceof NumberSetting) {
			return SLIDER_SETTING_HEIGHT;
		}
		return BOOL_SETTING_HEIGHT;
	}

	private boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
	}

	private static final class CategoryPanel {
		final Category category;
		int x;
		int y;
		boolean collapsed;

		CategoryPanel(Category category, int x, int y) {
			this.category = category;
			this.x = x;
			this.y = y;
		}
	}
}
