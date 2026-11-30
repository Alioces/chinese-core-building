package com.chinesecorebuilding.block.street;

/**
 * 消防栓方块（fire_hydrant01）。
 * <p>
 * 独立消防设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class FireHydrantBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public FireHydrantBlock(Settings settings) {
        super(settings);
    }
}