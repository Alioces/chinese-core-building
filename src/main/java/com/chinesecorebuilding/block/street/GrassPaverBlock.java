package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.CustomBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Layered;

/**
 * 植草砖方块。
 * <p>
 * 纯地面装饰方块，无朝向、无交互。
 * 通过 {@link Layered} 声明 CUTOUT 渲染层以支持草叶镂空区域。
 * </p>
 *
 * @see Layered
 */
public class GrassPaverBlock extends CustomBlock implements Layered {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public GrassPaverBlock(Settings settings) {
        super(settings);
    }

    /**
     * 声明使用 CUTOUT 渲染层，支持草叶镂空区域。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
    }
}