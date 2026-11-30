package com.chinesecorebuilding.block.street;

/**
 * 交通信号灯方块（traffic_light，含 01/02/04 三个变体）。
 * <p>
 * 三个变体共享同一类，模型资源分别对应
 * {@code block/traffic_light01.json}、{@code block/traffic_light02.json}、
 * {@code block/traffic_light04.json}。
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * 信号灯切换贴图为待定功能，当前渲染静态模型。
 * </p>
 *
 * @see StreetBlock
 */
public class TrafficLightBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public TrafficLightBlock(Settings settings) {
        super(settings);
    }
}