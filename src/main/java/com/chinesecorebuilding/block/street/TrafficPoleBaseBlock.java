package com.chinesecorebuilding.block.street;

/**
 * 交通信号灯杆底座方块（traffic_pole_base01）。
 * <p>
 * 交通信号设施立柱底座，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class TrafficPoleBaseBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public TrafficPoleBaseBlock(Settings settings) {
        super(settings);
    }
}