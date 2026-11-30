package com.chinesecorebuilding.block.street;

/**
 * 路灯方块（street_lamp）。
 * <p>
 * 街道照明设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * 发光与贴图切换为待定功能，当前渲染静态模型（默认关闭状态）。
 * </p>
 *
 * @see StreetBlock
 */
public class StreetLampBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public StreetLampBlock(Settings settings) {
        super(settings);
    }
}