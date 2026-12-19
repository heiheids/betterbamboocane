package com.heishan.betterbamboocane.client;

import com.heishan.betterbamboocane.BetterBambooSugarcane;
import com.heishan.betterbamboocane.protection.CaneGuardTracker;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/**
 * 客户端按键注册装配类（仅物理客户端加载）。
 *
 * <p>NeoForge 1.21.1 的 {@link RegisterKeyMappingsEvent} 是<b>模组总线</b>事件，
 * 所以本类显式声明 {@code bus = EventBusSubscriber.Bus.MOD}——参照工程
 * 更多开关追踪 1.21.1-NeoForge 的 tracker/ClientEvents 实证写法。
 * {@code value = Dist.CLIENT} 保证专用服务端不会加载本类及其引用的客户端类。</p>
 *
 * <p>静态块同时把按键名提供者交给 {@link CaneGuardTracker}：单人同 JVM 时聊天提示
 * 能显示真实按键名；专用服务端没有客户端，走语言文件默认键名回退。</p>
 */
@EventBusSubscriber(modid = BetterBambooSugarcane.MOD_ID, value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
public final class KeyBindingsRegistrar {

    static {
        CaneGuardTracker.setKeyHint(KeyBindings::toggleKeyName);
    }

    private KeyBindingsRegistrar() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        KeyBindings.registerKeyMappings(event);
    }
}