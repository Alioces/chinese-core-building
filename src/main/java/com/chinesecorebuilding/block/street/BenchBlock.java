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
 * 长椅方块（轴向连接型）。
 * <p>
 * 带靠背与扶手的公园长椅，沿自身朝向左右两侧可首尾相连形成长排。
 * 继承 {@link AbstractLineConnectingBlock} 获得朝向（{@code FACING}）与左右连接
 * （{@code LEFT}/{@code RIGHT}）能力，并实现 {@link Layered} 声明 CUTOUT 渲染层
 * 以支持椅腿、扶手等镂空区域。
 * </p>
 * <p>
 * 资源命名约定：{@code bench01/bench02/bench03} 共享本类，模型变体通过
 * {@code @left}/{@code @right}/{@code @long} 后缀区分（导入时统一改为 {@code -} 连接符），
 * 分别对应「左侧连接」「右侧连接」「两侧连接」三种几何形态。
 * </p>
 *
 * @see AbstractLineConnectingBlock
 * @see Layered
 */
public class BenchBlock extends AbstractLineConnectingBlock implements Layered {

    /**
     * 构造函数，初始化朝向与左右连接状态。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public BenchBlock(Settings settings) {
        super(settings);
    }

    /**
     * 声明使用 CUTOUT 渲染层，支持椅腿、扶手等镂空区域。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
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