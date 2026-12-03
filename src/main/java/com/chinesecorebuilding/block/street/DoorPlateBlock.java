package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 门牌号方块。
 * <p>
 * 贴墙的装饰性方块，放置时面向玩家。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力。
 * </p>
 * <p>
 * 门牌为竖直薄板结构，使用竖直活板门预设，并按 {@code FACING} 朝向同步旋转，
 * 使碰撞箱 / 选择箱与渲染模型姿态一致（见 {@link StreetBlock#getFacingShape}）。
 * </p>
 */
public class DoorPlateBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public DoorPlateBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回门牌号的选择箱（选中高亮轮廓），使用竖直活板门预设并按朝向旋转。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 随朝向旋转后的贴面竖直活板门预设选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getFacingShape(state, ShapePreset.TRAPDOOR_VERTICAL_WALL);
    }

    /**
     * 返回门牌号的碰撞箱，与选择箱共用同一预设与朝向旋转，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 随朝向旋转后的贴面竖直活板门预设碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getFacingShape(state, ShapePreset.TRAPDOOR_VERTICAL_WALL);
    }
}