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
 * <p><b>注入点为什么在 BlockStateBase 而不是方块类上</b>（1.21.1 字节码实证，javap -c）：
 * <ul>
 *   <li>1.21.1 的 2 参 {@code getCollisionShape(level, pos)} 在 {@code cache != null} 时
 *       直接返回 {@code cache.collisionShape}——该缓存由 {@code initCache()} 在方块状态
 *       构建期用 {@code EmptyBlockGetter + BlockPos.ZERO} 一次性算死；注入方块类自身的
 *       getCollisionShape 只能影响这一次计算，把结果写死进缓存后功能开关随之失效；</li>
 *   <li>3 参重载是实时委托方块虚方法。两个重载都注入 {@code @At("RETURN")} 并取消返回值，
 *       就能用真实 level/pos 动态判定，同时覆盖缓存路径与实时路径。</li>
 * </ul>
 * 因此这里同时注入 BlockStateBase 的两个重载、@At("RETURN")（覆盖缓存提前返回），
 * 每次查询用真实 level/pos 动态判定，开关即时生效。
 *
 * <p>Mixin 的 setReturnValue 走 cancel 机制，cancellable = true 不可省
 * （1.21.1 NeoForge 21.1 捆绑 Mixin 0.8.7，与 26.3 分支同一约束）。
 * 空碰撞箱用 {@code Shapes.empty()}（javap 实证 1.21.1 存在；
 * {@code VoxelShapes} 工具类在 1.21.1 不存在，勿用）。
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