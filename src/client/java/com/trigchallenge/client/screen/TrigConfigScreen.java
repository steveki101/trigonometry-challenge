package com.trigchallenge.client.screen;

import com.trigchallenge.network.SyncTrigConfigPayload;
import com.trigchallenge.network.UpdateTrigConfigPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TrigConfigScreen extends Screen {
    private final SyncTrigConfigPayload data;
    private final Screen parent;

    private boolean personalEnabled;
    private boolean bypassTotem;
    private boolean enableInCreative;
    private boolean enabledByDefault;
    private boolean hardcoreMode;

    private EditBox minIntervalBox;
    private EditBox maxIntervalBox;
    private EditBox minAnswerBox;
    private EditBox maxAnswerBox;
    private EditBox toleranceBox;
    private EditBox maxPiBox;

    private int labelIntervalY;
    private int labelAnswerY;
    private int labelToleranceY;

    public TrigConfigScreen(SyncTrigConfigPayload data, Screen parent) {
        super(Component.translatable("screen.trigchallenge.config.title"));
        this.data = data;
        this.parent = parent;
        this.personalEnabled = data.personalEnabled();
        this.bypassTotem = data.bypassTotem();
        this.enableInCreative = data.enableInCreative();
        this.enabledByDefault = data.enabledByDefault();
        this.hardcoreMode = data.hardcoreMode();
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 24;
        boolean canEdit = data.canEditServerConfig();

        // Личный переключатель (доступен всегда)
        this.addRenderableWidget(CycleButton.onOffBuilder(personalEnabled)
                .create(cx - 100, y, 200, 18,
                        Component.translatable("screen.trigchallenge.config.personal_toggle"),
                        (btn, val) -> personalEnabled = val));
        y += 22;

        // Выбор режима: Обычный / Хардкор
        CycleButton<Boolean> modeBtn = CycleButton.<Boolean>builder(
                        val -> val ? Component.literal("§cХардкор") : Component.literal("§aОбычный"),
                        hardcoreMode
                )
                .withValues(false, true)
                .create(cx - 100, y, 200, 18, Component.literal("Режим"),
                        (btn, val) -> hardcoreMode = val);
        modeBtn.active = canEdit;
        this.addRenderableWidget(modeBtn);
        y += 22;

        // Интервал (мин): от / до
        labelIntervalY = y;
        y += 10;
        minIntervalBox = addNumberField(cx - 100, y, 95, String.valueOf(data.minIntervalMinutes()), canEdit);
        maxIntervalBox = addNumberField(cx + 5, y, 95, String.valueOf(data.maxIntervalMinutes()), canEdit);
        y += 20;

        // Таймер (сек): от / до
        labelAnswerY = y;
        y += 10;
        minAnswerBox = addNumberField(cx - 100, y, 95, String.valueOf(data.minAnswerSeconds()), canEdit);
        maxAnswerBox = addNumberField(cx + 5, y, 95, String.valueOf(data.maxAnswerSeconds()), canEdit);
        y += 20;

        // Погрешность (°) / Макс π
        labelToleranceY = y;
        y += 10;
        toleranceBox = addNumberField(cx - 100, y, 95, String.valueOf(data.toleranceDegrees()), canEdit);
        maxPiBox = addNumberField(cx + 5, y, 95, String.valueOf(data.maxAnglePiMultiplier()), canEdit);
        y += 22;

        // Серверные флаги
        CycleButton<Boolean> totemBtn = CycleButton.onOffBuilder(bypassTotem)
                .create(cx - 100, y, 200, 18, Component.literal("Игнорировать тотем"),
                        (btn, val) -> bypassTotem = val);
        totemBtn.active = canEdit;
        this.addRenderableWidget(totemBtn);
        y += 21;

        CycleButton<Boolean> creativeBtn = CycleButton.onOffBuilder(enableInCreative)
                .create(cx - 100, y, 200, 18, Component.literal("Работать в креативе"),
                        (btn, val) -> enableInCreative = val);
        creativeBtn.active = canEdit;
        this.addRenderableWidget(creativeBtn);
        y += 21;

        CycleButton<Boolean> defaultBtn = CycleButton.onOffBuilder(enabledByDefault)
                .create(cx - 100, y, 200, 18, Component.literal("Включено по умолчанию"),
                        (btn, val) -> enabledByDefault = val);
        defaultBtn.active = canEdit;
        this.addRenderableWidget(defaultBtn);
        y += 24;

        // Кнопки Сохранить / Отмена
        this.addRenderableWidget(Button.builder(Component.translatable("screen.trigchallenge.config.save"), btn -> saveAndClose())
                .bounds(cx - 100, y, 95, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Отмена"), btn -> this.onClose())
                .bounds(cx + 5, y, 95, 20).build());
    }

    private EditBox addNumberField(int x, int y, int width, String initial, boolean editable) {
        EditBox box = new EditBox(this.font, x, y, width, 16, Component.empty());
        box.setValue(initial);
        box.setEditable(editable);
        box.active = editable;
        this.addRenderableWidget(box);
        return box;
    }

    private void saveAndClose() {
        ClientPlayNetworking.send(new UpdateTrigConfigPayload(
                personalEnabled,
                data.canEditServerConfig(),
                parseInt(minIntervalBox.getValue(), data.minIntervalMinutes()),
                parseInt(maxIntervalBox.getValue(), data.maxIntervalMinutes()),
                parseInt(minAnswerBox.getValue(), data.minAnswerSeconds()),
                parseInt(maxAnswerBox.getValue(), data.maxAnswerSeconds()),
                parseDouble(toleranceBox.getValue(), data.toleranceDegrees()),
                parseInt(maxPiBox.getValue(), data.maxAnglePiMultiplier()),
                bypassTotem,
                enableInCreative,
                enabledByDefault,
                hardcoreMode
        ));
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;

        g.centeredText(this.font, this.title, cx, 10, 0xFFFFFFFF);

        g.text(this.font, "Интервал (мин): от / до", cx - 100, labelIntervalY, 0xFFE0E0E0);
        g.text(this.font, "Таймер (сек): от / до", cx - 100, labelAnswerY, 0xFFE0E0E0);
        g.text(this.font, "Погрешность (°) / Макс π", cx - 100, labelToleranceY, 0xFFE0E0E0);
    }

    private int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private double parseDouble(String value, double fallback) {
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
