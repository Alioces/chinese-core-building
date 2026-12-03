package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 长椅04方块（简单长椅，无连接特性）。
 * <p>
 * 与 {@link BenchBlock}（可首尾相连的长椅）不同，本方块是不可连接的独立长椅，
 * 无 {@code @left}/{@code @right}/{@code @long} 连接变体。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力即可。
 * </p>
 *
 * @see BenchBlock
 * @see StreetBlock
 */
public class Bench04Block extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public Bench04Block(Settings settings) {
        super(settings);
    }

    /**
     * 返回长椅的选择箱（选中高亮轮廓），使用下半台阶预设。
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
     * 返回长椅的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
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