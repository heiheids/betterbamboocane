package com.heishan.betterbamboocane.client;

import com.heishan.betterbamboocane.config.ConfigStore;
import com.heishan.betterbamboocane.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 模组设置页：两个功能各一行，每行两个按钮（启用开关 / 锁定开关）。
 *
 * <p>交互约定（与用户需求一致）：
 * <ul>
 *   <li>「启用」：功能本身开关，快捷键（默认 K）切换的也是它；</li>
 *   <li>「锁定」：锁定后快捷键不再能改动该功能的启用状态，只能在设置页改；</li>
 *   <li>任何改动立即落盘。</li>
 * </ul>
 *
 * <p>控件写法沿用 groundline 在 26.3 实机验证过的 Button.builder + addRenderableWidget；
 * 渲染走 26.3 的 extractRenderState(GuiGraphicsExtractor, ...)。
 * 布局坐标全部在 init() 里记录到字段，渲染阶段只读不算，避免两处算式漂移。
 */
public final class SettingsScreen extends Screen {

    private static final int H = 20;
    private static final int GAP = 4;
    private static final int LABEL_H = 14;
    private static final int BLOCK_H = LABEL_H + H + GAP + 6;

    private final Screen parent;
    private int panelLeft;
    private int panelWidth;
    private int panelTop;
    private int bambooLabelY;
    private int caneLabelY;
    private int bambooProtectLabelY;
    private int hintY;

    public SettingsScreen(Screen parent) {
        super(Component.translatable("screen.betterbamboocane.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(this.width - 16, 380);
        panelLeft = (this.width - panelWidth) / 2;

        int totalH = BLOCK_H * 3 + LABEL_H + 6 + H;
        int y = Math.max(10, (this.height - totalH) / 2);
        panelTop = y;

        bambooLabelY = y;
        y += LABEL_H;
        y = featureRow(y, ConfigStore.config().bambooNoCollision);

        caneLabelY = y;
        y += LABEL_H;
        y = featureRow(y, ConfigStore.config().sugarcaneProtected);

        bambooProtectLabelY = y;
        y += LABEL_H;
        y = featureRow(y, ConfigStore.config().bambooProtected);

        hintY = y + 6;
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(panelLeft + (panelWidth - 100) / 2, hintY + LABEL_H, 100, H).build());
    }

    /** 画一个功能块的「启用」「锁定」两个按钮，返回下一块的 y。 */
    private int featureRow(int y, ModConfig.Feature feature) {
        int btnW = (panelWidth - GAP) / 2;
        addRenderableWidget(Button.builder(stateLabel("screen.betterbamboocane.enabled", feature.enabled), b -> {
            feature.enabled = !feature.enabled;
            ConfigStore.save();
            refresh();
        }).bounds(panelLeft, y, btnW, H).build());
        addRenderableWidget(Button.builder(stateLabel("screen.betterbamboocane.locked", feature.locked), b -> {
            feature.locked = !feature.locked;
            ConfigStore.save();
            refresh();
        }).bounds(panelLeft + btnW + GAP, y, btnW, H).build());
        return y + H + GAP + 6;
    }

    /** 「启用：开」这类带状态的按钮文案。 */
    private Component stateLabel(String key, boolean on) {
        return Component.translatable(key,
                Component.translatable(on ? "screen.betterbamboocane.on" : "screen.betterbamboocane.off"));
    }

    /** 重建控件，保持当前屏幕状态。 */
    private void refresh() {
        this.clearWidgets();
        this.init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx) {
        super.extractRenderState(gfx);
        gfx.centeredText(this.font, this.title, this.width / 2, panelTop - 26, 0xFFFFFFFF);
        gfx.text(this.font, Component.translatable("screen.betterbamboocane.bamboo"),
                panelLeft, bambooLabelY, 0xFFE0E0E0);
        gfx.text(this.font, Component.translatable("screen.betterbamboocane.cane"),
                panelLeft, caneLabelY, 0xFFE0E0E0);
        gfx.text(this.font, Component.translatable("screen.betterbamboocane.bamboo_protect"),
                panelLeft, bambooProtectLabelY, 0xFFE0E0E0);
        gfx.centeredText(this.font, Component.translatable("screen.betterbamboocane.hint"),
                this.width / 2, hintY, 0xFFA0A0A0);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(parent);
        }
    }
}