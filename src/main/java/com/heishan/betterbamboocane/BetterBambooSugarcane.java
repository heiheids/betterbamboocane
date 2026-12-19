package com.heishan.betterbamboocane;

import com.heishan.betterbamboocane.config.ConfigStore;
import com.heishan.betterbamboocane.protection.BottomSugarcaneGuard;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 公共入口（双端）：NeoForge 1.21.1 主模组类。
 *
 * <p>加载配置、注册服务端破坏拦截事件（游戏事件总线）。客户端部分（快捷键、设置页、
 * 客户端 tick 消费按键）由 {@code client} 包里带 {@code @EventBusSubscriber(Dist.CLIENT)}
 * 的装配类负责——NeoForge 在专用服务端上根本不会加载那些类，无需本类做 dist 判定。
 *
 * <p>竹子碰撞的改动在 Mixin 里（见 {@code mixin} 包），无需在此注册。
 * 构造签名 {@code (IEventBus)} 与参照工程（更多开关追踪 1.21.1-NeoForge）一致。
 */
@Mod(BetterBambooSugarcane.MOD_ID)
public class BetterBambooSugarcane {

    public static final String MOD_ID = "betterbamboocane";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    public BetterBambooSugarcane(IEventBus modBus) {
        // 读取/落盘配置（单人同 JVM 共享；专用服务端单独读取）。
        ConfigStore.load();
        // 功能二：底格甘蔗保护。注册在 NeoForge 游戏事件总线上（双端环境都安全）。
        BottomSugarcaneGuard.register();

        LOG.info("[betterbamboocane] initialized: bamboo-collision mixins active, sugarcane guard registered");
    }
}