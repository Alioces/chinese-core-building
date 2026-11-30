package com.chinesecorebuilding.block.street;

/**
 * 告示板方块（notice_board_01）。
 * <p>
 * 街道信息告示设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class NoticeBoardBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public NoticeBoardBlock(Settings settings) {
        super(settings);
    }
}