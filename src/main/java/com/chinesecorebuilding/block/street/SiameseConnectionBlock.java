package com.chinesecorebuilding.block.street;

/**
 * 消防三通连接器方块（siamese_connection）。
 * <p>
 * 消防供水设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class SiameseConnectionBlock extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public SiameseConnectionBlock(Settings settings) {
        super(settings);
    }
}