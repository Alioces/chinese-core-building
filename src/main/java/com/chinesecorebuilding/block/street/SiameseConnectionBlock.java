package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 消防三通连接器方块（siamese_connection）。
 * <p>
 * 消防供水设施，继承 {@link FireHydrantBlock} 归入消防栓族：作为其子类，
 * 会被 {@link FireHydrantBlock#isFireHydrantBelow} 判定为"下方消防方块"，
 * 可作为消防栓护柱（{@link FireHydrantBollardBlock}）的下沉基底；
 * 同时经由父类获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see FireHydrantBlock
 * @see FireHydrantBollardBlock
 */
public class SiameseConnectionBlock extends FireHydrantBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public SiameseConnectionBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回消防三通连接器的选择箱（选中高亮轮廓），使用立柱预设，模拟连接器竖管。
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
     * 返回消防三通连接器的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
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