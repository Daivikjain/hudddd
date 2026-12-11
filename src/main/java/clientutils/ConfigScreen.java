package clientutils;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** The one and only settings screen, opened from Mod Menu. */
public final class ConfigScreen extends Screen {
    private static final int W = 150, H = 20, GAP = 10, ROW = 24, HEADER = 16;

    private final Screen parent;
    private int leftX, rightX, top;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("clientutils.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.get();
        leftX = this.width / 2 - W - GAP / 2;
        rightX = this.width / 2 + GAP / 2;
        top = 44;

        // Left column: gamma, free look
        int y = top + HEADER;
        addRenderableWidget(toggle(leftX, y, "clientutils.gamma.enabled", () -> c.gammaEnabled, v -> c.gammaEnabled = v));
        y += ROW;
        addRenderableWidget(new FloatSlider(leftX, y, "clientutils.gamma.level", Config.GAMMA_MIN, Config.GAMMA_MAX, c.gammaLevel, v -> c.gammaLevel = v));
        y += ROW + HEADER + 4;
        addRenderableWidget(toggle(leftX, y, "clientutils.freelook.toggle", () -> c.freelookToggle, v -> c.freelookToggle = v,
                "clientutils.freelook.mode.toggle", "clientutils.freelook.mode.hold"));
        y += ROW;
        addRenderableWidget(toggle(leftX, y, "clientutils.freelook.third", () -> c.freelookThirdPerson, v -> c.freelookThirdPerson = v));

        // Right column: zoom, general
        y = top + HEADER;
        addRenderableWidget(new FloatSlider(rightX, y, "clientutils.zoom.factor", Config.ZOOM_MIN, Config.ZOOM_MAX, c.zoomFactor, v -> c.zoomFactor = v));
        y += ROW;
        addRenderableWidget(toggle(rightX, y, "clientutils.zoom.smooth", () -> c.zoomSmooth, v -> c.zoomSmooth = v));
        y += ROW;
        addRenderableWidget(toggle(rightX, y, "clientutils.zoom.scroll", () -> c.zoomScroll, v -> c.zoomScroll = v));
        y += ROW;
        addRenderableWidget(toggle(rightX, y, "clientutils.zoom.slow", () -> c.zoomSlowMouse, v -> c.zoomSlowMouse = v));
        y += ROW + HEADER + 4;
        addRenderableWidget(toggle(rightX, y, "clientutils.messages", () -> c.messages, v -> c.messages = v));

        addRenderableWidget(Button.builder(Component.translatable("clientutils.done"), b -> onClose())
                .bounds(this.width / 2 - 100, this.height - 32, 200, H).build());
    }

    private static Button toggle(int x, int y, String key, BooleanSupplier get, Consumer<Boolean> set) {
        return toggle(x, y, key, get, set, "clientutils.on", "clientutils.off");
    }

    private static Button toggle(int x, int y, String key, BooleanSupplier get, Consumer<Boolean> set, String onKey, String offKey) {
        return Button.builder(label(key, get.getAsBoolean() ? onKey : offKey), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(key, get.getAsBoolean() ? onKey : offKey));
        }).bounds(x, y, W, H).build();
    }

    private static Component label(String key, String valueKey) {
        return Component.translatable(key).append(": ").append(Component.translatable(valueKey));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
        g.drawString(this.font, Component.translatable("clientutils.gamma.title"), leftX, top + 3, 0xFFA0A0A0);
        g.drawString(this.font, Component.translatable("clientutils.freelook.title"), leftX, top + HEADER + ROW * 2 + 7, 0xFFA0A0A0);
        g.drawString(this.font, Component.translatable("clientutils.zoom.title"), rightX, top + 3, 0xFFA0A0A0);
        g.drawString(this.font, Component.translatable("clientutils.general.title"), rightX, top + HEADER + ROW * 4 + 7, 0xFFA0A0A0);
    }

    @Override
    public void onClose() {
        Config.save();
        if (this.minecraft != null) this.minecraft.setScreen(parent);
    }

    private static final class FloatSlider extends AbstractSliderButton {
        private final String key;
        private final float min, max;
        private final Consumer<Float> setter;

        FloatSlider(int x, int y, String key, float min, float max, float current, Consumer<Float> setter) {
            super(x, y, W, H, Component.empty(), (current - min) / (max - min));
            this.key = key;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        private float real() {
            return (float) (min + (max - min) * this.value);
        }

        @Override
        protected void updateMessage() {
            if (key == null) return;
            setMessage(Component.translatable(key).append(": " + String.format("%.1f", real())));
        }

        @Override
        protected void applyValue() {
            setter.accept(real());
        }
    }
}
