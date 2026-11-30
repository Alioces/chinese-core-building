package com.chinesecorebuilding.block.street;

/**
 * 交通信号灯杆方块（traffic_pole）。
 * <p>
 * 交通信号设施立柱，独立于信号灯本体，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class TrafficPoleBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public TrafficPoleBlock(Settings settings) {
        super(settings);
    }
}