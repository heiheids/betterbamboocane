package com.heishan.betterbamboocane.client;

import com.heishan.betterbamboocane.BetterBambooSugarcane;
import com.heishan.betterbamboocane.protection.CaneGuardTracker;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 客户端引导：仅在物理客户端上由主模组类调用。
 *
 * <p>NeoForge 的客户端装配分两条总线：
 * <ul>
 *   <li>模组总线（modBus）：{@link net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent}
 *       注册按键映射（见 {@link KeyBindings#registerKeyMappings}）；</li>
 *   <li>游戏总线（{@link NeoForge#EVENT_BUS}）：{@link ClientTickEvent.Post} 里消费按键。</li>
 * </ul>
 *
 * <p>没有 ModMenu：设置页只通过快捷键（L 键）打开，不注册任何额外的配置入口。</p>
 */
public final class BetterBambooSugarcaneClient {

    private BetterBambooSugarcaneClient() {
    }

    /** 由主模组类在客户端 dist 下调用一次。 */
    public static void initialize(IEventBus modBus, ModContainer container) {
        // 按键映射在客户端注册阶段（模组总线）注册。
        modBus.addListener(KeyBindings::registerKeyMappings);
        // 客户端 tick（游戏总线）消费按键。
        NeoForge.EVENT_BUS.addListener(BetterBambooSugarcaneClient::handleClientTick);
        // 把客户端按键绑定暴露给底格甘蔗保护的聊天提示（单人同 JVM 直接生效；
        // 专用服务端无客户端，走语言文件默认键名回退）。
        CaneGuardTracker.setKeyHint(KeyBindings::toggleKeyName);

        // 按约定：NeoForge 无 ModMenu，设置页只通过快捷键（L 键）打开，
        // 不额外注册模组列表「配置」按钮等其它入口。container 参数保留以对齐
        // 参考工程 (IEventBus, ModContainer) 的引导签名。
        BetterBambooSugarcane.LOG.info("[betterbamboocane] client initialized");
    }

    /** 客户端 tick 后触发：消费两个快捷键。 */
    private static void handleClientTick(ClientTickEvent.Post event) {
        KeyBindings.poll();
    }
}