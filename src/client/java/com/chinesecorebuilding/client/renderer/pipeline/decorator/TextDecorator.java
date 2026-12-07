package com.chinesecorebuilding.client.renderer.pipeline.decorator;

import com.chinesecorebuilding.block.entity.TextBlockEntity;
import com.chinesecorebuilding.block.entity.TextLine;
import com.chinesecorebuilding.block.properties.model.SignTextProvider;
import com.chinesecorebuilding.client.renderer.pipeline.api.BakedModelDecorator;
import com.chinesecorebuilding.client.renderer.pipeline.api.BlockEntityDecorator;
import com.chinesecorebuilding.client.renderer.pipeline.api.UnifiedRenderDecorator;
import com.chinesecorebuilding.client.renderer.pipeline.context.BakedModelContext;
import com.chinesecorebuilding.client.renderer.pipeline.context.BlockEntityRendererContext;
import com.chinesecorebuilding.util.text.TextStylePreset;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 文字装饰器实现。
 * <p>
 * 统一处理 BakedModel 和 BlockEntityRenderer 的文字渲染。
 * </p>
 * <p>
 * <b>当前限制：</b>文字数据存储在 TextBlockEntity 中（每个方块实例独有），
 * 无法在 BakedModel 静态烘焙阶段注入。因此 BakedModel 管线中此装饰器仅代理原始模型，
 * 实际文字渲染仍在 BlockEntityRenderer 管线中执行。
 * </p>
 * <p>
 * <b>未来演进：</b>当 Fabric Renderer API 支持动态贴图注入 RenderContext 时，
 * 可升级为在 emitBlockQuads 运行时动态渲染文字到 FrameBuffer，
 * 然后生成带 UV 的 BakedQuad 注入 RenderContext。
 * </p>
 */
public class TextDecorator implements BakedModelDecorator<Void>, BlockEntityDecorator<Void> {

    /**
     * Minecraft 字体渲染器。
     * <p>
     * 可以为 null（表示尚未初始化），
     * 此时会通过 {@link #rendererFactory} 延迟获取。
     * </p>
     */
    private TextRenderer textRenderer;

    /**
     * 字体渲染器延迟工厂。
     * <p>
     * 当 {@link #textRenderer} 为 null 时通过此工厂获取实例。
     * 调用方可注入自定义工厂（例如在构造函数中 MinecraftClient 尚未就绪时）。
     * </p>
     */
    private java.util.function.Supplier<TextRenderer> rendererFactory;

    /**
     * 派生文本缓存初始容量。
     * <p>
     * 仅在首次插入时用于 {@link LinkedHashMap} 的桶分配，不设精确保值即可。
     * </p>
     */
    private static final int CACHE_INITIAL_CAPACITY = 16;

    /** 派生文本缓存负载因子（JDK 默认值，0.75 在时间与空间上平衡）。 */
    private static final float CACHE_LOAD_FACTOR = 0.75f;

    /**
     * 派生文本缓存最大条目数。
     * <p>
     * 文本内容 -> 渲染中间产物（套字体后的 Text、发光排版结果）的缓存上限。
     * 设为 128 个条目：路标文字为"高复用低频改"数据，同屏重复方块共享同一文本，
     * 此容量足以覆盖常见场景，同时防止无限增长。
     * </p>
     */
    private static final int MAX_DERIVED_TEXT_CACHE_SIZE = 128;

    /**
     * 套用默认字体结果缓存：原始文本 -> 已套用 {@link TextStylePreset#DEFAULT_FONT} 的文本。
     * <p>
     * 原实现每帧每行调用 {@code text.copy()} + {@code setStyle} 生成新 Text 实例，
     * 是单帧分配的主要来源。套用结果仅依赖文本内容与样式（两者均不可变），
     * 跨帧结果稳定，故按内容缓存、内容相同的文本跨方块共享。
     * </p>
     */
    private final Map<Text, Text> defaultFontResultCache = newLruCache();

    /**
     * 发光文字排版结果缓存：套字体后的文本 -> 完整排版结果（单段 OrderedText）。
     * <p>
     * 原实现每帧每行执行 {@code renderer.wrapLines(text, Integer.MAX_VALUE)} 完整排版，
     * 是发光行单帧开销最大的操作。排版结果仅依赖文本内容，跨帧稳定缓存复用。
     * </p>
     */
    private final Map<Text, OrderedText> glowLayoutCache = newLruCache();

