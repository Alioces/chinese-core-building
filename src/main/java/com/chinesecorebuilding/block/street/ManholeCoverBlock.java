package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.CustomBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Layered;

/**
 * 井盖方块。
 * <p>
 * 纯地面装饰方块，无朝向、无交互。
 * 通过 {@link Layered} 声明 CUTOUT 渲染层以支持圆形镂空区域。
 * </p>
 * <p>
 * 一个类注册 manhole_cover01/02/03 三个实例，共用方块行为。
 * </p>
 *
 * @see Layered
 */
public class ManholeCoverBlock extends CustomBlock implements Layered {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public ManholeCoverBlock(Settings settings) {
        super(settings);
    }

    /**
     * 声明使用 CUTOUT 渲染层，支持圆形镂空区域。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
    }
}