package com.chinesecorebuilding.block.street;

/**
 * 马路牙子方块。
 * <p>
 * 有方向的街道边缘方块，放置时面向玩家。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力。
 * </p>
 */
public class CurbBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public CurbBlock(Settings settings) {
        super(settings);
    }
}