package com.chinesecorebuilding.client.renderer.pipeline.decorator;

import com.chinesecorebuilding.block.properties.model.Offset;
import com.chinesecorebuilding.client.renderer.pipeline.api.BakedModelDecorator;
import com.chinesecorebuilding.client.renderer.pipeline.api.BlockEntityDecorator;
import com.chinesecorebuilding.client.renderer.pipeline.api.UnifiedRenderDecorator;
import com.chinesecorebuilding.client.renderer.pipeline.context.BakedModelContext;
import com.chinesecorebuilding.client.renderer.pipeline.context.BlockEntityRendererContext;
import net.minecraft.block.BlockState;

import java.util.function.Function;

/**
 * 偏移装饰器实现。
 * <p>
 * 统一处理 BakedModel 和 BlockEntityRenderer 的偏移变换。
 * 偏移量由方块实现的 {@link Offset} 接口定义，本类不硬编码任何偏移映射，遵循开闭原则。
 * </p>
 */
public class OffsetDecorator implements BakedModelDecorator<Void>, BlockEntityDecorator<Void> {

    @Override
    public UnifiedRenderDecorator.Priority getPriority() {
        return UnifiedRenderDecorator.Priority.OFFSET;
    }

    @Override
    public int getPriorityValue() {
        return getPriority().value;
    }

    @Override
    public boolean accepts(BlockState state) {
        return state != null && state.getBlock() instanceof Offset;
    }

    @Override
    public Void decorate(BakedModelContext context, Function<BakedModelContext, Void> next) {
        float[] offset = getOffset(context);
        if (offset[0] == 0 && offset[1] == 0 && offset[2] == 0) {
            return next.apply(context);
        }

        final float dx = offset[0], dy = offset[1], dz = offset[2];

        context.context().pushTransform(quad -> {
            for (int i = 0; i < 4; i++) {
                quad.pos(i, quad.x(i) + dx, quad.y(i) + dy, quad.z(i) + dz);
            }
            // 偏移后面片位置改变，原始 cullFace 方向在渲染管线（Sodium/Indium）中
            // 会导致错误的相邻面剔除判定。清除后交由深度测试处理遮挡。
            quad.cullFace(null);
            return true;
        });

        try {
            return next.apply(context);
        } finally {
            context.context().popTransform();
        }
    }

    @Override
    public Void decorate(BlockEntityRendererContext<?> context, Function<BlockEntityRendererContext<?>, Void> next) {
        BlockState state = context.entity().getCachedState();
        if (!(state.getBlock() instanceof Offset offsetable)) {
            return next.apply(context);
        }

        float[] offset = offsetable.getOffset(state);
        if (offset[0] == 0 && offset[1] == 0 && offset[2] == 0) {
            return next.apply(context);
        }

        context.matrices().push();
        context.matrices().translate(offset[0], offset[1], offset[2]);

        try {
            return next.apply(context);
        } finally {
            context.matrices().pop();
        }
    }

    /**
     * 从 BakedModelContext 中获取偏移量。
     *
     * @param context BakedModel 渲染上下文
     * @return 偏移量数组 [dx, dy, dz]，非 Offset 方块返回共享常量 {@link Offset#ZERO_OFFSET}
     */
    private float[] getOffset(BakedModelContext context) {
        var state = context.blockView().getBlockState(context.pos());
        if (state.getBlock() instanceof Offset offsetable) {
            return offsetable.getOffset(state);
        }
        return Offset.ZERO_OFFSET;
    }
}