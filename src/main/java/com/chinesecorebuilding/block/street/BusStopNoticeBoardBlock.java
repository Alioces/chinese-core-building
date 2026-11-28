package com.chinesecorebuilding.block.street;

/**
 * 公交站公告牌方块。
 * <p>
 * 公交站的装饰性公告牌，放置时面向玩家。
 * 与 {@link BusStopSignBlock}（公交站牌）语义不同，独立注册为单独类。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力。
 * </p>
 *
 * @see BusStopSignBlock
 */
public class BusStopNoticeBoardBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public BusStopNoticeBoardBlock(Settings settings) {
        super(settings);
    }
}