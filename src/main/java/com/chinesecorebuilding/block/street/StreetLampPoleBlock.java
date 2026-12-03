package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 路灯杆方块（street_lamp_pole01）。
 * <p>
 * 街道照明立柱设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class StreetLampPoleBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public StreetLampPoleBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回路灯杆的选择箱（选中高亮轮廓），使用空气预设，提供可穿越的镂空杆身。
     * <p>
     * 空气预设无体积，使路灯杆不阻挡玩家移动（细杆不产生碰撞反馈，
     * 玩家可自由穿越），满足城市街景的通行性需求。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 空气预设对应的空选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.AIR.toVoxelShape();
    }

    /**
     * 返回路灯杆的碰撞箱，与选择箱共用空气预设，保证行人可正常通过。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 空气预设对应的空碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.AIR.toVoxelShape();
    }
}