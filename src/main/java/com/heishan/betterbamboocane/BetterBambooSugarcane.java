package com.heishan.betterbamboocane;

import com.heishan.betterbamboocane.client.BetterBambooSugarcaneClient;
import com.heishan.betterbamboocane.config.ConfigStore;
import com.heishan.betterbamboocane.protection.BottomSugarcaneGuard;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 公共入口（双端）：NeoForge 主模组类。
 *
 * <p>加载配置、注册服务端破坏拦截事件；客户端部分（快捷键、设置页、客户端 tick）
 * 在物理客户端上通过 {@link BetterBambooSugarcaneClient#initialize} 额外装配。
 *
 * <p>竹子碰撞的改动在 Mixin 里（见 {@code mixin} 包），无需在此注册。
 * 入口构造签名与参考工程（更多开关追踪 26.3-NeoForge）一致：{@code (IEventBus, ModContainer)}。
 */
@Mod(BetterBambooSugarcane.MOD_ID)
public class BetterBambooSugarcane {

    public static final String MOD_ID = "betterbamboocane";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    public BetterBambooSugarcane(IEventBus modBus, ModContainer container) {
        // 读取/落盘配置（单人同 JVM 共享；专用服务端单独读取）。
        ConfigStore.load();
        // 功能二：底格甘蔗保护。注册在 NeoForge 游戏事件总线上（双端环境都安全）。
        BottomSugarcaneGuard.register();

        // 仅客户端：注册快捷键、客户端 tick 消费按键、设置页入口。
        // dist 判定保证专用服务端不会加载任何客户端类。
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            BetterBambooSugarcaneClient.initialize(modBus, container);
        }

        LOG.info("[betterbamboocane] initialized: bamboo-collision mixins active, sugarcane guard registered");
    }
}