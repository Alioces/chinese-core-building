package com.chinesecorebuilding.block.street;

/**
 * 配电箱方块（electrical_box，含 01/02/03 三个变体）。
 * <p>
 * 三个变体共享同一类，模型资源分别对应
 * {@code block/electrical_box01.json}、{@code block/electrical_box02.json}、
 * {@code block/electrical_box03.json}。
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class ElectricalBoxBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public ElectricalBoxBlock(Settings settings) {
        super(settings);
    }
}