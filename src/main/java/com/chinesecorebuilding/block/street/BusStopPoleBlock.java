package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.AbstractLineConnectingBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Layered;
import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 公交站柱方块（轴向连接型）。
 * <p>
 * 公交站的支撑立柱，沿自身朝向左右两侧可相连。
 * 继承 {@link AbstractLineConnectingBlock} 获得朝向（{@code FACING}）与左右连接
 * （{@code LEFT}/{@code RIGHT}）能力，并实现 {@link Layered} 声明 CUTOUT 渲染层
 * 以支持镂空区域。
 * </p>
 * <p>
 * 与长椅不同，公交站柱没有「两侧都连接」的中间段（{@code @long}）模型变体，
 * 仅存在 {@code @left}/{@code @right} 两种连接变体；连接逻辑由地基类统一提供，
 * 模型差异在资源层（blockstate 只枚举实际存在的变体）体现。
 * </p>
 *
 * @see AbstractLineConnectingBlock
 * @see Layered
 */
public class BusStopPoleBlock extends AbstractLineConnectingBlock implements Layered {

    /**
     * 构造函数，初始化朝向与左右连接状态。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public BusStopPoleBlock(Settings settings) {
        super(settings);
    }

    /**
     * 声明使用 CUTOUT 渲染层，支持镂空区域。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
    }

    /**
     * 返回公交站柱的选择箱（选中高亮轮廓），使用立柱预设，模拟柱体。
     * <p>
     * 立柱为关于 Y 轴对称的柱体，不随 {@code FACING} 朝向变化，
     * 故各朝向共用同一预设体素形状。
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
     * 返回公交站柱的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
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