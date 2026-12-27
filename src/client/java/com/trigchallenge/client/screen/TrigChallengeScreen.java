package com.trigchallenge.client.screen;

import com.trigchallenge.network.SubmitTrigAnswerPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public class TrigChallengeScreen extends Screen {
    private static final int PANEL_WIDTH = 240;
    private static final int PANEL_HEIGHT = 185;
    private static final int CIRCLE_RADIUS = 56;
    private static final double TWO_PI = Math.PI * 2.0;

    private final String angleLabel;
    private int remainingTicks;
    private boolean submitted = false;

    private int panelLeft;
    private int panelTop;
    private int centerX;
    private int centerY;

    public TrigChallengeScreen(String angleLabel, int durationTicks) {
        super(Component.translatable("screen.trigchallenge.title"));
        this.angleLabel = angleLabel;
        this.remainingTicks = durationTicks;
    }

    @Override
    protected void init() {
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;
        this.centerX = this.panelLeft + PANEL_WIDTH / 2;
        this.centerY = this.panelTop + PANEL_HEIGHT / 2 + 12;

        // Невидимый виджет поверх области окружности, чтобы клик гарантированно перехватывался
        int circleSize = CIRCLE_RADIUS * 2 + 24;
        this.addRenderableWidget(new AbstractWidget(
                centerX - circleSize / 2,
                centerY - circleSize / 2,
                circleSize,
                circleSize,
                Component.empty()
        ) {
            @Override
            protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
                // Круг и луч уже рисуются в extractRenderState самого экрана
            }

            @Override
            public void onClick(MouseButtonEvent event, boolean doubled) {
                submitAngleAt(event.x(), event.y());
            }

            @Override
            protected void updateWidgetNarration(NarrationElementOutput output) {
            }
        });
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void tick() {
        if (submitted) {
            return;
        }

        // Тиканье на последних 3 секундах (3..2..1) с нарастающим тоном
        if (remainingTicks == 60) {
            playTickSound(1.0f);
        } else if (remainingTicks == 40) {
            playTickSound(1.25f);
        } else if (remainingTicks == 20) {
            playTickSound(1.5f);
        }

        remainingTicks--;
        if (remainingTicks <= 0) {
            this.onClose();
        }
    }

    private void playTickSound(float pitch) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), pitch, 1.0f)
        );
    }

    private void submitAngleAt(double mouseX, double mouseY) {
        if (submitted) {
            return;
        }

        double dx = mouseX - centerX;
        double dy = centerY - mouseY; // Инвертируем Y для стандартной математической системы координат

        // Игнорируем клик ровно в центр, где угол не определён
        if (dx * dx + dy * dy < 16.0) {
            return;
        }

        double angle = Math.atan2(dy, dx);
        if (angle < 0) {
            angle += TWO_PI;
        }

        submitted = true;
        ClientPlayNetworking.send(new SubmitTrigAnswerPayload(angle));
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Полупрозрачное затемнение фона
        graphics.fill(0, 0, this.width, this.height, 0x88000000);

        // Панель в стиле ванильного интерфейса Minecraft
        drawMinecraftPanel(graphics, panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT);

        // Заголовок с углом в радианах (по центру сверху)
        graphics.centeredText(
                this.font,
                Component.literal("§l" + angleLabel),
                centerX,
                panelTop + 14,
                0xFFFFD54F
        );

        // Таймер в правом верхнем углу панели
        double secondsLeft = Math.max(0.0, remainingTicks / 20.0);
        int timerColor = (remainingTicks <= 60) ? 0xFFFF5555 : 0xFFFFFFFF;
        String timerText = String.format("%.1fс", secondsLeft);
        graphics.text(
                this.font,
                timerText,
                panelLeft + PANEL_WIDTH - this.font.width(timerText) - 10,
                panelTop + 10,
                timerColor
        );

        // Оси X и Y
        int axisLen = CIRCLE_RADIUS + 14;
        graphics.fill(centerX - axisLen, centerY, centerX + axisLen + 1, centerY + 1, 0xFF3A3A3A);
        graphics.fill(centerX, centerY - axisLen, centerX + 1, centerY + axisLen + 1, 0xFF3A3A3A);

        // Окружность
        drawCircle(graphics, centerX, centerY, CIRCLE_RADIUS, 0xFF6A5ACD);

        // Луч от центра к курсору и точка пересечения с окружностью
        double dx = mouseX - centerX;
        double dy = centerY - mouseY;
        if (dx * dx + dy * dy >= 16.0) {
            double angle = Math.atan2(dy, dx);
            int targetX = centerX + (int) Math.round(Math.cos(angle) * CIRCLE_RADIUS);
            int targetY = centerY - (int) Math.round(Math.sin(angle) * CIRCLE_RADIUS);

            drawLine(graphics, centerX, centerY, targetX, targetY, 0xFFFFAA00);
            graphics.fill(targetX - 3, targetY - 3, targetX + 3, targetY + 3, 0xFFFF5555);
        }

        // Точка в центре
        graphics.fill(centerX - 2, centerY - 2, centerX + 2, centerY + 2, 0xFFFFFFFF);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawMinecraftPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        // Внешняя чёрная обводка
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
        // Основной фон панели
        g.fill(x, y, x + w, y + h, 0xFFC6C6C6);
        // Светлые грани (верх, лево)
        g.fill(x, y, x + w, y + 1, 0xFFFFFFFF);
        g.fill(x, y, x + 1, y + h, 0xFFFFFFFF);
        // Тёмные грани (низ, право)
        g.fill(x, y + h - 1, x + w, y + h, 0xFF555555);
        g.fill(x + w - 1, y, x + w, y + h, 0xFF555555);
    }

    private void drawCircle(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        int steps = 180;
        for (int i = 0; i < steps; i++) {
            double a = (TWO_PI * i) / steps;
            int px = cx + (int) Math.round(Math.cos(a) * r);
            int py = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(px - 1, py - 1, px + 1, py + 1, color);
        }
    }

    private void drawLine(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        if (steps == 0) return;
        for (int i = 0; i <= steps; i++) {
            int x = x0 + (x1 - x0) * i / steps;
            int y = y0 + (y1 - y0) * i / steps;
            g.fill(x, y, x + 1, y + 1, color);
        }
    }
}
