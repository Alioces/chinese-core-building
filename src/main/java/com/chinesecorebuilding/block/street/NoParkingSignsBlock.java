package com.chinesecorebuilding.block.street;

/**
 * 禁止停车标牌方块（no_parking_signs）。
 * <p>
 * 街道停车管理标牌，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class NoParkingSignsBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public NoParkingSignsBlock(Settings settings) {
        super(settings);
    }
}