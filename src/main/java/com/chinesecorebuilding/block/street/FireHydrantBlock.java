package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 消防栓方块（fire_hydrant01）。
 * <p>
 * 消防栓族基类，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力；
 * 本类及所有子类（如三通连接器 {@link SiameseConnectionBlock}）构成"消防栓族"，
 * 供玩法逻辑通过 {@link #isFireHydrantBelow} 统一识别"下方是否为消防方块"。
 * </p>
 *
 * @see StreetBlock
 * @see SiameseConnectionBlock
 */
public class FireHydrantBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public FireHydrantBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回消防栓的选择箱（选中高亮轮廓），使用立柱预设，模拟消防栓柱体。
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
     * 返回消防栓的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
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

    /**
     * 判断指定方块位置的下方是否为消防栓族方块（本类或其子类）。
     * <p>
     * 判定基于 {@code instanceof FireHydrantBlock}：消防栓基类及所有子类
     * （如三通连接器 {@link SiameseConnectionBlock}）均命中，因此护柱只需调用本方法即可覆盖
     * "下方是消防栓"与"下方是三通连接器"等场景。
     * 消防栓护柱（{@link FireHydrantBollardBlock}）在放置 / 下方邻居更新阶段（状态自计算路径）
     * 调用本方法确定是否下沉，非渲染期热路径。
     * </p>
     *
     * @param world 世界视图（可为空，防御性处理）
     * @param pos   当前方格位置（可为空，防御性处理）
     * @return 下方方块属于消防栓族返回 true，否则 false
     */
    public static boolean isFireHydrantBelow(BlockView world, BlockPos pos) {
        if (world == null || pos == null) {
            return false;
        }
        BlockState below = world.getBlockState(pos.down());
        return below.getBlock() instanceof FireHydrantBlock;
    }
}