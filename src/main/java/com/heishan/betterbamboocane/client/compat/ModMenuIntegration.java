package com.heishan.betterbamboocane.client.compat;

import com.heishan.betterbamboocane.client.SettingsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;

/**
 * ModMenu 集成：在「模组」列表里给本模组加一个齿轮按钮，点开就是设置页。
 *
 * <p>只在编译期引用 ModMenu（{@code modCompileOnly}）：没装 ModMenu 的实例不会加载这个类，
 * fabric.mod.json 中该入口点仅列在 suggests 里，不构成硬依赖。
 */
public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SettingsScreen::new;
    }

    /** 供 Screen 构造用：ModMenu 传入父屏。 */
    public static Screen create(Screen parent) {
        return new SettingsScreen(parent);
    }
}