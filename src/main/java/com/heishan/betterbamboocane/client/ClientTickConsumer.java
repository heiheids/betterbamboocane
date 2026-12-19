package com.heishan.betterbamboocane.client;

import com.heishan.betterbamboocane.BetterBambooSugarcane;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 客户端 tick 消费装配类（仅物理客户端加载）。
 *
 * <p>{@link ClientTickEvent.Post} 是<b>游戏总线</b>事件（默认总线），每客户端 tick 触发一次，
 * 在这里消费两个快捷键（见 {@link KeyBindings#poll}）。写法与参照工程
 * 更多开关追踪 1.21.1-NeoForge 的 ClientTickHook 一致。</p>
 */
@EventBusSubscriber(modid = BetterBambooSugarcane.MOD_ID, value = Dist.CLIENT)
public final class ClientTickConsumer {

    private ClientTickConsumer() {
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        KeyBindings.poll();
    }
}