package com.heishan.betterbamboocane.client;

import com.heishan.betterbamboocane.BetterBambooSugarcane;
import com.heishan.betterbamboocane.protection.CaneGuardTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * 客户端入口：注册快捷键并在客户端 tick 里消费按键。
 *
 * <p>键位注册必须在 {@link #onInitializeClient()} 里主动调用（同 groundline 的教训：
 * 放进静态字段会因 Options 初始化时序问题导致客户端起不来）。
 */
public class BetterBambooSugarcaneClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyBindings.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> KeyBindings.poll());
        // 把客户端按键绑定暴露给服务端的保护提示（单人同 JVM 直接生效；
        // 专用服务端无客户端，走语言文件默认键名回退）
        CaneGuardTracker.setKeyHint(KeyBindings::toggleKeyName);
        BetterBambooSugarcane.LOG.info("[betterbamboocane] client initialized");
    }
}