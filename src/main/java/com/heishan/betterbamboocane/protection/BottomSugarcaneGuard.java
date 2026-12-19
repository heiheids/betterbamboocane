package com.heishan.betterbamboocane.protection;

import com.heishan.betterbamboocane.config.ConfigStore;
import com.heishan.betterbamboocane.core.PlantRules;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * 功能二：保护甘蔗最底一格。
 *
 * <p>NeoForge 26.4 用游戏事件总线（{@link NeoForge#EVENT_BUS}）上的可取消事件
 * {@link BreakBlockEvent} 拦截破坏：目标是甘蔗、且下方不是甘蔗（即最底一格）、且功能启用时，
 * {@code setCanceled(true)} 取消这次破坏，方块与掉落物都不会产生。
 *
 * <p><b>事件取舍（26.4 javap 实证）</b>：26.4 仍无 1.21 时代的 {@code BlockEvent.BreakEvent}，
 * 取消破坏的等价事件仍是 {@code net.neoforged.neoforge.event.level.block.BreakBlockEvent}
 * （实现 {@code ICancellableEvent}，带 {@code getPlayer/getState/getPos/getLevel}；
 * 26.4 的 {@code getLevel()} 返回 {@code LevelAccessor}，它实现 {@code BlockGetter}，
 * 与 {@link PlantRules} 的参数类型直接兼容）。
 * 「成功破坏」没有独立的 Post 事件，这里用掉落生成事件 {@link BlockDropsEvent} 作为等价信号：
 * 当破坏者是玩家时调用 {@link CaneGuardTracker#successfulBreak} 清除连续计数。
 * 若该事件在某些破坏路径不触发，{@code CaneGuardTracker} 内置的 120 秒时间窗仍会自然重置计数，
 * 语义近似不受影响。
 *
 * <p>不选 Mixin 方案：破坏流程由原版通用代码处理，事件是官方提供的正规拦截点，改动面最小。
 * 代价是多人游戏里客户端挖矿动画会走完、服务端拒绝后方块回弹，属可接受的表现（单人几乎无感）。
 */
public final class BottomSugarcaneGuard {

    private BottomSugarcaneGuard() {
    }

    /** 在公共初始化阶段注册一次（游戏事件总线，双端环境都安全）。 */
    public static void register() {
        // 取消「最底一格甘蔗」的破坏尝试。
        NeoForge.EVENT_BUS.addListener(BottomSugarcaneGuard::onBreakBlock);
        // 成功破坏（掉落生成）后清除连续拦截计数，保证「连续」语义准确。
        NeoForge.EVENT_BUS.addListener(BottomSugarcaneGuard::onBlockDrops);
    }

    /** BreakBlockEvent：可取消。命中条件时取消破坏并计数提示。 */
    private static void onBreakBlock(BreakBlockEvent event) {
        if (!ConfigStore.config().sugarcaneProtected.enabled) {
            return; // 功能关闭：放行
        }
        if (!event.getState().is(Blocks.SUGAR_CANE)) {
            return; // 不是甘蔗：放行
        }
        if (!PlantRules.isBottomSugarCane(event.getLevel(), event.getPos())) {
            return; // 不是最底一格：放行
        }
        CaneGuardTracker.blockedAttempt(event.getPlayer()); // 连续拦截计数 + 阈值提示
        event.setCanceled(true); // 最底一格甘蔗：取消破坏
    }

    /** BlockDropsEvent：破坏成功、掉落生成。破坏者是玩家时清除连续计数。 */
    private static void onBlockDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof Player player) {
            CaneGuardTracker.successfulBreak(player);
        }
    }
}