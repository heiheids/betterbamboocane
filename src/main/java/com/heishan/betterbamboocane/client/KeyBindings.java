package com.heishan.betterbamboocane.client;

import com.heishan.betterbamboocane.config.ConfigStore;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * 两个快捷键：
 * <ol>
 *   <li>打开模组设置界面（默认 L 键）</li>
 *   <li>同时切换两个功能的启用状态（默认 K 键；锁定项不受影响）</li>
 * </ol>
 *
 * <p>1.21.1 仍是 GLFW 时代：键码用 {@link InputConstants} 常量（javap 实证 KEY_L/KEY_K 存在），
 * 分类只是一个语言键字符串（1.21.1 没有 26.x 的 {@code KeyMapping.Category} 对象），
 * 原版会自动翻译 {@code key.category.<命名空间>.<路径>}。
 * {@link KeyMapping} 用三参构造（名字键, 键码, 分类字符串），与参照工程
 * 更多开关追踪 1.21.1-NeoForge 的实证写法一致；注册走模组总线的
 * {@code RegisterKeyMappingsEvent}（见 {@link KeyBindingsRegistrar}）。</p>
 */
public final class KeyBindings {

    /** 自定义按键分类的语言键；1.21.1 的分类就是字符串本身。 */
    public static final String CATEGORY = "key.category.betterbamboocane.main";

    private static KeyMapping openSettings;
    private static KeyMapping toggleFeatures;
    private static boolean registered;

    private KeyBindings() {
    }

    /** 在客户端注册阶段（模组总线）调用一次。 */
    public static void registerKeyMappings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        if (registered) {
            return;
        }
        registered = true;
        openSettings = new KeyMapping(
                "key.betterbamboocane.open_settings", InputConstants.KEY_L, CATEGORY);
        toggleFeatures = new KeyMapping(
                "key.betterbamboocane.toggle_features", InputConstants.KEY_K, CATEGORY);
        event.register(openSettings);
        event.register(toggleFeatures);
        com.heishan.betterbamboocane.BetterBambooSugarcane.LOG.info(
                "[betterbamboocane] keybinds registered (settings=L, toggle=K) under {}", CATEGORY);
    }

    /** 当前绑定的切换快捷键的可读名字（如 "K"），供聊天提示使用；不可用时返回空串。 */
    public static String toggleKeyName() {
        if (toggleFeatures == null) {
            return "";
        }
        try {
            // 1.21.1 没有 26.x 的 saveString()；默认键的显示名即 "K" 这类可读文字。
            return toggleFeatures.getDefaultKey().getDisplayName().getString();
        } catch (Throwable t) {
            return "";
        }
    }

    /** 在客户端 tick 里消费按键。 */
    public static void poll() {
        Minecraft mc = Minecraft.getInstance();
        if (openSettings != null) {
            while (openSettings.consumeClick()) {
                // 1.21.1：当前屏幕在 mc.screen 公开字段；setScreen 打开新界面。
                mc.setScreen(new SettingsScreen(mc.screen));
            }
        }
        if (toggleFeatures != null) {
            while (toggleFeatures.consumeClick()) {
                ConfigStore.toggleBoth();
                if (mc.player != null) {
                    // 1.21.1：动作栏消息为 displayClientMessage(component, true)
                    //（26.x 的 sendOverlayMessage 在 1.21.1 不存在，javap 实证）。
                    mc.player.displayClientMessage(ConfigStore.statusMessage(), true);
                }
                com.heishan.betterbamboocane.BetterBambooSugarcane.LOG.info(
                        "[betterbamboocane] features toggled via keybind");
            }
        }
    }
}