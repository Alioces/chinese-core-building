package com.chinesecorebuilding.block.street;

/**
 * 电力杆横担方块（crossarm，含杆柱与横担组合模型）。
 * <p>
 * 与 {@link UtilityPoleBlock} 拆分为独立方块注册，crossarm01 / crossarm02 为同一类型的两个实例，
 * 模型资源分别对应 {@code block/crossarm01.json} 与 {@code block/crossarm02.json}。
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see UtilityPoleBlock
 * @see StreetBlock
 */
public class CrossarmBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public CrossarmBlock(Settings settings) {
        super(settings);
    }
}