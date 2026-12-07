package com.chinesecorebuilding.util.text;

import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * 文字样式预设：文字功能体系中所有外观默认值的<b>单一数据源</b>。
 * <p>
 * 与碰撞箱的几何预设 {@code ShapePreset}（{@code util/shape}）同构：
 * 原先"默认字体、默认颜色、默认缩放"等写死值散落在数据层（{@code TextLine}）、
 * 方块播种逻辑（{@code RoadSignsBlock}、{@code BusStopSignBlock}、
 * {@code SimpleTextSignBlock}）与 GUI（{@code BaseSingleLineTextScreen}、
 * {@code AbstractTextScreen}）等 <b>多个模块</b>，每处各自定义一份颜色/缩放常量，
 * 一旦需要全局调整（如统一字体、更换默认颜色）就要逐个文件手动修改。
 * </p>
 * <p>
 * 本类将上述全部外观默认值收敛到一处：方块播种、GUI 兜底、渲染器全部改为引用
 * 这里的常量。修改默认外观时只需调整本类，实现"改一个字体、换一个颜色，不再到处改"。
 * </p>
 * <p>
 * 常量语义区分：
 * <ul>
 *   <li>「默认」（{@code DEFAULT_*}）— 玩家新建文字行、方块播种时使用的正常外观值；</li>
 *   <li>「兜底」（{@code FALLBACK_COLOR}）— 数据缺失 / 输入解析失败时的安全值；</li>
 *   <li>「渲染」（{@code RENDER_*} / {@code GLOW_} / {@code OPAQUE_}）— 世界内渲染相关参数。</li>
 * </ul>
 * </p>
 *
 * @see com.chinesecorebuilding.block.entity.TextLine
 * @see com.chinesecorebuilding.util.shape.ShapePreset
 */
public final class TextStylePreset {

    private TextStylePreset() {}

    /**
     * 默认文字字体。
     * <p>
     * 修改此值即可全局切换文字渲染使用的字体（例如换成自带的资源包字体），
     * 渲染器 {@code TextDecorator} 会通过 {@link #applyDefaultFont} 统一套用。
     * </p>
     */
    public static final Identifier DEFAULT_FONT = Identifier.of("minecraft", "default");

    /**
     * 默认文字颜色：黑色（0x000000）。
     * <p>
     * 方块播种、GUI 新建文字行的正常默认外观，模拟真实路牌的印刷黑色。
     * </p>
     */
    public static final int DEFAULT_COLOR = 0x000000;

    /**
     * 兜底文字颜色：灰色（0xFF808080）。
     * <p>
     * 当数据缺失或颜色输入解析失败时使用的安全值。灰色在深色与浅色表面上均可见，
     * 避免解析失败导致整行文字不可读。
     * </p>
     */
    public static final int FALLBACK_COLOR = 0xFF808080;

    /**
     * 不透明 alpha 掩码（0xFF000000）。
     * <p>
     * 将 0xRRGGBB 提升为完全不透明的 0xFFRRGGBB 时使用，见
     * {@code AbstractTextScreen.saveEditToIndex} 的颜色解析与
     * {@code TextDecorator} 的描边色构建。
     * </p>
     */
    public static final int OPAQUE_MASK = 0xFF000000;

    /** 默认文字缩放：1.0（不缩放）。 */
    public static final float DEFAULT_SCALE = 1.0f;

    /**
     * 默认文字位置：+Z 面前方 (0.5, 0.6, 1.01)。
     * <p>
     * 表示文字行默认显示在方块 +Z 面的前方，避免与方块模型发生 Z-fighting。
     * Z=1.01 让文字略微浮出方块表面，确保可见性。坐标范围为 0~1+，相对于方块局部空间。
     * </p>
     */
    public static final Vec3d DEFAULT_POSITION = new Vec3d(0.5, 0.6, 1.01);

    /**
     * 多行文字垂直行距：0.16 ≈ 字高。
     * <p>
     * 文字以 8px 字高按 {@link #RENDER_SCALE_FACTOR} 渲染时占约 0.16 方块高度，
     * 因此行距取 0.16 恰好让相邻两行紧贴而不重叠。
     * 新行默认位置按 {@code 基准Y - index * LINE_SPACING} 逐行向下堆叠。
     * </p>
     */
    public static final double LINE_SPACING = 0.16;

    /** 默认发光状态：关闭。 */
    public static final boolean DEFAULT_GLOWING = false;

    /**
     * 世界内渲染缩放因子：0.02 ≈ 1px/16单位。
     * <p>
     * {@code TextRenderer} 以"像素宽"输出字形，而方块空间以格为单位，
     * 乘以该因子将像素坐标换算到约 0.02 格 = 1 纹理像素。
     * </p>
     */
    public static final float RENDER_SCALE_FACTOR = 0.02f;

    /** 发光文字强制使用的满亮度（绕过方块实际光照，实现自发光）。 */
    public static final int GLOW_LIGHT_LEVEL = 0xFFFF;

    /**
     * 是否渲染文字投影（shadow）。
     * <p>
     * 路标文字是贴在板面上的"印刷字"，投影会在浅色板面上形成深色描边，
     * 既降低可读性又与真实路牌观感不符；默认关闭。
     * </p>
     */
    public static final boolean RENDER_SHADOW = false;

    /**
     * 为文字文本套用默认字体。
     * <p>
     * 渲染器 {@code renderSingleLine} 对每一行渲染前调用，统一把字体配置到文本样式上。
     * </p>
     * <p>
     * <b>注意</b>：当前文字体系不生成携带自定义字体的富文本（NBT 中均为纯字符串），
     * 因此此处无条件覆盖字体不会破坏已有内容。若未来支持按行独立指定字体，
     * 应改为"仅当文本样式未显式声明字体时才套用"。
     * </p>
     *
     * @param text 原始文字文本（不可为 null）
     * @return 已应用默认字体的新文本实例
     */
    public static Text applyDefaultFont(Text text) {
        return text.copy().setStyle(text.getStyle().withFont(DEFAULT_FONT));
    }
}