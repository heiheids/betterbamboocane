package com.heishan.betterbamboocane.client;

import com.heishan.betterbamboocane.BetterBambooSugarcane;
import com.heishan.betterbamboocane.config.ConfigStore;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * 两个快捷键：
 * <ol>
 *   <li>打开模组设置界面（默认 L 键）</li>
 *   <li>同时切换两个功能的启用状态（默认 K 键；锁定项不受影响）</li>
 * </ol>
 *
 * <p>26.x 为 SDL 输入，键码一律用 {@link InputConstants} 常量，禁止 GLFW 字面量。
 * NeoForge 下按键映射通过模组总线的 {@link RegisterKeyMappingsEvent} 注册；分类用
 * {@link KeyMapping.Category#register} 创建（参考工程更多开关追踪 26.3-NeoForge 实证写法）。
 * 注册放在事件回调里主动执行，避免静态字段初始化时序问题。</p>
 */
public final class KeyBindings {

    private static KeyMapping.Category category;
    private static KeyMapping openSettings;
    private static KeyMapping toggleFeatures;
    private static boolean registered;

    private KeyBindings() {
    }

    /** 自定义按键分类；注册失败时退回原版 GAMEPLAY，绝不让按键初始化拖崩模组。 */
    private static KeyMapping.Category customCategory() {
        try {
            return KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath(BetterBambooSugarcane.MOD_ID, "main"));
        } catch (Throwable t) {
            BetterBambooSugarcane.LOG.warn("[betterbamboocane] key category unavailable, fallback to GAMEPLAY: {}",
                    t.toString());
            return KeyMapping.Category.GAMEPLAY;
        }
    }

    /** 在客户端注册阶段（模组总线）调用一次。 */
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        if (registered) {
            return;
        }
        registered = true;
        category = customCategory();
        openSettings = new KeyMapping(
                "key.betterbamboocane.open_settings", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_L, category);
        toggleFeatures = new KeyMapping(
                "key.betterbamboocane.toggle_features", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_K, category);
        event.register(openSettings);
        event.register(toggleFeatures);
        BetterBambooSugarcane.LOG.info("[betterbamboocane] keybinds registered (settings=L, toggle=K) under {}",
                category.id());
    }

    /** 当前绑定的切换快捷键的可读名字（如 "K"），供聊天提示使用；不可用时返回空串。 */
    public static String toggleKeyName() {
        if (toggleFeatures == null) {
            return "";
        }
        try {
            String s = toggleFeatures.saveString(); // 形如 key.keyboard.k
            String name = s.substring(s.lastIndexOf('.') + 1).toUpperCase(java.util.Locale.ROOT);
            return name;
        } catch (Throwable t) {
            return "";
        }
    }

    /** 在客户端 tick 里消费按键。 */
    public static void poll() {
        Minecraft mc = Minecraft.getInstance();
        if (openSettings != null) {
            while (openSettings.consumeClick()) {
                // 26.x：当前屏幕在 mc.gui.screen()（Minecraft 上已无 screen 字段）
                mc.execute(() -> mc.setScreenAndShow(new SettingsScreen(mc.gui.screen())));
            }
        }
        if (toggleFeatures != null) {
            while (toggleFeatures.consumeClick()) {
                ConfigStore.toggleBoth();
                if (mc.player != null) {
                    // 26.3：动作栏消息为 sendOverlayMessage（原 displayClientMessage 已移除）
                    mc.player.sendOverlayMessage(ConfigStore.statusMessage());
                }
                BetterBambooSugarcane.LOG.info("[betterbamboocane] features toggled via keybind");
            }
        }
    }
}