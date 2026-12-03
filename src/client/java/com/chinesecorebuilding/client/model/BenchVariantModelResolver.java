package com.chinesecorebuilding.client.model;

import com.chinesecorebuilding.ChineseCoreBuildingMod;
import com.chinesecorebuilding.block.street.BenchWoodVariant;
import com.mojang.datafixers.util.Either;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelResolver;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.client.render.model.json.ModelOverride;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 长椅木材变种模型解析器——代码构造「子模型 + 父继承」替代 104 个重复几何 JSON。
 * <p>
 * 背景：每个木材变种（13 种）× 每个系列（bench01/bench02）× 4 种几何形状的模型，
 * 其几何完全一致，仅纹理路径不同。旧方案把这 104 份几何全部复制成 JSON 文件，
 * 维护成本极高（改一次几何要同步 104 个文件）。本解析器改为：只保留 8 个基础几何
 * 模型 JSON（bench01/02 × 主/left/right/long），木材变种模型在加载时用代码构造
 * 空 {@code elements} 的 {@link JsonUnbakedModel}，通过 parent 指针继承基础模型的全部几何，
 * 仅覆盖纹理变量——与 Minecraft 原版模型 JSON 的 parent 机制完全一致。
 * </p>
 * <p>
 * 继承关系总表（{@code {wood}} 为 13 种木材名，见 {@link BenchWoodVariant#WOOD_TYPES}）：
 * <pre>
 * 模型 ID（拦截目标）                       → 父模型（几何来源，保留的 JSON）                → 覆盖的纹理变量
 * block/bench01_{wood}                      → block/bench01                                → #0, #particle
 * block/bench01_{wood}-left                 → block/bench01-left                           → #25, #particle
 * block/bench01_{wood}-right                → block/bench01-right                          → #2, #particle
 * block/bench01_{wood}-long                 → block/bench01-long                           → #21, #particle
 * block/bench02_{wood}                      → block/bench02                                → #0, #particle
 * block/bench02_{wood}-left                 → block/bench02-left                           → #0, #particle
 * block/bench02_{wood}-right                → block/bench02-right                          → #0, #particle
 * block/bench02_{wood}-long                 → block/bench02-long                           → #0, #particle
 * </pre>
 * 继承命名规则：{@code 变体模型名 = 系列名 + "_" + 木材名 + 几何形状后缀}，
 * {@code 父模型名    = 系列名 + 几何形状后缀}。两者共享几何形状后缀，
 * 因此「形状 → 父模型」的对应关系由 {@link Shape} 枚举单点定义，一目了然。
 * </p>
 * <p>
 * 纹理覆盖语义：bench01 的 left（{@code #25}）与 right（{@code #2}）端头共用同一份
 * 独立端头贴图——两块几何互为镜像，同一张贴图经镜像后恰好呈现左右两个匹配的端面；
 * long（{@code #21}）与主形状（{@code #0}）复用主系列贴图。每个形状变量最终指向的
 * 贴图资源由 {@link BenchWoodVariant#bench01Overrides(String)} /
 * {@link BenchWoodVariant#bench02Overrides(String)} 单点定义，与方块注册保持一致。
 * </p>
 * <p>
 * 技术要点：
 * <ul>
 *   <li>vanilla 的 {@link JsonUnbakedModel} 原生于 1.20.1 支持父继承：子模型 {@code elements}
 *       为空时，{@code getElements()} 直接委托父模型；纹理变量沿自身 textureMap 解析。</li>
 *   <li>纹理覆盖映射复用 {@link BenchWoodVariant#bench01Overrides(String)} /
 *       {@link BenchWoodVariant#bench02Overrides(String)}，全量包含形状引用的所有变量，
 *       保证无论子模型哪个面引用 {@code #0/#25/#2/#21} 都能在自身 textureMap 解析到。</li>
 *   <li>通过 Fabric {@link ModelResolver} 拦截变体模型 ID 返回代码构造模型，
 *       {@code fabric_putModel} 后仍会经过 {@code modifyModelOnLoad} 回调，
 *       现有 {@link TextureOverrideModelLoader} 会幂等地重写一遍相同覆盖，无副作用。</li>
 * </ul>
 * </p>
 *
 * @see BenchWoodVariant
 * @see TextureOverrideModelLoader
 */
public final class BenchVariantModelResolver {

    /**
     * 系列（bench01 / bench02）。
     * <p>
     * 每个系列定义：几何基础名（bench01/bench02）与纹理覆盖映射来源。
     * bench01 四种形状的纹理变量键各不相同（主 {@code "0"}、left {@code "25"}、
     * right {@code "2"}、long {@code "21"}），其中 left/right 端头共用唯一一份
     * 独立端头贴图（几何互为镜像），long 复用主系列贴图；
     * bench02 全系列统一使用变量 {@code "0"}。
     * </p>
     */
    private enum Series {
        BENCH01("bench01", BenchWoodVariant::bench01Overrides),
        BENCH02("bench02", BenchWoodVariant::bench02Overrides);

        /** 系列基础模型名（同时是模型 ID 前缀）。 */
        private final String baseName;
        /** 纹理覆盖映射工厂（输入木材名，输出变量 → 贴图路径）。 */
        private final Function<String, Map<String, String>> textureOverridesFactory;

        Series(String baseName, Function<String, Map<String, String>> textureOverridesFactory) {
            this.baseName = baseName;
            this.textureOverridesFactory = textureOverridesFactory;
        }
    }

    /**
     * 几何形状。
     * <p>
     * 后缀同时用于「模型 ID」（变体名）与「父模型名」（基础几何 JSON），
     * 保证继承关系在命名上一一对应：
     * <pre>
     * 形状   变体模型 ID 后缀   父模型名（几何来源）
     * 主     无后缀            block/bench01|02
     * left   -left            block/bench01|02-left
     * right  -right           block/bench01|02-right
     * long   -long            block/bench01|02-long
     * </pre>
     * 新增几何形状只需在此枚举追加一项，变体注册自动铺开。
     * </p>
     */
    private enum Shape {
        MAIN(""),
        LEFT("-left"),
        RIGHT("-right"),
        LONG("-long");

        /** 模型 ID 与父模型共用的后缀。 */
        private final String suffix;

        Shape(String suffix) {
            this.suffix = suffix;
        }
    }

    /** 变体模型 ID → 构造描述 的注册表（不可变，模型加载期间只读）。 */
    private static final Map<Identifier, VariantSpec> VARIANTS = buildVariants();

    /** 工具类不允许实例化。 */
    private BenchVariantModelResolver() {
    }

    /**
     * 注册模型解析器到 Fabric 模型加载管线。
     * <p>
     * 在 {@code resolveModel} 阶段拦截变体模型 ID，返回代码构造的子模型；
     * 返回 {@code null} 时保持原加载流程（仅拦截注册表内的长椅变体，不影响其他模型）。
     * </p>
     */
    public static void register() {
        ModelLoadingPlugin.register(pluginContext ->
                pluginContext.resolveModel().register(BenchVariantModelResolver::resolveVariant));
    }

    /**
     * 解析长椅变体模型 ID 为代码构造的子模型。
     *
     * @param context 模型解析上下文（携带被请求的模型 ID）
     * @return 代码构造的 {@link JsonUnbakedModel}；非长椅变体返回 {@code null} 走原流程
     */
    private static UnbakedModel resolveVariant(ModelResolver.Context context) {
        VariantSpec spec = VARIANTS.get(context.id());
        if (spec == null) {
            return null;
        }
        return new JsonUnbakedModel(
                spec.parentId(),
                List.of(),                            // 空 elements：几何完全继承自父模型
                spec.textureMap(),
                null,                                 // ambientOcclusion：null → 沿父链回退
                null,                                 // guiLight：null → 沿父链回退
                ModelTransformation.NONE,             // 无 display 声明 → 沿用父模型变换
                List.<ModelOverride>of()
        );
    }

    /**
     * 构建全部变体模型描述。
     * <p>
     * 遍历 {@link BenchWoodVariant#WOOD_TYPES} × {@link Series} × {@link Shape}，
     * 为每个组合生成一条 {@link VariantSpec}；纹理覆盖直接委托系列工厂，
     * 与方块注册时使用的覆盖完全一致，保证「方块看到的贴图」与「模型渲染的贴图」同源。
     * </p>
     *
     * @return 变体模型 ID 到构造描述的不可变映射
     */
    private static Map<Identifier, VariantSpec> buildVariants() {
        Map<Identifier, VariantSpec> variants = new LinkedHashMap<>();
        for (String wood : BenchWoodVariant.WOOD_TYPES) {
            for (Series series : Series.values()) {
                Map<String, String> overrides = series.textureOverridesFactory.apply(wood);
                for (Shape shape : Shape.values()) {
                    String variantPath = "block/" + series.baseName + "_" + wood + shape.suffix;
                    String parentPath = "block/" + series.baseName + shape.suffix;
                    variants.put(
                            Identifier.of(ChineseCoreBuildingMod.MOD_ID, variantPath),
                            new VariantSpec(
                                    Identifier.of(ChineseCoreBuildingMod.MOD_ID, parentPath),
                                    toTextureMap(overrides)
                            )
                    );
                }
            }
        }
        return Collections.unmodifiableMap(variants);
    }

    /**
     * 将「变量名 → 贴图路径」映射转为 {@link JsonUnbakedModel} 所需的 textureMap。
     * <p>
     * 模型 JSON 中 face 引用形如 {@code #0}，而 textureMap 的键是去掉 {@code #}
     * 的变量名（{@code 0}），值用 {@link Either#right} 承载贴图路径字符串，
     * 与 vanilla 反序列化 {@code "textures": {"0": "path"}} 的产物完全一致。
     * </p>
     *
     * @param overrides 纹理变量（不带 # 前缀）到贴图路径的映射
     * @return 符合 {@link JsonUnbakedModel#JsonUnbakedModel} 参数的 textureMap
     */
    private static Map<String, Either<SpriteIdentifier, String>> toTextureMap(Map<String, String> overrides) {
        return overrides.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> Either.right(entry.getValue()),
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    /**
     * 单个变体模型的构造描述（不可变，继承关系显式可见）。
     *
     * @param parentId   父模型 ID：本变体继承的几何来源（对应保留的基础模型 JSON）
     * @param textureMap 纹理变量 → 贴图路径：本变体独有的覆盖内容
     */
    private record VariantSpec(Identifier parentId, Map<String, Either<SpriteIdentifier, String>> textureMap) {
    }
}