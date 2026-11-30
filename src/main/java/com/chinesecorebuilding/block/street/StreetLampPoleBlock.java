package com.chinesecorebuilding.block.street;

/**
 * 路灯杆方块（street_lamp_pole01）。
 * <p>
 * 街道照明立柱设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class StreetLampPoleBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public StreetLampPoleBlock(Settings settings) {
        super(settings);
    }
}