package com.chinesecorebuilding.block.street;

/**
 * 盲道方块。
 * <p>
 * 有方向的街道地面方块，放置时面向玩家。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力。
 * </p>
 * <p>
 * 一个类注册 tactile_paving_tile01/02 两个实例，共用方块行为。
 * </p>
 */
public class TactilePavingBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public TactilePavingBlock(Settings settings) {
        super(settings);
    }
}