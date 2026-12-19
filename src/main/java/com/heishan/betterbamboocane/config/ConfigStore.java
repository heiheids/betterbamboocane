package com.heishan.betterbamboocane.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 配置存取：内存单例 + JSON 落盘。
 *
 * <p>单人游戏里客户端与内置服务端同 JVM，共享这一份内存配置——
 * 客户端在设置页/快捷键里改动后，服务端破坏判定立即可见；
 * 同时写盘，保证重启（或专用服务端单独读取）后仍然生效。
 *
 * <p>所有写操作都走本类的 synchronized 方法，读操作直接取 volatile 引用。
 */
public final class ConfigStore {

    private static final Logger LOG = LoggerFactory.getLogger("betterbamboocane");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    /** 相对游戏运行目录（即 .minecraft），避免绝对路径，方便迁移。 */
    private static final Path FILE = Path.of("config", "betterbamboocane.json");

    private static volatile ModConfig config = new ModConfig();
    private static boolean loaded;

    private ConfigStore() {
    }

    /** 模组初始化时调用（客户端与服务端两侧都会执行）。 */
    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            if (Files.exists(FILE)) {
                String json = Files.readString(FILE, StandardCharsets.UTF_8);
                ModConfig parsed = GSON.fromJson(json, ModConfig.class);
                if (parsed != null) {
                    config = parsed;
                } else {
                    LOG.warn("[betterbamboocane] config file is empty or invalid, using defaults: {}", FILE);
                }
            } else {
                save(); // 首次运行：把默认配置写出来，方便玩家手改
                LOG.info("[betterbamboocane] config file created: {}", FILE.toAbsolutePath());
            }
        } catch (Exception e) {
            LOG.error("[betterbamboocane] failed to load config, using defaults", e);
        }
    }

    public static ModConfig config() {
        return config;
    }

    /** 写盘。任何开关变化后都必须调用。 */
    public static synchronized void save() {
        try {
            if (FILE.getParent() != null) {
                Files.createDirectories(FILE.getParent());
            }
            Files.writeString(FILE, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.error("[betterbamboocane] failed to save config", e);
        }
    }

    /** 快捷键「功能总开关」：同时翻转各未锁定功能的 enabled，并落盘。 */
    public static synchronized void toggleBoth() {
        for (ModConfig.Feature f : new ModConfig.Feature[]{
                config.bambooNoCollision, config.sugarcaneProtected, config.bambooProtected}) {
            if (!f.locked) {
                f.enabled = !f.enabled;
            }
        }
        save();
    }

    /** 切换动作后的动作栏反馈文案（三个状态各一个参数）。 */
    public static Component statusMessage() {
        return Component.translatable("message.betterbamboocane.toggled",
                stateText(config.bambooNoCollision.enabled),
                stateText(config.sugarcaneProtected.enabled),
                stateText(config.bambooProtected.enabled));
    }

    private static Component stateText(boolean on) {
        return Component.translatable(on ? "message.betterbamboocane.state.on" : "message.betterbamboocane.state.off");
    }
}