package com.chinesecorebuilding.client.renderer;

import com.chinesecorebuilding.block.entity.TextBlockEntity;
import com.chinesecorebuilding.block.entity.TextLine;
import com.chinesecorebuilding.client.renderer.pipeline.UnifiedRenderPipelineRegistry;
import com.chinesecorebuilding.client.renderer.pipeline.context.BlockEntityRendererContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * 文字层渲染器（DECORATOR 层）。
 * <p>
 * <b>设计原则</b>：本渲染器作为文字层的 DECORATOR（装饰器），职责是"在局部空间产生文字顶点"，
 * <b>不应该</b>关心旋转/偏移等 TRANSFORMER（变换层）的逻辑。
 * </p>
 * <p>
 * <b>实现方式：</b>通过 {@link UnifiedRenderPipelineRegistry} 创建完整装饰器链，
 * 自动应用 RotationDecorator 和 OffsetDecorator，保证与 BakedModel 管线同步。
 * </p>
 * <p>
 * 本渲染器是公共文字功能基础设施的一部分，任何实现 {@link com.chinesecorebuilding.block.properties.model.SignTextProvider} 的方块
 * 都可以复用此渲染器进行文字层的渲染。
 * </p>
 *
 * @param <T> 渲染的 BlockEntity 类型（TextBlockEntity 或其子类）
 * @see com.chinesecorebuilding.block.properties.model.SignTextProvider
 */
public class TextBlockRenderer<T extends TextBlockEntity> implements BlockEntityRenderer<T> {

    /**
     * 文字装饰器实例（通过构造函数初始化，避免 MinecraftClient.getInstance() 返回 null）。
     */
    private final com.chinesecorebuilding.client.renderer.pipeline.decorator.TextDecorator textDecorator;

    /**
     * 方块状态 → 装饰器链的缓存。
     * <p>
     * 装饰器链仅由方块状态唯一确定（装饰器注册为静态、与状态一一对应），
     * 而 {@link UnifiedRenderPipelineRegistry#createBlockEntityChain} 每次都会
     * 重建 ArrayList、遍历排序并包装多层 lambda。链构建结果与方块状态一一对应，
     * 只需计算一次，后续同状态方块直接复用，避免每帧每方块重复构建链。
     * </p>
     */
    private final Map<BlockState, Function<BlockEntityRendererContext<?>, Void>> chainCache =
            new ConcurrentHashMap<>();

    /**
     * 构造函数。
     * <p>
     * 文字渲染器采用完全延迟初始化策略，
     * 传入 null 以在首次渲染时从 {@code MinecraftClient.getInstance().textRenderer} 获取。
     * 避免 BlockEntityRendererFactory.Context.getTextRenderer() 在特定环境下返回 null 导致文字静默丢失。
     * </p>
     *
     * @param ctx BlockEntityRenderer 工厂上下文
     */
    public TextBlockRenderer(BlockEntityRendererFactory.Context ctx) {
        this.textDecorator = new com.chinesecorebuilding.client.renderer.pipeline.decorator.TextDecorator(
                null
        );
        this.textDecorator.setRendererFactory(
                () -> net.minecraft.client.MinecraftClient.getInstance().textRenderer
        );
    }

    /**
     * 渲染 TextBlockEntity 的文字层。
     * <p>
     * 通过 UnifiedRenderPipelineRegistry 创建完整装饰器链，
     * 自动应用 RotationDecorator 和 OffsetDecorator，保证与 BakedModel 管线同步。
     * </p>
     *
     * @param entity          目标 BlockEntity（TextBlockEntity 或其子类）
     * @param tickDelta       帧间插值（0~1），用于平滑动画
     * @param matrices        矩阵栈，承载世界变换（已包含方块旋转/偏移）
     * @param vertexConsumers 顶点消费者提供者，用于获取光照/雾化等渲染上下文
     * @param light           方块光照值
     * @param overlay         方块叠加色（红/伤等效果）
     */
    @Override
    public void render(T entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers,
                       int light, int overlay) {

        // 无文字行时直接返回，避免构造渲染上下文与查询装饰器链
        if (entity.getLineCount() == 0) return;

        BlockState state = entity.getCachedState();
        Block block = state.getBlock();

        var context = new BlockEntityRendererContext<>(
                entity, tickDelta, matrices, vertexConsumers, light, overlay
        );

        // 装饰器链按方块状态缓存：同状态的方块复用同一链，避免每帧重建
        Function<BlockEntityRendererContext<?>, Void> chain = chainCache.computeIfAbsent(
                state, s -> UnifiedRenderPipelineRegistry.createBlockEntityChain(block, s, this::renderTextFromContext)
        );
        chain.apply(context);
    }

    /**
     * 从渲染上下文读取文字内容并委托渲染（作为装饰器链的基础渲染函数）。
     *
     * @param context 渲染上下文
     * @return 渲染结果（恒为 null，符合装饰器约定）
     */
    private Void renderTextFromContext(BlockEntityRendererContext<?> context) {
        if (context.entity() instanceof TextBlockEntity textEntity) {
            List<TextLine> textLines = textEntity.getLines();
            if (!textLines.isEmpty()) {
                renderTextLines(textLines, context);
            }
        }
        return null;
    }

    /**
     * 渲染文字行列表。
     * <p>
     * 委托给 TextDecorator 执行实际文字渲染。
     * </p>
     *
     * @param lines   文字行列表
     * @param context 渲染上下文
     */
    private void renderTextLines(List<TextLine> lines, BlockEntityRendererContext<?> context) {
        textDecorator.renderTextLines(lines, context);
    }
}