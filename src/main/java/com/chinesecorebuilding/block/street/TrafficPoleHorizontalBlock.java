package com.chinesecorebuilding.block.street;

/**
 * 交通信号灯横杆方块（traffic_pole_horizontal，含 01/02 两个变体）。
 * <p>
 * 两个变体共享同一类，模型资源分别对应
 * {@code block/traffic_pole_horizontal01.json} 与 {@code block/traffic_pole_horizontal02.json}。
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class TrafficPoleHorizontalBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public TrafficPoleHorizontalBlock(Settings settings) {
        super(settings);
    }
}