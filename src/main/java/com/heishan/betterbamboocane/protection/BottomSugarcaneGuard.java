package com.heishan.betterbamboocane.protection;

import com.heishan.betterbamboocane.config.ConfigStore;
import com.heishan.betterbamboocane.core.PlantRules;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.world.level.block.Blocks;

/**
 * 功能二：保护甘蔗最底一格。
 *
 * <p>用 Fabric API 的 {@link PlayerBlockBreakEvents#BEFORE}（服务端触发）拦截：
 * 目标是甘蔗、且下方不是甘蔗（即最底一格）、且功能启用时，取消这次破坏。
 * 返回 false 即取消，方块与掉落物都不会产生。
 *
 * <p>不选 Mixin 方案：破坏流程由原版通用代码处理，事件是官方提供的正规拦截点，
 * 改动面最小。代价是多人游戏里客户端挖矿动画会走完、服务端拒绝后方块回弹，
 * 属可接受的表现（单人游戏几乎无感）。
 */
public final class BottomSugarcaneGuard {

    private BottomSugarcaneGuard() {
    }

    /** 在公共初始化阶段注册一次（服务端事件，双端环境都安全）。 */
    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (!ConfigStore.config().sugarcaneProtected.enabled) {
                return true; // 功能关闭：放行
            }
            if (!state.is(Blocks.SUGAR_CANE)) {
                return true; // 不是甘蔗：放行
            }
            if (!PlantRules.isBottomSugarCane(level, pos)) {
                return true; // 不是最底一格：放行
            }
            CaneGuardTracker.blockedAttempt(player); // 连续拦截计数 + 阈值提示
            return false; // 最底一格甘蔗：取消破坏
        });
        // 成功破坏任意方块后清除计数，保证「连续」语义准确
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) ->
                CaneGuardTracker.successfulBreak(player));
    }
}