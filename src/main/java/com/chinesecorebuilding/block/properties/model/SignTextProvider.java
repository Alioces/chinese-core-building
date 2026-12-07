package com.chinesecorebuilding.block.properties.model;

import com.chinesecorebuilding.block.entity.TextBlockEntity;
import com.chinesecorebuilding.block.entity.TextLine;
import com.chinesecorebuilding.util.text.TextDefaultLineCache;
import com.chinesecorebuilding.util.text.TextStylePreset;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * 文字层能力接口。
 * <p>
 * 标识方块需要在渲染时叠加可自定义文字层。
 * 实现类通常同时实现 {@link BlockEntityProvider}。
 * </p>
 * <p>
 * 本接口是公共文字功能基础设施的核心，任何需要文字渲染功能的方块都应实现此接口。
 * 实现后，方块将自动获得：
 * <ul>
 *   <li>文字层的渲染能力（由 {@code TextBlockRenderer} 负责）</li>
 *   <li>GUI 编辑能力（由 {@link GuiInteractive} 配合使用）</li>
 *   <li>网络同步能力（由 {@link com.chinesecorebuilding.network.TextBlockService} 负责）</li>
 * </ul>
 * </p>
 *
 * <h3>能力接口体系</h3>
 * <pre>
 * Rotatable              → 声明旋转能力   → RotationBakedModel 读取
 *   └─ Directional       → 特化为 4 方向  → RotationBakedModel 读取
 * Offset                 → 声明偏移能力   → OffsetBakedModel 读取
 * Layered                → 声明渲染层类型 → 渲染管线读取
 * <b>SignTextProvider</b> → 声明文字层     → TextBlockRenderer 读取
 * </pre>
 *
 * <h3>扩展方式（开闭原则）</h3>
 * <p>
 * 新增一种"渲染层"能力 = 新增一个接口 + 新增一个渲染处理器，
 * 不修改既有接口和处理器的逻辑。
 * </p>
 */
public interface SignTextProvider extends ModelBakeDecorator {

    @Override
    BlockEntityType<? extends TextBlockEntity> getBlockEntityType();

    /**
     * 返回文字渲染器类型标识。
     * <p>
     * 所有实现 SignTextProvider 的方块共享同一个文字渲染器。
     * 返回固定字符串标识 "text"，客户端根据此标识查找对应的渲染器工厂。
     * </p>
     * <p>
     * 使用字符串标识而非直接引用，避免 main 源集引用客户端类，
     * 保持编译隔离。方块实现此接口即自动获得文字渲染能力。
     * </p>
     *
     * @return 渲染器类型标识 "text"
     */
    @Override
    default String getRendererTypeId() {
        return "text";
    }

    /**
     * 在指定世界和位置查找此类型的 BlockEntity。
     *
     * @param world 世界对象
     * @param pos   方块位置
     * @return 匹配的 TextBlockEntity，或 null（位置为空、类型不符、世界为 null）
     */
    default TextBlockEntity getSignEntity(World world, BlockPos pos) {
        if (world == null || pos == null) return null;
        var entity = world.getBlockEntity(pos);
        if (entity != null && entity.getType() == getBlockEntityType()) {
            return (TextBlockEntity) entity;
        }
        return null;
    }

    /**
     * 获取指定位置 TextBlockEntity 的所有文字行。
     *
     * @param world 世界对象
     * @param pos   方块位置
     * @return 文字行不可变列表；方块不存在时返回 {@link List#of()}（空列表）
     */
    default List<TextLine> getTextLines(World world, BlockPos pos) {
        TextBlockEntity e = getSignEntity(world, pos);
        return e != null ? e.getLines() : List.of();
    }

    /**
     * 获取指定位置 TextBlockEntity 的文字行数量。
     *
     * @param world 世界对象
     * @param pos   方块位置
     * @return 文字行数量；方块不存在时返回 0
     */
    default int getTextLineCount(World world, BlockPos pos) {
        TextBlockEntity e = getSignEntity(world, pos);
        return e != null ? e.getLineCount() : 0;
    }

    // ==================== 默认行工厂 ====================

    /**
     * 获取指定索引处的默认文字行（带单次计算缓存）。
     * <p>
     * 这是<b>方块播种、GUI 补空行、GUI 新增行三端统一的默认行入口</b>：
     * 三处都调用本方法，从结构上消除"GUI 新增行位置重叠 / 与播种位置不一致"的问题。
     * </p>
     * <p>
     * <b>只允许计算一次</b>：同一 {@code (state, index)} 的默认行通过
     * {@link TextDefaultLineCache} 缓存，首次调用执行 {@link #createDefaultLine(BlockState, int)}
     * 后，后续调用直接复用缓存结果，绝不重复计算。
     * </p>
     *
     * @param state 方块状态（默认位置可能依赖朝向等属性）
     * @param index 行索引（多行时以此决定逐行堆叠位置）
     * @return 默认文字行（同一 state+index 仅首次真实计算）
     */
    default TextLine getDefaultLineFor(BlockState state, int index) {
        return TextDefaultLineCache.getOrCompute(this, state, index);
    }

    /**
     * 构建指定索引的默认文字行（真正的一次性计算逻辑）。
     * <p>
     * 样式参数（颜色、缩放、发光、文本）统一委托全局 {@link TextStylePreset}，
     * 位置委托 {@link #getDefaultLinePosition(BlockState, int)}。
     * 实现类一般<b>无需覆写本方法</b>；需要自定义默认值时只覆写位置方法即可，
     * 保持"几何层与样式层分离"。
     * </p>
     *
     * @param state 方块状态
     * @param index 行索引
     * @return 新的默认 TextLine
     */
    default TextLine createDefaultLine(BlockState state, int index) {
        return TextLine.builder()
                .text(Text.literal(""))
                .position(getDefaultLinePosition(state, index))
                .color(TextStylePreset.DEFAULT_COLOR)
                .scale(TextStylePreset.DEFAULT_SCALE)
                .glowing(TextStylePreset.DEFAULT_GLOWING)
                .build();
    }

    /**
     * 计算指定索引的默认行位置。
     * <p>
     * 默认实现：以全局 {@link TextStylePreset#DEFAULT_POSITION} 为基准，
     * 多行时按 {@link TextStylePreset#LINE_SPACING} 逐行向下堆叠
     * （{@code baseY - index * LINE_SPACING}）。
     * </p>
     * <p>
     * <b>位置属于方块专属几何布局</b>（不同型号板面不同），因此本方法是
     * 各文字方块唯一需要覆写的默认值入口；样式仍全部委托全局预设。
     * </p>
     *
     * @param state 方块状态（朝向等可能影响板面朝向）
     * @param index 行索引
     * @return 该行默认位置
     */
    default Vec3d getDefaultLinePosition(BlockState state, int index) {
        Vec3d base = TextStylePreset.DEFAULT_POSITION;
        return new Vec3d(base.x, base.y - index * TextStylePreset.LINE_SPACING, base.z);
    }
}