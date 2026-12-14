package com.chinesecorebuilding.block.street;

/**
 * 马路牙子方块。
 * <p>
 * 有方向的街道边缘方块，放置时面向玩家。
 * 继承 {@link ModelShapeStreetBlock}：碰撞箱 / 选择箱由模型 JSON 自动计算
 * （{@code ShapeProvider.ofModel()}），与渲染模型逐元素一致，
 * 同时获得 Directional + Layered + Offset 默认能力。
 * </p>
 *
 * @see ModelShapeStreetBlock
 */
public class CurbBlock extends ModelShapeStreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public CurbBlock(Settings settings) {
        super(settings);
    }
}