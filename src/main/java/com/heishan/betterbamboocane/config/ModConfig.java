package com.heishan.betterbamboocane.config;

/**
 * 配置数据模型：两个功能各带「启用」与「锁定」两个布尔开关。
 *
 * <p>字段全部为 public，直接交给 Gson 序列化/反序列化（Gson 为游戏自带库，不新增依赖）。
 * 新增字段时必须给默认值，保证旧配置文件升级后仍能读取。
 */
public class ModConfig {

    /** 功能一：竹子最底一格（含竹笋状态）无碰撞箱。 */
    public Feature bambooNoCollision = new Feature(true, false);

    /** 功能二：甘蔗最底一格无法被玩家破坏。 */
    public Feature sugarcaneProtected = new Feature(true, false);

    /** 功能三（26.4.1 起）：竹子最底一格无法被玩家一次性打掉（仅对剑生效）。 */
    public Feature bambooProtected = new Feature(true, false);

    /** 单个功能的开关对。 */
    public static class Feature {
        /** 功能是否启用。快捷键切换的就是它（锁定项除外）。 */
        public boolean enabled;
        /** 锁定后快捷键不能改动 enabled，只能在设置页修改锁定本身。 */
        public boolean locked;

        public Feature() {
            this(true, false);
        }

        public Feature(boolean enabled, boolean locked) {
            this.enabled = enabled;
            this.locked = locked;
        }
    }
}