package com.chinesecorebuilding.client.model;

import com.chinesecorebuilding.block.properties.model.DynamicModelDecorator;
import com.chinesecorebuilding.block.properties.model.ModelBakeDecorator;
import com.chinesecorebuilding.client.model.postProcessing.SubModelBakedModel;
import com.chinesecorebuilding.util.BakedModelSpec;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.block.Block;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 模型后处理插件注册中心——分两阶段架构。
 * <p>
 * 装饰阶段（DECORATOR）先执行，往模型追加几何数据；
 * 变换阶段（TRANSFORMER）后执行，对所有顶点做矩阵变换。
 * 包装顺序：Transform(Decorator(Original))，装饰层自动跟随变换。
 * </p>
 */
public final class ModelPluginRegistry {

    /**
     * 插件条目。
     */
    private record Entry(Predicate<Block> matcher, Function<BakedModel, BakedModel> wrapper) {}

    /**
     * 阶段标记枚举。
     */
    public enum Phase {
        /** 模型烘焙修饰阶段，往顶点流追加几何数据。 */
        DECORATOR,
        /** 世界坐标最终处理阶段，对所有顶点做矩阵变换。 */
        TRANSFORMER
    }

    /** 装饰阶段插件列表。 */
    private static final List<Entry> DECORATORS = new ArrayList<>();

    /** 变换阶段插件列表。 */
    private static final List<Entry> TRANSFORMERS = new ArrayList<>();

    /**
     * 注册一个模型插件。
     */
    public static void register(Phase phase, Predicate<Block> matcher, Function<BakedModel, BakedModel> wrapper) {
        switch (phase) {
            case DECORATOR   -> DECORATORS.add(new Entry(matcher, wrapper));
            case TRANSFORMER -> TRANSFORMERS.add(new Entry(matcher, wrapper));
        }
    }

    /**
     * 将所有已注册的插件注册到 Fabric 模型加载管线。
     * 装饰阶段先注册，变换阶段后注册。
     */
    public static void registerAll() {
        for (Entry entry : DECORATORS) {
            registerPlugin(entry);
        }
        for (Entry entry : TRANSFORMERS) {
            registerPlugin(entry);
        }
    }

    /**
     * 注册模型烘焙插件链桥接（ModelBakePluginRegistry → Fabric 管线）。
     * <p>
     * 检测实现 ModelBakeDecorator 的方块，执行烘焙链生成 BakedModelSpec，
     * 并用 SubModelBakedModel 包装含子模型的模型。
     * </p>
     * <p>
     * 必须在 {@link #registerAll()} 之前注册，确保 SubModelBakedModel（装饰器）
     * 在变换层（RotationBakedModel/OffsetBakedModel）内侧。
     * 回调注册顺序：先注册 = 内层，后注册 = 外层包装。
     * 最终包装顺序：Offset(Rotation(Text(SubModel(原模型))))。
     * </p>
     */
    public static void registerBakeChainBridge() {
        ModelLoadingPlugin.register(pluginContext -> {
            pluginContext.modifyModelAfterBake().register((original, context) -> {
                Block block = resolveBlock(context.id());
                if (block == null || !(block instanceof ModelBakeDecorator)) {
                    return original;
                }

                BakedModelSpec spec = ModelBakePluginRegistry.bakeChain(
                    block, block.getDefaultState(), new BakedModelSpec(context.id())
                );

                BakedModel result = original;

                // 静态/动态分支：实现 DynamicModelDecorator 的方块走延迟求值路径
                boolean isDynamic = block instanceof DynamicModelDecorator;
                boolean hasSubModels = !spec.getSubModels().isEmpty()
                        || (isDynamic && spec.getDeferredSubModelHandler() != null);

                if (hasSubModels) {
                    if (isDynamic) {
                        result = new SubModelBakedModel(result, spec);
                    } else {
                        result = new SubModelBakedModel(result, spec.getSubModels());
                    }
                }

                return result;
            });
        });
    }

