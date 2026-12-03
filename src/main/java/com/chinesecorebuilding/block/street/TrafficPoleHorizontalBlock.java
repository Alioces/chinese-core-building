package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.util.BlockUtil;
import net.minecraft.block.BlockState;

/**
 * 交通信号灯横杆方块（traffic_pole_horizontal，含 01/02 两个变体）。
 * <p>
 * 两个变体共享同一类，模型资源分别对应
 * {@code block/traffic_pole_horizontal01.json} 与 {@code block/traffic_pole_horizontal02.json}。
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 *
 * @see StreetBlock
 */
public class TrafficPoleHorizontalBlock extends StreetBlock {

    /** 横杆朝向绑定的 Z 轴偏移量（单位：格），向外伸出 -10 像素以挂载到灯柱侧面 */
    private static final float BAR_Z_OFFSET = -BlockUtil.blockConstraint(10.0f);

    /** 按朝向索引的偏移量查找表，静态初始化一次构建，运行时 O(1) 读取。 */
    private static final float[][] FACING_OFFSETS = buildFacingOffsetTable(BAR_Z_OFFSET);

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public TrafficPoleHorizontalBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回朝向绑定的渲染偏移：横杆由灯柱侧面横向伸出，
     * 偏移方向随 {@code FACING} 旋转，保持在模型自身坐标系的 Z 轴后方。
     *
     * @param state 当前方块状态
     * @return 三维偏移向量 float[]{X, Y, Z}
     */
    @Override
    public float[] getOffset(BlockState state) {
        return FACING_OFFSETS[state.get(FACING).ordinal()];
    }
}