    /**
     * 文字面向外部玩家的旋转四元数（绕 Y 轴 180°）。
     * <p>
     * TextRenderer 默认朝向 -Z（面向方块内部），绕 Y 轴旋转 180° 后朝向 +Z 面向外部玩家。
     * 原实现每行每帧 new Quaternionf().rotateY(PI) 重建同一数学对象；
     * 共享常量实例，MatrixStack.multiply 只读取入参而不修改，跨行并发复用安全。
     * </p>
     */
    private static final org.joml.Quaternionf FACE_OUTSIDE_ROTATION =
            new org.joml.Quaternionf().rotateY((float) Math.PI);

    /**
     * 创建线程安全的 LRU 派生文本缓存。
     * <p>
     * {@link LinkedHashMap} 采用访问序 + {@code removeEldestEntry} 实现最近最少使用淘汰；
     * 外层 {@code Collections.synchronizedMap} 保证并发安全（渲染线程与 Worker 线程均可访问）。
     * </p>
     *
     * @param <K> 键类型（Text）
     * @param <V> 值类型（渲染中间产物）
     * @return 有容量上限的 LRU 缓存
     */
    private static <K, V> Map<K, V> newLruCache() {
        return Collections.synchronizedMap(new LinkedHashMap<K, V>(
                CACHE_INITIAL_CAPACITY, CACHE_LOAD_FACTOR, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > MAX_DERIVED_TEXT_CACHE_SIZE;
            }
        });
    }

    /**
     * 构造函数。
     *
     * @param textRenderer Minecraft 字体渲染器（可以为 null）
     */
    public TextDecorator(TextRenderer textRenderer) {
        this.textRenderer = textRenderer;
    }

    /**
     * 设置字体渲染器的延迟工厂。
     * <p>
     * 当构造函数中无法获取有效的 TextRenderer 时，
     * 调用方可通过此方法注入工厂，首次渲染时自动调用获取。
     * </p>
     *
     * @param factory TextRenderer 供应工厂
     */
    public void setRendererFactory(java.util.function.Supplier<TextRenderer> factory) {
        this.rendererFactory = factory;
    }

    @Override
    public UnifiedRenderDecorator.Priority getPriority() {
        return UnifiedRenderDecorator.Priority.TEXT;
    }

    @Override
    public int getPriorityValue() {
        return getPriority().value;
    }

    @Override
    public boolean accepts(BlockState state) {
        return state != null && state.getBlock() instanceof SignTextProvider;
    }

    /**
     * 获取字体渲染器，支持延迟初始化。
     * <p>
     * 查找顺序：
     * <ol>
     *   <li>{@link #textRenderer} 字段（构造时传入或首次获取后缓存）</li>
     *   <li>{@link #rendererFactory} 延迟工厂（调用方注入）</li>
     *   <li>{@code MinecraftClient.getInstance().textRenderer}（最终兜底）</li>
     * </ol>
     * </p>
     *
     * @return TextRenderer 实例，或 null（所有兜底方案均失败时）
     */
    private TextRenderer getTextRenderer() {
        if (textRenderer != null) {
            return textRenderer;
        }
        if (rendererFactory != null) {
            textRenderer = rendererFactory.get();
            if (textRenderer != null) {
                return textRenderer;
            }
        }
        textRenderer = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        return textRenderer;
    }

    @Override
    public Void decorate(BakedModelContext context, Function<BakedModelContext, Void> next) {
        // 当前版本：BakedModel 阶段不渲染文字（数据在 BlockEntity 中）
        // 未来升级：在此处使用 FrameBuffer 渲染文字到贴图，注入 RenderContext
        return next.apply(context);
    }

    @Override
    public Void decorate(BlockEntityRendererContext<?> context, Function<BlockEntityRendererContext<?>, Void> next) {
        var result = next.apply(context);

        if (context.entity() instanceof TextBlockEntity textEntity) {
            List<TextLine> lines = textEntity.getLines();
            if (!lines.isEmpty()) {
                renderTextLines(lines, context);
            }
        }

        return result;
    }

    /**
     * 渲染文字行列表。
     *
     * @param lines   文字行列表
     * @param context 渲染上下文
     */
    public void renderTextLines(List<TextLine> lines, BlockEntityRendererContext<?> context) {
        context.matrices().push();

        for (TextLine line : lines) {
            renderSingleLine(line, context);
        }

        context.matrices().pop();
    }

    /**
     * 渲染单行文字。
     * <p>
     * 每行独立 push/pop，保证 transform 不污染外层。
     * 位置用 line.position（局部坐标 0~1），缩放因子与发光亮度等渲染参数统一由
     * {@link TextStylePreset} 提供，Y 轴取反（屏幕坐标向下 vs 世界坐标向上）。
     * </p>
     * <p>
     * 文字默认朝向 -Z 方向（面向方块内部），需要绕 Y 轴旋转 180° 使其面向外部玩家。
     * 文字发光（glowing=true）时强制满亮度 {@link TextStylePreset#GLOW_LIGHT_LEVEL}，
     * 绕过方块实际接收到的光照，实现自发光效果。非发光文字使用方块实际收到的亮度，
     * 与方块本体一致。
     * </p>
     *
     * @param line    文字行
     * @param context 渲染上下文
     */
    private void renderSingleLine(TextLine line, BlockEntityRendererContext<?> context) {
        TextRenderer renderer = getTextRenderer();
        if (renderer == null) {
            return;
        }

        // 渲染前套用默认字体：字体统一由 TextStylePreset 管理，改一处全局生效。
        // 当前文字体系不生成携带自定义字体的富文本，无条件覆盖不会破坏已有内容。
        // 套用结果仅依赖文本内容与样式，跨帧稳定，按内容缓存避免每帧复制分配。
        Text text = defaultFontResultCache.computeIfAbsent(line.text(), TextStylePreset::applyDefaultFont);

        Vec3d pos = line.position() != null ? line.position() : TextStylePreset.DEFAULT_POSITION;

        context.matrices().push();
        context.matrices().translate(pos.x, pos.y, pos.z);

        // 渲染缩放因子由 TextStylePreset.RENDER_SCALE_FACTOR 统一提供（0.02 ≈ 1px/16单位）
        float scale = TextStylePreset.RENDER_SCALE_FACTOR * line.scale();

        // 绕 Y 轴旋转 180°，使文字面向外部玩家（TextRenderer 默认朝向 -Z，旋转后朝向 +Z）。
        // 静态常量复用：MatrixStack.multiply 只读入参不修改，跨行共享同一实例安全。
        context.matrices().multiply(FACE_OUTSIDE_ROTATION);

        context.matrices().scale(scale, -scale, scale);

        float width = renderer.getWidth(text);
        context.matrices().translate(-width / 2.0f, 0, 0);

        int color = line.color();
        boolean glowing = line.glowing();
        // 发光文字强制满亮度 GLOW_LIGHT_LEVEL，绕过方块实际光照实现自发光
        int effectiveLight = glowing ? TextStylePreset.GLOW_LIGHT_LEVEL : context.light();

        if (glowing) {
            // 排版结果仅依赖文本内容，缓存复用避免每帧执行完整 wrapLines 排版
            OrderedText ordered = glowLayoutCache.computeIfAbsent(
                    text, t -> renderer.wrapLines(t, Integer.MAX_VALUE)
                            .stream().findFirst().orElse(OrderedText.EMPTY)
            );
            renderer.drawWithOutline(
                    ordered, 0, 0, color,
                    TextStylePreset.OPAQUE_MASK | (color & 0xFFFFFF),
                    context.matrices().peek().getPositionMatrix(), context.vertexConsumers(),
                    effectiveLight
            );
        } else {
            // TextStylePreset.RENDER_SHADOW = false：关闭文字投影，使字形边缘保持纯净。
            // 路标文字是贴在板面上的"印刷字"，投影会在浅色板面上形成深色描边，
            // 既降低可读性又与真实路牌观感不符；关闭后字形直接以 line.color 填充。
            renderer.draw(
                    text, 0, 0, color, TextStylePreset.RENDER_SHADOW,
                    context.matrices().peek().getPositionMatrix(), context.vertexConsumers(),
                    TextRenderer.TextLayerType.NORMAL,
                    0, effectiveLight
            );
        }

        context.matrices().pop();
    }
}