    /**
     * 将单个插件包装为 Fabric ModelLoadingPlugin。
     *
     * @param entry 插件条目（包含匹配器和包装函数）
     */
    private static void registerPlugin(Entry entry) {
        ModelLoadingPlugin.register(pluginContext -> {
            pluginContext.modifyModelAfterBake().register((original, context) -> {
                Block block = resolveBlock(context.id());
                if (block != null && entry.matcher().test(block)) {
                    return entry.wrapper().apply(original);
                }
                return original;
            });
        });
    }

    /**
     * 从模型 ID 解析方块实例。
     * <p>
     * 模型 ID 格式：{@code namespace:block/block_name} 或 {@code namespace:item/item_name}。
     * 对 multipart 变体（如 {@code block/bench02-left}）需剥离 {@code -变体} 后缀回退到基础方块，
     * 对未精确注册的变种名（如 {@code _} 分隔的木材变体模型）逐段剥离 {@code _变种名} 分段回退，
     * 使连接/头部变体与变种模型同样能获得旋转、偏移等变换装饰器。
     * </p>
     *
     * @param modelId 模型标识符
     * @return 对应的方块实例，或 null（解析失败时）
     */
    static Block resolveBlock(Identifier modelId) {
        if (!modelId.getPath().startsWith("block/")) return null;
        String blockPath = modelId.getPath().substring("block/".length());
        while (true) {
            Block block = lookupBlock(modelId.getNamespace(), blockPath);
            if (block != null) {
                return block;
            }
            // multipart 变体模型命名形如 bench02-left/bench02-right/bench02-long/monitor01-front，
            // 变种模型命名形如 bus_stop_pole01、bench01_acacia（_ 分隔的木材/序号/公交站系列）。
            // 从右向左逐段剥离最外层的装饰后缀（- 连接形状或 _ 变种名分段），
            // 再尝试精确匹配注册表，直到无可剥离分段为止。
            blockPath = stripRightmostSegment(blockPath);
            if (blockPath == null) {
                return null;
            }
        }
    }

    /**
     * 从右向左剥离路径最外层的装饰分段。
     * <p>
     * 形状后缀 {@code -left/-right/-long} 与变种名分段 {@code _acacia/_01} 都可能出现在末端，
     * 取两者中更靠右的分隔符（即最外层分段）剥除；两者都不存在时返回 {@code null} 表示无可剥离。
     * </p>
     *
     * @param path 方块路径（不含 block/ 前缀）
     * @return 剥除最外层分段后的前缀；无可剥离分段时返回 {@code null}
     */
    private static String stripRightmostSegment(String path) {
        int dashIndex = path.lastIndexOf('-');
        int underscoreIndex = path.lastIndexOf('_');
        int separatorIndex = Math.max(dashIndex, underscoreIndex);
        if (separatorIndex <= 0) {
            return null;
        }
        return path.substring(0, separatorIndex);
    }

    /**
     * 按命名空间与块路径在注册表中查询方块。
     * <p>
     * 注意：{@code Registry.get()} 对未注册 ID 返回注册表默认条目（方块注册表的
     * {@code Blocks.AIR}）而非 null，直接用它做存在性判断会导致 multipart 变体
     * （如 bench02-right）在首轮就返回 AIR、后缀剥离逻辑失效，故必须先用
     * {@code containsId} 确认注册存在再取值。
     * </p>
     *
     * @param namespace 命名空间
     * @param blockPath 方块路径（不含 block/ 前缀）
     * @return 已注册方块，或 null（该 ID 未注册时）
     */
    private static Block lookupBlock(String namespace, String blockPath) {
        Identifier id = new Identifier(namespace, blockPath);
        return Registries.BLOCK.containsId(id) ? Registries.BLOCK.get(id) : null;
    }

    /** 工具类不允许实例化。 */
    private ModelPluginRegistry() {}
}