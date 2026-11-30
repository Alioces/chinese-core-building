package com.chinesecorebuilding.block.street;

/**
 * 绿化带护栏方块（green_belt_guardrail01）。
 * <p>
 * 街道绿化隔离设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class GreenBeltGuardrailBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public GreenBeltGuardrailBlock(Settings settings) {
        super(settings);
    }
}