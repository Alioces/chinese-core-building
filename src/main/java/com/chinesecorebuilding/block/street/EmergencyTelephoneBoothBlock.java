package com.chinesecorebuilding.block.street;

/**
 * 应急电话亭方块（emergency_telephone_booth）。
 * <p>
 * 独立街道应急设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class EmergencyTelephoneBoothBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public EmergencyTelephoneBoothBlock(Settings settings) {
        super(settings);
    }
}