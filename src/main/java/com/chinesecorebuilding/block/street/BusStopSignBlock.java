package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.entity.ChineseCoreBuildingEntities;
import com.chinesecorebuilding.block.entity.TextBlockEntity;
import com.chinesecorebuilding.block.entity.TextLine;
import com.chinesecorebuilding.block.properties.GuiInteractive;
import com.chinesecorebuilding.block.properties.model.SignTextProvider;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * 公交站牌方块。
 * <p>
 * 公交站的站牌，支持多行文字编辑功能。
 * 与 {@link BusStopNoticeBoardBlock}（公交站公告牌）语义不同，独立注册为单独类。
 * </p>
 * <p>
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力，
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
 */
public class BusStopSignBlock extends StreetBlock
        implements GuiInteractive, BlockEntityProvider, SignTextProvider {

    /** 默认文字位置 X 分量（方块局部坐标，居中）。 */
    private static final double DEFAULT_TEXT_X = 0.5;

    /** 默认文字位置 Y 分量（方块局部坐标，中上方）。 */
    private static final double DEFAULT_TEXT_Y = 0.7;

    /** 默认文字位置 Z 分量（方块局部坐标，略外露）。 */
    private static final double DEFAULT_TEXT_Z = 1.01;

    /** 默认文字颜色：黑色（0x000000）。 */
    private static final int DEFAULT_TEXT_COLOR = 0x000000;

    /** 默认文字缩放：1.0（不缩放）。 */
    private static final float DEFAULT_TEXT_SCALE = 1.0f;

    /** 默认文字发光状态：关闭。 */
    private static final boolean DEFAULT_TEXT_GLOWING = false;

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
     * </p>
     *
     * @param pos   方块位置
     * @param state 方块状态
     * @return 已播种默认文字行的 TextBlockEntity
     */
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        TextBlockEntity entity = new TextBlockEntity(pos, state);
        entity.setLines(List.of(createDefaultLine()));
        return entity;
    }

    /**
     * 构建默认文字行，内容为空，外观用类内默认常量。
     *
     * @return 默认 TextLine 实例
     */
    private static TextLine createDefaultLine() {
        return TextLine.builder()
                .text(Text.literal(""))
                .position(DEFAULT_TEXT_X, DEFAULT_TEXT_Y, DEFAULT_TEXT_Z)
                .color(DEFAULT_TEXT_COLOR)
                .scale(DEFAULT_TEXT_SCALE)
                .glowing(DEFAULT_TEXT_GLOWING)
                .build();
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