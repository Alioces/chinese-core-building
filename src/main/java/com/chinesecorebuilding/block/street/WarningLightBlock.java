package com.chinesecorebuilding.block.street;

/**
 * 警示灯方块。
 * <p>
 * 当前阶段只接入静态模型（渲染为常亮的 warninglight-off 贴图）并注册为街道设施；
 * 发光与 off/open 贴图切换属于待定功能，后续实现。
 * </p>
 * <p>
 * 已具备 {@link StreetBlock} 提供的能力：{@code Directional}（4 向朝向）、
 * {@code Layered}（CUTOUT 渲染层）与 {@code Offset}（渲染偏移）。
 * </p>
 *
 * @see StreetBlock
 */
public class WarningLightBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public WarningLightBlock(Settings settings) {
        super(settings);
    }
}