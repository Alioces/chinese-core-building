package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.entity.ChineseCoreBuildingEntities;
import com.chinesecorebuilding.block.entity.TextBlockEntity;
import com.chinesecorebuilding.block.properties.GuiInteractive;
import com.chinesecorebuilding.block.properties.model.SignTextProvider;
import com.chinesecorebuilding.util.text.TextStylePreset;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * 公交站牌方块。
 * <p>
 * 公交站的站牌，支持多行文字编辑功能。
 * 与 {@link BusStopNoticeBoardBlock}（公交站公告牌）语义不同，独立注册为单独类。
 * </p>
 * <p>
 * 继承 {@link ModelShapeStreetBlock} 获得 Directional + Layered + Offset 默认能力，
 * 碰撞箱 / 选择箱由模型 JSON 自动计算（{@code ShapeProvider.ofModel()}），
 * 额外实现文字编辑相关接口：
 * <ul>
 *   <li>{@link GuiInteractive} — 右键打开多行编辑 GUI</li>
 *   <li>{@link BlockEntityProvider} — 提供 TextBlockEntity</li>
 *   <li>{@link SignTextProvider} — 文字层渲染</li>
 * </ul>
 * </p>
 * <p>
 * 复用 {@link ChineseCoreBuildingEntities#TEXT_BLOCK_ENTITY_TYPE}，
 * 播种一行默认空文字以简化 GUI 初始化。
 * </p>
 *
 * @see GuiInteractive
 * @see SignTextProvider
 * @see TextBlockEntity
 * @see ModelShapeStreetBlock
 */
public class BusStopSignBlock extends ModelShapeStreetBlock
        implements GuiInteractive, BlockEntityProvider, SignTextProvider {

    /** 默认文字位置 X 分量（方块局部坐标，居中）。 */
    private static final double DEFAULT_TEXT_X = 0.5;

    /** 默认文字位置 Y 分量（方块局部坐标，中上方）。 */
    private static final double DEFAULT_TEXT_Y = 0.7;

    /**
     * 默认文字位置 Z 分量（方块局部坐标，贴合站牌版面）。
     * <p>
     * z 值限定为 0.3：公交站牌文字应贴合板面所在深度，避免文字悬在方块
     * 外侧（默认文字的 x/y 分量不做限定，仍按 {@link #getDefaultLinePosition}
     * 的既有基准堆叠）。
     * <b>注意</b>：位置属于方块专属几何布局，不纳入全局样式预设
     * {@link TextStylePreset}；颜色、缩放、发光的默认值统一委托该预设。
     * </p>
     */
    private static final double DEFAULT_TEXT_Z = 0.3;

    /**
     * 构造函数。
     *
     * @param settings 方块属性配置
     */
    public BusStopSignBlock(Settings settings) {
        super(settings);
    }

    /**
     * 创建 TextBlockEntity 实例，并播种一行默认文字。
     * <p>
     * 播种初始行使 GUI 打开时直接沿用默认位置，
     * 玩家无需手动输入坐标即可开始编辑。
     * 默认行统一通过 {@link #getDefaultLineFor(BlockState, int)} 行工厂创建，
     * 与 GUI 补空行 / 新增行保持三端同源。
     * </p>
     *
     * @param pos   方块位置
     * @param state 方块状态
     * @return 已播种默认文字行的 TextBlockEntity
     */
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        TextBlockEntity entity = new TextBlockEntity(pos, state);
        entity.setLines(List.of(getDefaultLineFor(state, 0)));
        return entity;
    }

    /**
     * 计算默认行位置：以方块专属基准 (0.5, 0.7, 0.3) 为起点，
     * 多行时按 {@link TextStylePreset#LINE_SPACING} 逐行向下堆叠。
     * <p>
     * 位置属于方块专属几何布局，不纳入全局样式预设；颜色、缩放、发光委托预设。
     * z 分量限定为 {@link #DEFAULT_TEXT_Z}（0.3），x/y 不做限定。
     * </p>
     *
     * @param state 方块状态（本类默认位置不依赖状态属性）
     * @param index 行索引
     * @return 该行默认位置
     */
    @Override
    public Vec3d getDefaultLinePosition(BlockState state, int index) {
        return new Vec3d(DEFAULT_TEXT_X,
                DEFAULT_TEXT_Y - index * TextStylePreset.LINE_SPACING,
                DEFAULT_TEXT_Z);
    }

    /**
     * 复用公共文字 BlockEntity 类型。
     *
     * @return {@link ChineseCoreBuildingEntities#TEXT_BLOCK_ENTITY_TYPE}
     */
    @Override
    public BlockEntityType<? extends TextBlockEntity> getBlockEntityType() {
        return ChineseCoreBuildingEntities.TEXT_BLOCK_ENTITY_TYPE;
    }

    /**
     * 标识此方块使用多行文字编辑界面。
     *
     * @return {@link GuiInteractive#GUI_TYPE_MULTI_LINE}
     */
    @Override
    public String getGuiType() {
        return GuiInteractive.GUI_TYPE_MULTI_LINE;
    }
}