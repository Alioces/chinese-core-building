package com.chinesecorebuilding.block.street;

/**
 * 消防栓护柱方块（fire_hydrant_bollard）。
 * <p>
 * 独立街道防护设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class FireHydrantBollardBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public FireHydrantBollardBlock(Settings settings) {
        super(settings);
    }
}