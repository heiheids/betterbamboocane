package com.heishan.betterbamboocane.protection;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 底格甘蔗保护「连续拦截」计数与聊天提示。
 *
 * <p>语义：同一玩家连续 {@value #THRESHOLD} 次及以上试图破坏底格甘蔗被挡下时，
 * 聊天栏提示一次「模组名 + 保护已开启 + 切换快捷键」；玩家成功破坏任意方块、
 * 或超过 {@value #EPISODE_TIMEOUT_MS} 毫秒没有新的拦截，则视为新的一轮。
 *
 * <p>快捷键名来自客户端按键绑定（客户端数据，服务端进程取不到），
 * 通过 {@link KeyHint} 由客户端入口注册；专用服务端未注册时回退到语言文件里的默认键名。
 */
public final class CaneGuardTracker {

    /** 触发提示所需的连续拦截次数。 */
    public static final int THRESHOLD = 5;
    /** 多久没有新的拦截就算一轮结束（毫秒）。 */
    private static final long EPISODE_TIMEOUT_MS = 120_000L;

    /** 切换快捷键名提供者（客户端注册）。返回空串表示不可用，走默认回退。 */
    public interface KeyHint {
        String toggleKeyName();
    }

    private static KeyHint keyHint;
    private static final Map<UUID, Episode> EPISODES = new ConcurrentHashMap<>();

    private static final class Episode {
        int count;
        long lastActivity;
        boolean notified;
    }

    private CaneGuardTracker() {
    }

    public static void setKeyHint(KeyHint hint) {
        keyHint = hint;
    }

    /** 一次底格甘蔗拦截被取消时调用。 */
    public static void blockedAttempt(Player player) {
        Episode e = EPISODES.computeIfAbsent(player.getUUID(), k -> new Episode());
        long now = System.currentTimeMillis();
        if (now - e.lastActivity > EPISODE_TIMEOUT_MS) {
            e.count = 0;
            e.notified = false;
        }
        e.lastActivity = now;
        e.count++;
        if (e.count >= THRESHOLD && !e.notified) {
            e.notified = true;
            player.sendSystemMessage(hintMessage(e.count));
        }
    }

    /** 玩家成功破坏任意方块后调用：清除计数，恢复「连续」语义。 */
    public static void successfulBreak(Player player) {
        EPISODES.remove(player.getUUID());
    }

    private static Component hintMessage(int count) {
        String key = keyHint != null ? keyHint.toggleKeyName() : "";
        Component keyComponent = key.isEmpty()
                ? Component.translatable("message.betterbamboocane.key.default")
                : Component.literal(key);
        return Component.translatable("message.betterbamboocane.cane_guard_hint",
                count,
                Component.translatable("modmenu.nameTranslation.betterbamboocane"),
                keyComponent);
    }
}