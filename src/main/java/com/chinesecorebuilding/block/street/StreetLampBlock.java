package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 路灯方块（street_lamp）。
 * <p>
 * 街道照明设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * 发光与贴图切换为待定功能，当前渲染静态模型（默认关闭状态）。
 * </p>
 *
 * @see StreetBlock
 */
public class StreetLampBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public StreetLampBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回路灯的选择箱（选中高亮轮廓），使用上半台阶预设，模拟悬于上部的路灯灯头。
     * <p>
     * 上半台阶关于 Y 轴对称，不随 {@code FACING} 朝向变化，故各朝向共用同一预设体素形状。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 上半台阶预设对应的选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.SLAB_TOP.toVoxelShape();
    }

    /**
     * 返回路灯的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 上半台阶预设对应的碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.SLAB_TOP.toVoxelShape();
    }
}