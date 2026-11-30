package com.chinesecorebuilding.block.street;

import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.math.Direction;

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

    /**
     * 放置时默认朝向玩家（靠背侧朝向玩家）。
     * <p>
     * 与 {@link BenchBlock} 的语义一致：长椅的靠背应朝向玩家，
     * 基接口默认返回玩家朝向的同方向会使靠背背对玩家，故取反方向。
     * </p>
     *
     * @param ctx 物品放置上下文，包含玩家朝向等信息
     * @return 玩家朝向的反方向
     */
    @Override
    public Direction calculateDirection(ItemPlacementContext ctx) {
        return super.calculateDirection(ctx).getOpposite();
    }
}