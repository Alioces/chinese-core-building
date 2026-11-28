package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.RenderLayerType;
import net.minecraft.block.BlockState;

/**
 * 公交站顶棚方块。
 * <p>
 * 公交站的屋顶结构，具有 Z=-16 像素的渲染偏移。
 * 继承 {@link StreetBlock} 获得 Directional + Layered 能力，
 * 同时覆写 {@link #getOffset} 提供朝向绑定的偏移计算。
 * </p>
 * <p>
 * Z 偏移量 -16 像素（-1.0 方块单位），
 * 使屋顶模型从方块中心向后偏移以覆盖公交站完整范围。
 * </p>
 */
public class BusStopRoofBlock extends StreetBlock {

    /** 顶棚的 Z 轴偏移量（单位：方块），-16 像素 */
    private static final float ROOF_OFFSET = -1.0f;

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public BusStopRoofBlock(Settings settings) {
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
            case SOUTH -> new float[]{0, 0, ROOF_OFFSET};
            case NORTH -> new float[]{0, 0, -ROOF_OFFSET};
            case EAST  -> new float[]{-ROOF_OFFSET, 0, 0};
            case WEST  -> new float[]{ROOF_OFFSET, 0, 0};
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