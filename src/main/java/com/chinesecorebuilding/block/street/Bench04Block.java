package com.chinesecorebuilding.block.street;

/**
 * 长椅04方块（简单长椅，无连接特性）。
 * <p>
 * 与 {@link BenchBlock}（可首尾相连的长椅）不同，本方块是不可连接的独立长椅，
 * 无 {@code @left}/{@code @right}/{@code @long} 连接变体。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力即可。
 * </p>
 *
 * @see BenchBlock
 * @see StreetBlock
 */
public class Bench04Block extends StreetBlock {

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public Bench04Block(Settings settings) {
        super(settings);
    }
}