package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 盲道方块。
 * <p>
 * 有方向的街道地面方块，放置时面向玩家。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力。
 * </p>
 * <p>
 * 一个类注册 tactile_paving_tile01/02 两个实例，共用方块行为。
 * </p>
 */
public class TactilePavingBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public TactilePavingBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回盲道的选择箱（选中高亮轮廓），使用下半台阶预设，贴地铺设。
     * <p>
     * 台阶形状关于 Y 轴对称，不随 {@code FACING} 朝向变化，
     * 故各朝向共用同一预设体素形状。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 下半台阶预设对应的选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.SLAB_BOTTOM.toVoxelShape();
    }

    /**
     * 返回盲道的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 下半台阶预设对应的碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.SLAB_BOTTOM.toVoxelShape();
    }
}