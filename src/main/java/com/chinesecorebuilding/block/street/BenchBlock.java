package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.AbstractLineConnectingBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Layered;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.math.Direction;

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
     * 放置时默认朝向玩家（靠背侧朝向玩家）。
     * <p>
     * 基接口 {@link com.chinesecorebuilding.block.properties.model.Directional#calculateDirection}
     * 返回玩家朝向的同方向（FACING = 玩家朝向），这会使靠背背对玩家。
     * 长椅语义相反：靠背应朝向玩家，故取玩家朝向的反方向。
     * </p>
     *
     * @param ctx 物品放置上下文，包含玩家朝向等信息
     * @return 玩家朝向的反方向
     */
    @Override
    public Direction calculateDirection(ItemPlacementContext ctx) {
        return super.calculateDirection(ctx).getOpposite();
    }
}