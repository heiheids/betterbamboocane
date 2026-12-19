package com.heishan.betterbamboocane.mixin;

import com.heishan.betterbamboocane.config.ConfigStore;
import com.heishan.betterbamboocane.core.PlantRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 功能一：竹子最底一格（含竹笋状态）碰撞箱置空。
 *
 * <p><b>注入点为什么在 BlockStateBase 而不是方块类上</b>（26.3 字节码实证）：
 * <ul>
 *   <li>{@code BlockStateBase.getCollisionShape(level, pos)}（2 参）在
 *       {@code Blocks.<clinit>} 阶段把结果写进 {@code final Cache.collisionShape}，
 *       之后直接返回缓存值——注入方块类的 getCollisionShape 只会影响 clinit 这一次，
 *       把「空碰撞」永久写死进缓存，功能开关随之失效；</li>
 *   <li>3 参重载是实时调用方块虚方法，但 2 参（缓存路径）才是部分消费者的入口。</li>
 * </ul>
 * 因此这里同时注入 BlockStateBase 的两个重载、@At("RETURN")（覆盖缓存提前返回），
 * 每次查询用真实 level/pos 动态判定，开关即时生效。
 *
 * <p>本代 Mixin 的 setReturnValue 走 cancel 机制，cancellable = true 不可省。
 */
@Mixin(targets = "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase")
public abstract class BlockStateBaseCollisionMixin {

    @Shadow
    public abstract Block getBlock();

    private static final String M2 = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;"
            + "Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;";
    private static final String M3 = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;"
            + "Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)"
            + "Lnet/minecraft/world/phys/shapes/VoxelShape;";

    @Inject(method = M2, at = @At("RETURN"), cancellable = true)
    private void betterbamboocane$removeBottomCollisionCached(BlockGetter level, BlockPos pos,
                                                              CallbackInfoReturnable<VoxelShape> cir) {
        if (shouldEmpty(level, pos)) {
            cir.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method = M3, at = @At("RETURN"), cancellable = true)
    private void betterbamboocane$removeBottomCollisionLive(BlockGetter level, BlockPos pos,
                                                            CollisionContext context,
                                                            CallbackInfoReturnable<VoxelShape> cir) {
        if (shouldEmpty(level, pos)) {
            cir.setReturnValue(Shapes.empty());
        }
    }

    private boolean shouldEmpty(BlockGetter level, BlockPos pos) {
        if (!ConfigStore.config().bambooNoCollision.enabled) {
            return false;
        }
        if (!PlantRules.isBambooType(this.getBlock())) {
            return false;
        }
        return PlantRules.isBottomBamboo(level, pos);
    }
}