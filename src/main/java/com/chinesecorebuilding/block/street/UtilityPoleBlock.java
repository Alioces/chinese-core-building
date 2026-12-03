package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 电力杆柱方块（utility_pole）。
 * <p>
 * 横向横担已拆分为独立的 {@link CrossarmBlock}，本类仅表示单根杆柱；
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * 放置时默认面向玩家。
 * </p>
 *
 * @see CrossarmBlock
 * @see StreetBlock
 */
public class UtilityPoleBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public UtilityPoleBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回电力杆柱的选择箱（选中高亮轮廓），使用立柱预设，模拟单根杆柱。
     * <p>
     * 立柱为轴对称形状，不随 {@code FACING} 朝向变化，故各朝向共用同一预设体素形状。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 立柱预设对应的选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.POST.toVoxelShape();
    }

    /**
     * 返回电力杆柱的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 立柱预设对应的碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.POST.toVoxelShape();
    }
}