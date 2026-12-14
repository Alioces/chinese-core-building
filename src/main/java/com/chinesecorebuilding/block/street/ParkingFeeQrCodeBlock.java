package com.chinesecorebuilding.block.street;

/**
 * 停车缴费二维码牌方块（parking_fee_qr_code）。
 * <p>
 * 街道收费管理标牌，继承 {@link ModelShapeStreetBlock}：碰撞箱 / 选择箱由模型 JSON
 * 自动计算（{@code ShapeProvider.ofModel()}），并保留 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see ModelShapeStreetBlock
 */
public class ParkingFeeQrCodeBlock extends ModelShapeStreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public ParkingFeeQrCodeBlock(Settings settings) {
        super(settings);
    }
}