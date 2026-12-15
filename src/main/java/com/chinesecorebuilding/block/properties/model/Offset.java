package com.chinesecorebuilding.block.properties.model;

import net.minecraft.block.BlockState;

/**
 * 可朝向偏移方块标识接口。
 * <p>
 * 标识方块需要根据当前朝向对渲染模型应用位置偏移。
 * 偏移的具体方向和距离由实现类通过 {@link #getOffset} 方法自行定义，
 * 客户端渲染插件 {@code OffsetBakedModel} 仅调用该接口获取偏移值，
 * 不硬编码任何偏移映射，遵循开闭原则。
 * </p>
 * <p>
 * 使用方式（零分配约定）：
 * <pre>
 * public class MyBlock extends CustomBlock implements Directional, Offset {
 *     static final float OFFSET = BlockUtil.blockConstraint(3.5f);
 *     // 预构建按朝向索引的偏移查找表（索引 = Direction.ordinal()），运行时零分配
 *     static final float[][] FACING_OFFSETS = {
 *             // DOWN, UP, NORTH, SOUTH, EAST, WEST
 *             ZERO_OFFSET, ZERO_OFFSET,
 *             new float[]{0, 0, -OFFSET},
 *             new float[]{0, 0,  OFFSET},
 *             new float[]{-OFFSET, 0, 0},
 *             new float[]{ OFFSET, 0, 0},
 *     };
 *     &#64;Override
 *     public float[] getOffset(BlockState state) {
 *         return FACING_OFFSETS[state.get(FACING).ordinal()];
 *     }
 * }
 * </pre>
 * <p>
 * 偏移查找表为静态不可变数据，一次性构建后只读共享，禁止在 {@code getOffset} 中每次调用 new 数组
 * （该方法处于渲染热路径，逐查询分配会引发 GC 压力与掉刻）。
 * </p>
 * <p>
 * 偏移只由方块状态决定：需要"按下方的方块类型判定"的偏移（如消防栓护柱下沉），
 * 由方块在放置 / 邻居更新时把判定结果写入自身状态属性，{@code getOffset} 仅按状态读取，
 * 不得依赖渲染期世界查询（保持接口纯净、渲染热路径零世界依赖）。
 * </p>
 *
 * @see Directional
 * @see com.chinesecorebuilding.client.model.postProcessing.OffsetBakedModel
 */
public interface Offset extends ModelWorldTransformer {

    /** 共享的零偏移常量：消费端只读，替换逐查询分配新数组。 */
    float[] ZERO_OFFSET = new float[]{0, 0, 0};

    /**
     * 根据方块状态计算渲染偏移量。
     * <p>
     * 返回一个长度为 3 的 float 数组：{@code {dx, dy, dz}}，
     * 分别表示 X 轴、Y 轴和 Z 轴的偏移量（单位：格）。
     * </p>
     * <p>
     * 实现类应根据方块状态中的朝向属性（如 {@code FACING}）计算偏移方向和距离。
     * 不同方块可定义不同的偏移量和偏移逻辑。
     * </p>
     *
     * @param state 当前方块状态
     * @return 偏移量数组 {@code {dx, dy, dz}}，默认返回共享常量 {@link #ZERO_OFFSET}（不偏移）
     */
    default float[] getOffset(BlockState state) {
        return ZERO_OFFSET;
    }
}