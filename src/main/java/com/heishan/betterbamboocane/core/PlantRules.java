package com.heishan.betterbamboocane.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;

/**
 * 「最底一格」判定规则——两个功能共用的唯一判定来源。
 *
 * <p>底格的定义：下方那一格不是同种植物。
 * 竹子列从地面向上长，最底一格的下方永远不是竹子（竹笋同理，竹笋只在非竹子上方生成）；
 * 甘蔗也一样。这样即使玩家把中间挖断，残存的最低一格仍会被正确识别为底格。
 */
public final class PlantRules {

    private PlantRules() {
    }

    /** 该方块是竹子或竹笋吗？（碰撞注入的类型守卫） */
    public static boolean isBambooType(net.minecraft.world.level.block.Block block) {
        return block == Blocks.BAMBOO || block == Blocks.BAMBOO_SAPLING;
    }

    /** 该位置是竹子列的最底一格吗？（下方不是竹子即底格） */
    public static boolean isBottomBamboo(BlockGetter level, BlockPos pos) {
        return !level.getBlockState(pos.below()).is(Blocks.BAMBOO);
    }

    /** 该位置是甘蔗的最底一格吗？（下方不是甘蔗即底格） */
    public static boolean isBottomSugarCane(BlockGetter level, BlockPos pos) {
        return !level.getBlockState(pos.below()).is(Blocks.SUGAR_CANE);
    }
}