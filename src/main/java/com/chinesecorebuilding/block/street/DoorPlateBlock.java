package com.chinesecorebuilding.block.street;

/**
 * 门牌号方块。
 * <p>
 * 贴墙的装饰性方块，放置时面向玩家。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力。
 * </p>
 */
public class DoorPlateBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public DoorPlateBlock(Settings settings) {
        super(settings);
    }
}