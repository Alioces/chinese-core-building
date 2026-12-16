package com.chinesecorebuilding.client.model;

import com.chinesecorebuilding.ChineseCoreBuildingMod;
import com.chinesecorebuilding.block.street.BenchWoodVariant;
import com.chinesecorebuilding.block.street.TextureVariantRegistry;
import com.mojang.datafixers.util.Either;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelResolver;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.client.render.model.json.ModelOverride;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 变种模型解析器——代码构造「子模型 + 父继承」替代重复几何 JSON。
 * <p>
 * 背景：变种模型（木材系列 13 种 × bench01/02 × 4 种形状 + 序号系列各变种）的
 * 几何完全一致，仅纹理路径不同。旧方案把 104 份木材几何全部复制成 JSON 文件，
 * 维护成本极高（改一次几何要同步 104 个文件）。本解析器改为：只保留基础几何
 * 模型 JSON，变体模型在加载时用代码构造空 {@code elements} 的 {@link JsonUnbakedModel}，
 * 通过 parent 指针继承基础模型的全部几何，仅覆盖纹理变量——
 * 与 Minecraft 原版模型 JSON 的 parent 机制完全一致。
 * </p>
 * <p>
 * 继承关系总表（{@code {variant}} 为变种名，长椅系列见 {@link BenchWoodVariant#VARIANT_NAMES}，
     * 序号系列见 {@link TextureVariantRegistry}）：</p>
     * <pre>
     * 模型 ID（拦截目标）                        → 父模型（几何来源，保留的 JSON）                → 覆盖来源
     * block/bench01_{variant}[-shape]           → block/bench01[-shape]                         → BenchWoodVariant#bench01Overrides
     * block/bench02_{variant}[-shape]           → block/bench02[-shape]                         → BenchWoodVariant#bench02Overrides
     * block/bench03_{v}[-shape]                 → block/bench03[-shape]                         → TextureVariantRegistry#bench03Overrides
     * block/bench04_{v}                         → block/bench04                                 → TextureVariantRegistry#bench04Overrides
     * block/bus_stop_notice_board02             → block/bus_stop_notice_board                   → TextureVariantRegistry#busStopNoticeBoardOverrides
     * block/bus_stop_roof02                     → block/bus_stop_roof                           → TextureVariantRegistry#busStopRoofOverrides
     * block/bus_stop_roof_bracket02             → block/bus_stop_roof_bracket                   → TextureVariantRegistry#busStopRoofBracketOverrides
     * block/bus_stop_pole{v}[-left/-right]      → block/bus_stop_pole[-left/-right]             → TextureVariantRegistry#busStopPoleOverrides
     * block/notice_board_01_{v}                 → block/notice_board_01                         → TextureVariantRegistry#noticeBoard01Overrides
     * block/tactile_paving_tile01_yellow        → block/tactile_paving_tile01                   → TextureVariantRegistry#tactilePaving01YellowOverrides
     * block/tactile_paving_tile02_2             → block/tactile_paving_tile02                   → TextureVariantRegistry#tactilePaving02Overrides
     * block/utility_pole_ground                 → block/utility_pole                            → TextureVariantRegistry#utilityPoleGroundOverrides
     * </pre>
 * 继承命名规则：{@code 变体模型名 = 系列名 + 分隔符 + 变种名 + 几何形状后缀}，
 * {@code 父模型名    = 系列名 + 几何形状后缀}；分隔符在 {@link Series} 中声明
 * （木材/序号系列为 {@code "_"}，公交站系列为空串，与注册名完全一致）。
 * 两者共享几何形状后缀，因此「形状 → 父模型」的对应关系由 {@link Shape} 枚举单点定义；
 * 每个系列允许的形状集合在 {@link Series} 中声明（非连接系列仅 MAIN）。
 * </p>
 * <p>
 * 纹理覆盖语义：各系列的纹理变量键与形状对应关系由系列覆盖工厂单点定义
 * （木材系列见 {@link BenchWoodVariant}，序号系列见 {@link TextureVariantRegistry}），
 * 覆盖与方块注册时使用的完全相同，保证「方块记录的覆盖」与「模型渲染的覆盖」同源。
 * </p>
 * <p>
 * 技术要点：
 * <ul>
 *   <li>vanilla 的 {@link JsonUnbakedModel} 原生于 1.20.1 支持父继承：子模型 {@code elements}
 *       为空时，{@code getElements()} 直接委托父模型；纹理变量沿自身 textureMap 解析。</li>
 *   <li>纹理覆盖映射复用各系列覆盖工厂，全量包含形状引用的所有变量，
 *       保证无论子模型哪个面引用纹理变量都能在自身 textureMap 解析到。</li>
 *   <li>通过 Fabric {@link ModelResolver} 拦截变体模型 ID 返回代码构造模型，
 *       {@code fabric_putModel} 后仍会经过 {@code modifyModelOnLoad} 回调，
 *       现有 {@link TextureOverrideModelLoader} 会幂等地重写一遍相同覆盖，无副作用。</li>
 * </ul>
 * </p>
 *
 * @see BenchWoodVariant
 * @see TextureVariantRegistry
 * @see TextureOverrideModelLoader
 */
public final class BenchVariantModelResolver {

    /**
     * 系列（基础几何名 → 变种名清单 → 形状集 → 纹理覆盖工厂）。
     * <p>
     * 定义了全部变种系列：
     * <ul>
     * <li>木材系列 bench01/02：变种名 = {@link BenchWoodVariant#VARIANT_NAMES}
     * （13 种木材 × 主/次两个纹理槽位独立变种），形状 = 全部四形状；
     * bench01 四种形状的纹理变量键各不相同（主 {@code "0"}、left {@code "25"}、
     * right {@code "2"}、long {@code "21"}），left/right 端头共用唯一一份独立端头贴图，
     * long 复用主系列贴图；bench02 全系列统一使用变量 {@code "0"}；</li>
     * <li>序号系列 bench03/04：变种名 = {@code "2"}/{@code "3"}，bench03 为连接型（四形状），
     * bench04 为单形状（仅主模型）；</li>
     * <li>公交站系列：单形状（bus_stop_pole 除外，其为轴向连接、含 left/right 模型）；</li>
     * <li>告示板01、盲道系列：单形状。</li>
     * </ul>
     * 纹理覆盖工厂与 {@link TextureVariantRegistry} 注册方块时同源，
     * 保证「方块记录的覆盖」与「模型渲染的覆盖」一致。
     * </p>
     */
    private enum Series {
        BENCH01("bench01", "_", BenchWoodVariant.VARIANT_NAMES, List.of(Shape.values()), BenchWoodVariant::bench01Overrides),
        BENCH02("bench02", "_", BenchWoodVariant.VARIANT_NAMES, List.of(Shape.values()), BenchWoodVariant::bench02Overrides),
        BENCH03("bench03", "_", Collections.unmodifiableList(Arrays.asList("2", "3")), List.of(Shape.values()), TextureVariantRegistry::bench03Overrides),
        BENCH04("bench04", "_", Collections.unmodifiableList(Arrays.asList("2", "3")), List.of(Shape.MAIN), TextureVariantRegistry::bench04Overrides),
        BUS_STOP_NOTICE_BOARD("bus_stop_notice_board", "", List.of("02"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.busStopNoticeBoardOverrides()),
        BUS_STOP_ROOF("bus_stop_roof", "", List.of("02"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.busStopRoofOverrides()),
        BUS_STOP_ROOF_BRACKET("bus_stop_roof_bracket", "", List.of("02"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.busStopRoofBracketOverrides()),
        BUS_STOP_POLE("bus_stop_pole", "", Collections.unmodifiableList(Arrays.asList("01", "02")),
                Collections.unmodifiableList(Arrays.asList(Shape.MAIN, Shape.LEFT, Shape.RIGHT)),
                TextureVariantRegistry::busStopPoleOverrides),
        NOTICE_BOARD_01("notice_board_01", "_", Collections.unmodifiableList(Arrays.asList("1", "2")), List.of(Shape.MAIN), TextureVariantRegistry::noticeBoard01Overrides),
        TACTILE_PAVING_TILE01("tactile_paving_tile01", "_", List.of("yellow"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.tactilePaving01YellowOverrides()),
        TACTILE_PAVING_TILE02("tactile_paving_tile02", "_", List.of("2"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.tactilePaving02Overrides()),
        UTILITY_POLE("utility_pole", "_", List.of("ground"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.utilityPoleGroundOverrides()),
        // ===== 街道护栏批次（区块 街道(护栏) 导入） =====
        CAVALRY("cavalry", "_", List.of("yellow"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.cavalryYellowOverrides()),
        CITY_GUARDRAIL02("city_guardrail02", "_", List.of("white"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.cityGuardrail02WhiteOverrides()),
        CITY_GUARDRAIL03("city_guardrail03", "_", List.of("cinerous"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.cityGuardrail03CinerousOverrides()),
        STEEL_PIPE_CAR_STOPPER("steel_pipe_car_stopper", "_", List.of("yellow"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.steelPipeCarStopperYellowOverrides()),
        WATER_SAFETY_BARRIERS("water_safety_barriers", "_", List.of("yellow"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.waterSafetyBarriersYellowOverrides()),
        STONE_STUMP("stone_stump", "_", List.of("02"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.stoneStump02Overrides()),
        SIGNBOARD("signboard", "_", List.of("yellow"), List.of(Shape.MAIN), variant -> TextureVariantRegistry.signboardYellowOverrides());

        /** 系列基础模型名（同时是模型 ID 前缀与父模型名）。 */
        private final String baseName;

        /** 基础名与变种名之间的分隔符：木材/序号系列用 "_"，公交站系列注册名无分隔符。 */
        private final String separator;

        /** 变种名列表（木材名，或变种序号，如 bench03 的 "2"/"3"）。 */
        private final List<String> variants;

        /** 该系列实际存在的几何形状集合（非连接系列仅 MAIN）。 */
        private final List<Shape> shapes;

        /** 纹理覆盖映射工厂（输入变种名，输出变量 → 贴图路径）。 */
        private final Function<String, Map<String, String>> textureOverridesFactory;

        Series(String baseName, String separator, List<String> variants, List<Shape> shapes,
               Function<String, Map<String, String>> textureOverridesFactory) {
            this.baseName = baseName;
            this.separator = separator;
            this.variants = variants;
            this.shapes = shapes;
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
     * 遍历 {@link Series} × 各自变种名 × {@link Shape}：
     * <ul>
     * <li>木材系列（bench01/02）：变种名 = {@link BenchWoodVariant#VARIANT_NAMES}
     * （13 种木材 × 主/次槽位两个独立变种），形状 = 全部四形状；</li>
     * <li>序号系列（bench03/04 等）：变种名 = 序号列表（如 {@code "2"}/{@code "3"}），
     * 形状按该系列是否存在连接模型裁剪（非连接系列仅 MAIN）；</li>
     * <li>变体模型名 = 基础名 + 分隔符（木材/序号系列 {@code "_"}，公交站系列空串）+ 变种名 + 形状后缀，
     * 与 {@link TextureVariantRegistry} 的注册名完全一致；</li>
     * </ul>
     * 纹理覆盖直接委托系列工厂，与方块注册时使用的覆盖完全一致，
     * 保证「方块看到的贴图」与「模型渲染的贴图」同源。
     * </p>
     *
     * @return 变体模型 ID 到构造描述的不可变映射
     */
    private static Map<Identifier, VariantSpec> buildVariants() {
        Map<Identifier, VariantSpec> variants = new LinkedHashMap<>();
        for (Series series : Series.values()) {
            for (String variant : series.variants) {
                Map<String, String> overrides = series.textureOverridesFactory.apply(variant);
                for (Shape shape : series.shapes) {
                    String variantPath = "block/" + series.baseName + series.separator + variant + shape.suffix;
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