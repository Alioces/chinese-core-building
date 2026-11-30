package com.chinesecorebuilding.block.street;

/**
 * 太阳能板方块（solar_panel01）。
 * <p>
 * 街道新能源设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class SolarPanelBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public SolarPanelBlock(Settings settings) {
        super(settings);
    }
}