package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.RenderLayerType;
import net.minecraft.block.BlockState;

/**
 * 公交站顶棚支架方块。
 * <p>
 * 公交站屋顶的支撑结构，具有 Z=-16 像素的渲染偏移。
 * 与 {@link BusStopRoofBlock}（公交站顶棚）语义不同，独立注册为单独类，
 * 即使两者的 offset 逻辑完全相同。
 * </p>
 *
 * @see BusStopRoofBlock
 */
public class BusStopRoofBracketBlock extends StreetBlock {

    /** 支架的 Z 轴偏移量（单位：方块），-16 像素 */
    private static final float BRACKET_OFFSET = -1.0f;

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public BusStopRoofBracketBlock(Settings settings) {
        super(settings);
    }

    /**
     * 根据朝向返回渲染偏移，Z 分量始终为 -1.0 方块。
     *
     * @param state 当前方块状态
     * @return 三维偏移向量 float[]{X, Y, Z}
     */
    @Override
    public float[] getOffset(BlockState state) {
        return switch (state.get(FACING)) {
            case SOUTH -> new float[]{0, 0, BRACKET_OFFSET};
            case NORTH -> new float[]{0, 0, -BRACKET_OFFSET};
            case EAST  -> new float[]{-BRACKET_OFFSET, 0, 0};
            case WEST  -> new float[]{BRACKET_OFFSET, 0, 0};
            default    -> new float[]{0, 0, 0};
        };
    }

    /**
     * 声明使用 CUTOUT 渲染层。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
    }
}