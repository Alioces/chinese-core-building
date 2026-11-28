package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.AbstractLineConnectingBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Layered;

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
}