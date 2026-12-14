package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.shape.ShapeProvider;
import com.chinesecorebuilding.util.BlockUtil;
import net.minecraft.block.BlockState;

/**
 * 路灯杆方块（street_lamp_pole01）。
 * <p>
 * 街道照明立柱设施，继承 {@link ModelShapeStreetBlock}：碰撞箱 / 选择箱由模型 JSON
 * 自动计算（{@link ShapeProvider#ofModel()}），与渲染模型逐元素一致，
 * 并保留 4 向朝向、CUTOUT 渲染层与朝向绑定的渲染偏移能力。
 * </p>
 *
 * @see ModelShapeStreetBlock
 * @see ShapeProvider
 */
public class StreetLampPoleBlock extends ModelShapeStreetBlock {

    /** 路灯杆朝向绑定的 Z 轴偏移量（单位：格），向后收缩 -10 像素以贴合灯座 */
    private static final float POLE_Z_OFFSET = -BlockUtil.blockConstraint(10.0f);

    /** 按朝向索引的偏移量查找表，静态初始化一次构建，运行时 O(1) 读取。 */
    private static final float[][] FACING_OFFSETS = buildFacingOffsetTable(POLE_Z_OFFSET);

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public StreetLampPoleBlock(Settings settings) {
        super(settings);
    }

    /**
     * 返回朝向绑定的渲染偏移：路灯杆固定于灯座一侧，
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