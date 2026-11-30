package com.chinesecorebuilding.block.street;

/**
 * 电力杆柱方块（utility_pole）。
 * <p>
 * 横向横担已拆分为独立的 {@link CrossarmBlock}，本类仅表示单根杆柱；
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * 放置时默认面向玩家。
 * </p>
 *
 * @see CrossarmBlock
 * @see StreetBlock
 */
public class UtilityPoleBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public UtilityPoleBlock(Settings settings) {
        super(settings);
    }
}