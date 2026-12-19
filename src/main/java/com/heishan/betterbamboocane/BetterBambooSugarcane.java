package com.heishan.betterbamboocane;

import com.heishan.betterbamboocane.config.ConfigStore;
import com.heishan.betterbamboocane.protection.BottomSugarcaneGuard;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 公共入口（双端）：加载配置、注册服务端拦截事件。
 *
 * <p>竹子碰撞的改动在 Mixin 里（见 {@code mixin} 包），无需在此注册。
 */
public class BetterBambooSugarcane implements ModInitializer {

    public static final String MOD_ID = "betterbamboocane";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigStore.load();
        BottomSugarcaneGuard.register();
        LOG.info("[betterbamboocane] initialized: bamboo-collision mixins active, sugarcane guard registered");
    }
}