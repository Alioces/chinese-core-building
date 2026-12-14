package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.shape.ShapeProvider;
import com.chinesecorebuilding.util.BlockUtil;
import net.minecraft.block.BlockState;

/**
 * 配电箱方块（electrical_box，含 01/02/03 三个变体）。
 * <p>
 * 三个变体共享同一类，模型资源分别对应
 * {@code block/electrical_box01.json}、{@code block/electrical_box02.json}、
 * {@code block/electrical_box03.json}。
 * 继承 {@link ModelShapeStreetBlock}：碰撞箱 / 选择箱由模型 JSON 自动计算（{@link ShapeProvider#ofModel()}），
 * 并保留 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 * <p>
 * 变体间可能差异仅是 Y 轴抬升量（如 03 抬升 4 像素），通过可选构造参数
 * {@link #ElectricalBoxBlock(Settings, float)} 按示例传入，00 变体使用
 * 无偏移默认构造即可。偏移仅作用于 Y 轴，与 {@code FACING} 朝向无关；
 * 形状变换已由基类 {@link #toFacingShape} 统一应用「旋转 + 偏移」，与渲染严格对齐。
 * </p>
 *
 * @see ModelShapeStreetBlock
 * @see ShapeProvider
 */
public class ElectricalBoxBlock extends ModelShapeStreetBlock {

    /** Y 轴抬升偏移量（单位：格），构造时由像素换算 */
    private final float yOffsetBlocks;

    /** 构造时预构建的偏移向量：[0, yOffsetBlocks, 0]，运行时直接返回，避免逐查询分配新数组。 */
    private final float[] offset;

    /**
     * 构造函数，默认无 Y 轴偏移。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public ElectricalBoxBlock(Settings settings) {
        this(settings, 0.0f);
    }

    /**
     * 构造函数，指定 Y 轴抬升偏移（像素）。
     *
     * @param settings     方块属性配置（材质、碰撞、硬度等）
     * @param yOffsetPixels Y 轴抬升偏移量（像素），正值向上
     */
    public ElectricalBoxBlock(Settings settings, float yOffsetPixels) {
        super(settings);
        this.yOffsetBlocks = BlockUtil.blockConstraint(yOffsetPixels);
        this.offset = new float[]{0, yOffsetBlocks, 0};
    }

    /**
     * 返回渲染偏移：配电箱按构造时指定的 Y 轴像素抬升，
     * 与 X/Z 方向无关，故所有朝向共用同一偏移。
     *
     * @param state 当前方块状态
     * @return 三维偏移向量 float[]{X, Y, Z}
     */
    @Override
    public float[] getOffset(BlockState state) {
        return offset;
    }
}