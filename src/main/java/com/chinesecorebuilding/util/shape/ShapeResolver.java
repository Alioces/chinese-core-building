package com.chinesecorebuilding.util.shape;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 方块形状运行时解析器。
 * <p>
 * 从模组 classpath 读取官方 blockstate 与模型 JSON，按当前 {@link BlockState}
 * 匹配生效的模型分支，解析各模型元素的原始像素盒集（含元素级旋转），
 * 聚合成处于<b>默认姿态</b>（未应用 Rotatable / Offset 世界变换）的全频段
 * {@link BlockShape}。旋转 / 偏移、LOD 精度派生（{@link ShapeDetail}）由接入方
 * 按需自行应用。
 * </p>
 * <p>
 * 职责边界：
 * <ul>
 *     <li><b>状态匹配</b> — 解析 {@code variants} / {@code multipart} 分支，
 *         筛选当前状态生效的模型引用（含变体 x/y 旋转）</li>
 *     <li><b>模型解析</b> — 递归解析 {@code parent} 继承链，将 {@code elements}
 *         逐一转换为像素盒（元素旋转通过角点旋转变换取外接盒精确表达）</li>
 *     <li><b>缓存</b> — 模型盒集按 {@link Identifier} 缓存、最终形状按
 *         {@link BlockState} 缓存，首次解析后查询零开销</li>
 * </ul>
 * 所有解析失败（blockstate / 模型缺失、字段畸变）均<b>优雅降级</b>为跳过或
 * 空形状，绝不让单个方块的一次错误拖垮整个加载流程。
 * </p>
 *
 * <h3>精度说明：</h3>
 * <p>
 * 元素级旋转使用与渲染相同的右手系约定（Blockbench 绕轴逆时针为正），
 * 角度化为 cos/sin 后对 8 个角点绕 {@code rotation.origin} 变换并取外接
 * 轴对齐盒——与 {@link BlockShape#rotateX(double)} 等的角点外接盒策略一致；
 * 90° 整数倍旋转无精度损失，非 90° 会因轴对齐约束略微膨胀（体素引擎设计权衡）。
 * </p>
 *
 * @see BlockShape
 * @see ShapeProvider
 * @see ShapeDetail
 */
public final class ShapeResolver {

    /** 全局单例：缓存贯穿整个生命周期，按需由使用者直接引用。 */
    public static final ShapeResolver INSTANCE = new ShapeResolver();

    /** Gson 实例，用于 blockstate / 模型 JSON 解析。 */
    private static final Gson GSON = new Gson();

    /** 元素 8 个角点的局部坐标组合（0/1 对应 from/to 各轴）。 */
    private static final int[][] CORNER_MASK = {
        {0, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, 0, 1},
        {1, 1, 0}, {1, 0, 1}, {0, 1, 1}, {1, 1, 1}
    };

    /** 连接/长椅系列几何形状后缀（与客户端 {@code BenchVariantModelResolver.Shape} 命名一致）。 */
    private static final String[] SHAPE_SUFFIXES = {"-left", "-right", "-long", ""};

    /** 模型 id → 该模型解析出的全频盒集（含 parent 继承，跨状态共享）。 */
    private final Map<Identifier, List<PixelBox>> modelShapeCache = new ConcurrentHashMap<>();

    /** 模型文件是否存在（按模型 id 缓存，回退探测时避免重复 IO）。 */
    private final Set<Identifier> knownModelIds = ConcurrentHashMap.newKeySet();

    /** 方块状态 → 最终默认姿态形状（一次解析、终身复用）。 */
    private final Map<BlockState, BlockShape> stateShapeCache = new ConcurrentHashMap<>();

    /** 私有构造：仅允许通过 {@link #INSTANCE} 访问。 */
    private ShapeResolver() {
    }

    /**
     * 解析指定方块状态对应的默认姿态全频形状。
     * <p>
     * 结果缓存于 {@link #stateShapeCache}，后续同状态调用直接返回不可变实例，
     * 保证碰撞 / 选择查询（高频调用）零计算开销。解析失败时返回空形状。
     * </p>
     *
     * @param state 当前方块状态
     * @return 全频段默认姿态形状（不可变缓存实例）；无匹配或无模型时返回空形状
     */
    public BlockShape resolve(BlockState state) {
        return stateShapeCache.computeIfAbsent(state, this::resolveUncached);
    }

    /**
     * 未命中缓存的解析路径：匹配模型分支并聚合盒集。
     * <p>
     * 仅处理匹配分支的模型引用：变体级 x/y 旋转（blockstate 中声明）在此应用，
     * 但 Rotatable / Offset 的世界变换<b>不在本方法内</b>——由基类读取能力接口追加。
     * 无 blockstate 文件或全分支无几何时返回空形状。
     * </p>
     *
     * @param state 当前方块状态
     * @return 聚合后的全频形状（空盒集时为空形状）
     */
    private BlockShape resolveUncached(BlockState state) {
        Identifier blockId = Registries.BLOCK.getId(state.getBlock());
        JsonObject blockStateJson = readJson(blockStatePath(blockId));
        if (blockStateJson == null) {
            return BlockShape.empty();
        }
        List<PixelBox> allBoxes = new ArrayList<>();
        for (ModelRef ref : matchingModels(blockStateJson, state)) {
            List<PixelBox> modelBoxes = resolveModelBoxes(ref.modelId);
            if (ref.xRotation != 0 || ref.yRotation != 0) {
                modelBoxes = BlockShape.of(modelBoxes)
                        .rotateX(ref.xRotation).rotateY(ref.yRotation).boxes();
            }
            allBoxes.addAll(modelBoxes);
        }
        return allBoxes.isEmpty() ? BlockShape.empty() : BlockShape.of(allBoxes);
    }

    /**
     * 从 blockstate JSON 中筛选当前状态生效的模型引用。
     * <p>
     * 支持两种官方结构：
     * <ul>
     *     <li>{@code variants} — 键形如 {@code "facing=north"}，空键表示无条件默认分支</li>
     *     <li>{@code multipart} — {@code when} 条件与 {@code apply} 结果，条件缺失视为恒匹配</li>
     * </ul>
     * 两者不会同时出现在同一 blockstate 中（官方规范），本方法优先处理 variants。
     * </p>
     *
     * @param blockStateJson blockstate JSON 根节点
     * @param state          当前方块状态
     * @return 生效的模型引用列表（可能为空）
     */
    private List<ModelRef> matchingModels(JsonObject blockStateJson, BlockState state) {
        List<ModelRef> refs = new ArrayList<>();
        if (blockStateJson.has("variants")) {
            collectFromVariants(blockStateJson.getAsJsonObject("variants"), state, refs);
        } else if (blockStateJson.has("multipart")) {
            collectFromMultipart(blockStateJson.getAsJsonArray("multipart"), state, refs);
        }
        return refs;
    }

    /**
     * 从 variants 结构中收集当前状态 A 中的生效模型引用。
     * <p>
     * 键形如 {@code "facing=north"} 或 {@code "facing=north,waterlogged=true"}，
     * 空键表示无条件默认分支；值可为单模型对象或模型对象数组。
     * </p>
     *
     * @param variants variants 根节点
     * @param state    当前方块状态
     * @param refs     收集结果容器
     */
    private void collectFromVariants(JsonObject variants, BlockState state, List<ModelRef> refs) {
        for (var entry : variants.entrySet()) {
            String key = entry.getKey();
            if (key.isEmpty() || matchesVariantKey(key, state)) {
                refs.addAll(parseApply(entry.getValue()));
            }
        }
    }

    /**
     * 匹配单个 variants 键。
     * <p>
     * 键由逗号分隔的 {@code 属性=值} 分句组成，全部分句匹配才视为生效
     * （逻辑与）；键为空的默认分支恒匹配（由调用方短路处理）。
     * </p>
     *
     * @param key   variants 键文本
     * @param state 当前方块状态
     * @return true 表示当前状态满足该键的所有分句
     */
    private boolean matchesVariantKey(String key, BlockState state) {
        for (String clause : key.split(",", -1)) {
            if (clause.indexOf('=') < 0) {
                continue;
            }
            String[] nameValue = clause.split("=", 2);
            if (!matchesProperty(state, nameValue[0], nameValue[1])) {
                return false;
            }
        }
        return true;
    }

    /**
     * 从 multipart 结构中收集当前状态生效的模型引用。
     *
     * @param multipart multipart 数组根节点
     * @param state     当前方块状态
     * @param refs      收集结果容器
     */
    private void collectFromMultipart(JsonArray multipart, BlockState state, List<ModelRef> refs) {
        for (JsonElement partElement : multipart) {
            JsonObject part = partElement.getAsJsonObject();
            JsonObject when = part.has("when") ? part.getAsJsonObject("when") : null;
            if (matchesWhen(when, state)) {
                refs.addAll(parseApply(part.get("apply")));
            }
        }
    }

    /**
     * 匹配 multipart 分支的 when 条件。
     * <p>
     * 条件为属性名到值的映射（多属性同时满足），值可为单个文本或数组
     * （数组中任一命中即满足）；顶层 {@code OR} / {@code AND} 递归嵌套。
     * 条件缺失或为空对象时恒匹配。
     * </p>
     *
     * @param when  when 条件对象（可能为 null）
     * @param state 当前方块状态
     * @return true 表示条件命中
     */
    private boolean matchesWhen(JsonObject when, BlockState state) {
        if (when == null || when.size() == 0) {
            return true;
        }
        for (Map.Entry<String, JsonElement> entry : when.entrySet()) {
            String key = entry.getKey();
            if ("OR".equals(key)) {
                return anyWhen(entry.getValue().getAsJsonArray(), state);
            }
            if ("AND".equals(key)) {
                return allWhen(entry.getValue().getAsJsonArray(), state);
            }
            if (!matchesPropertyValue(state, key, entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    /**
     * 递归判定 OR 组：任一子条件命中即成立。
     *
     * @param conditions OR 组子条件数组
     * @param state      当前方块状态
     * @return true 表示至少一个子条件命中
     */
    private boolean anyWhen(JsonArray conditions, BlockState state) {
        for (JsonElement condition : conditions) {
            if (matchesWhen(condition.getAsJsonObject(), state)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 递归判定 AND 组：全部子条件命中即成立。
     *
     * @param conditions AND 组子条件数组
     * @param state      当前方块状态
     * @return true 表示全部子条件均命中
     */
    private boolean allWhen(JsonArray conditions, BlockState state) {
        for (JsonElement condition : conditions) {
            if (!matchesWhen(condition.getAsJsonObject(), state)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判定单属性条件：属性值可为文本或数组（数组任一命中即满足）。
     *
     * @param state        当前方块状态
     * @param propertyName 属性名
     * @param valueElement 期望值 JSON 元素
     * @return true 表示当前状态满足该属性条件
     */
    private boolean matchesPropertyValue(BlockState state, String propertyName, JsonElement valueElement) {
        if (valueElement.isJsonArray()) {
            for (JsonElement value : valueElement.getAsJsonArray()) {
                if (matchesProperty(state, propertyName, value.getAsString())) {
                    return true;
                }
            }
            return false;
        }
        return matchesProperty(state, propertyName, valueElement.getAsString());
    }

    /**
     * 判定单个 {@code 属性=文本值} 条件。
     * <p>
     * 通过状态管理器的 {@link Property#parse(String)} 将文本解析为枚举/布尔/
     * 整数值后与当前状态比较；属性不存在或文本无法解析时视为不匹配。
     * </p>
     *
     * @param state        当前方块状态
     * @param propertyName 属性名
     * @param valueText    期望值文本（如 {@code "north"}、{@code "true"}）
     * @return true 表示当前状态该属性与期望一致
     */
    private boolean matchesProperty(BlockState state, String propertyName, String valueText) {
        Property<?> property = state.getBlock().getStateManager().getProperty(propertyName);
        if (property == null) {
            return false;
        }
        Optional<?> parsed = property.parse(valueText);
        return parsed.isPresent() && parsed.get().equals(state.get(property));
    }

    // ==================== apply 解析 ====================

    /**
     * 解析 apply / variant 值中的模型引用集合。
     * <p>
     * 值可为单个模型对象、字符串或对象数组；对象缺失 {@code model} 字段时跳过。
     * </p>
     *
     * @param apply apply 或 variant 值 JSON 元素
     * @return 模型引用列表（可能为空）
     */
    private List<ModelRef> parseApply(JsonElement apply) {
        if (apply == null) {
            return List.of();
        }
        if (apply.isJsonArray()) {
            List<ModelRef> refs = new ArrayList<>();
            for (JsonElement element : apply.getAsJsonArray()) {
                ModelRef ref = toModelRef(element);
                if (ref != null) {
                    refs.add(ref);
                }
            }
            return refs;
        }
        ModelRef ref = toModelRef(apply);
        return ref == null ? List.of() : List.of(ref);
    }

    /**
     * 将单个 JSON 元素转换为模型引用。
     * <p>
     * 元素可为字符串（仅模型 id）或对象（{@code model} 必填、{@code x}/{@code y}
     * 可选表示变体级轴旋转角）；缺失 {@code model} 字段时返回 null 供调用方跳过。
     * </p>
     *
     * @param element 模型引用 JSON 元素
     * @return 模型引用；无效时返回 null
     */
    private ModelRef toModelRef(JsonElement element) {
        if (element.isJsonPrimitive()) {
            return new ModelRef(Identifier.tryParse(element.getAsString()), 0, 0);
        }
        JsonObject object = element.getAsJsonObject();
        if (!object.has("model")) {
            return null;
        }
        Identifier modelId = Identifier.tryParse(object.get("model").getAsString());
        if (modelId == null) {
            return null;
        }
        int xRotation = object.has("x") ? object.get("x").getAsInt() : 0;
        int yRotation = object.has("y") ? object.get("y").getAsInt() : 0;
        return new ModelRef(modelId, xRotation, yRotation);
    }

    // ==================== 模型盒集解析 ====================

    /**
     * 解析指定模型的完整像素盒集（含 parent 继承）。
     * <p>
     * 结果按模型 id 缓存：同一模型被多个方块状态引用时仅解析一次；
     * 解析失败（文件缺失/结构畸变）也缓存空结果，避免重复失败开销。
     * </p>
     *
     * @param modelId 模型标识符（如 {@code chinese-core-building:block/bench01}）
     * @return 全频像素盒集（不可变，可能为空）
     */
    private List<PixelBox> resolveModelBoxes(Identifier modelId) {
        List<PixelBox> cached = modelShapeCache.get(modelId);
        if (cached != null) {
            return cached;
        }
        List<PixelBox> boxes = parseModelFile(modelId, new HashSet<>());
        List<PixelBox> immutable = List.copyOf(boxes);
        modelShapeCache.put(modelId, immutable);
        return immutable;
    }

    /**
     * 递归解析模型文件及其 parent 链。
     * <p>
     * 模型几何由 {@code elements} 定义，{@code parent} 指向被继承的基础模型
     * （自身元素与父模型元素合并，占据同一坐标空间）；环路通过访问集检测，
     * 命中环路时放弃当前父链，避免死循环。
     * </p>
     *
     * @param modelId  当前模型标识符
     * @param visiting 当前递归链上已访问的模型 id（防 parent 环路）
     * @return 当前模型（含继承）的全频像素盒集
     */
    private List<PixelBox> parseModelFile(Identifier modelId, Set<Identifier> visiting) {
        if (!visiting.add(modelId)) {
            return List.of();
        }
        JsonObject modelJson = readJson(modelPath(modelId));
        if (modelJson == null) {
            // 模型文件缺失：按客户端一致的「父继承 + 纹理覆盖」约定回退到基础模型
            // （变种模型不落盘 JSON，几何完全继承自基础模型），避免变种无碰撞/不可选择
            return parseFallbackParent(modelId);
        }
        List<PixelBox> boxes = new ArrayList<>();
        if (modelJson.has("parent")) {
            boxes.addAll(parseModelFile(Identifier.tryParse(modelJson.get("parent").getAsString()), visiting));
        }
        if (modelJson.has("elements")) {
            boxes.addAll(parseElements(modelJson.getAsJsonArray("elements")));
        }
        visiting.remove(modelId);
        return boxes;
    }

    /**
     * 变种模型缺失时执行父模型回退解析。
     * <p>
     * 客户端在模型加载期（{@code BenchVariantModelResolver}）为系列变种动态构造
     * 「空 elements + parent 指向基础模型」的继承模型，几何完全来自基础模型；
     * 服务端等价做法：将变种模型 id 收敛为基础模型 id 后递归解析。
     * </p>
     * <p>
     * 命名约定（与客户端 {@code Series}/{@code Shape} 单点定义一致）：
     * {@code 变种名 = 基础名 + [分隔符 + 变种号] + 几何形状后缀}，其中分隔符可为空串
     * （公交站系列）。因此回退分两步：先剥离已知形状后缀（{@code -left}/{-right}/{-long}），
     * 再对剩余名从长到短截取前缀，以「首个存在的模型文件」作为基础名——该前缀恰好就是
     * 变种模型名剥除变种号后的部分，与该系列的基础模型一致。
     * </p>
     * <p>
     * 示例：{@code block/bus_stop_pole01-left} 剥 {@code -left} 后
     * 逐前缀探测命中 {@code block/bus_stop_pole}，父模型为
     * {@code block/bus_stop_pole-left}；{@code block/notice_board_01_1} 逐前缀探测
     * 命中 {@code block/notice_board_01}。
     * </p>
     *
     * @param modelId 缺失的变种模型 id
     * @return 父模型链解析出的像素盒集；无任何可回退的基础模型时返回空列表
     */
    private List<PixelBox> parseFallbackParent(Identifier modelId) {
        String path = modelId.getPath();
        // 第一步：剥离几何形状后缀，剩余部分为「基础名 + 变种号」
        String shapeSuffix = "";
        for (String suffix : SHAPE_SUFFIXES) {
            if (!suffix.isEmpty() && path.endsWith(suffix)) {
                shapeSuffix = suffix;
                break;
            }
        }
        String base = shapeSuffix.isEmpty() ? path : path.substring(0, path.length() - shapeSuffix.length());
        // 基础名必须保留「命名空间目录段」（如 block/），空前缀或过短前缀无意义
        int dirSlash = base.indexOf('/');
        if (dirSlash < 0) {
            return List.of();
        }
        // 第二步：从长到短截取前缀，首个存在的模型文件即基础模型（最接近真实命名）
        for (int length = base.length() - 1; length > dirSlash + 1; length--) {
            String prefix = base.substring(0, length);
            Identifier parentId = Identifier.of(modelId.getNamespace(), prefix + shapeSuffix);
            if (parentId.equals(modelId)) {
                continue;
            }
            if (modelFileExists(parentId)) {
                return parseModelFile(parentId, new HashSet<>());
            }
        }
        return List.of();
    }

    /**
     * 判断模型文件是否存在（成功读取缓存为正结果，避免重复无效 IO）。
     *
     * @param modelId 模型 id
     * @return 该 id 对应的模型 JSON 是否可读取
     */
    private boolean modelFileExists(Identifier modelId) {
        if (knownModelIds.contains(modelId)) {
            return true;
        }
        boolean exists = readJson(modelPath(modelId)) != null;
        if (exists) {
            knownModelIds.add(modelId);
        }
        return exists;
    }

    /**
     * 解析模型 {@code elements} 数组，将每个元素转换为像素盒。
     * <p>
     * 元素需含 {@code from} / {@code to}；含角度非零 {@code rotation} 时
     * 先对 8 个角点执行绕轴心旋转再取外接轴对齐盒，精确表达旋转后的范围。
     * </p>
     *
     * @param elements 模型 elements 数组
     * @return 元素像素盒列表（跳过缺失 from/to 的无效元素）
     */
    private List<PixelBox> parseElements(JsonArray elements) {
        List<PixelBox> boxes = new ArrayList<>();
        for (JsonElement elementElement : elements) {
            JsonObject element = elementElement.getAsJsonObject();
            if (!element.has("from") || !element.has("to")) {
                continue;
            }
            double[] from = readVec3(element.getAsJsonArray("from"));
            double[] to = readVec3(element.getAsJsonArray("to"));
            boxes.add(parseElementBox(element, from, to));
        }
        return boxes;
    }

    /**
     * 解析单个模型元素为像素盒（应用元素级旋转）。
     *
     * @param element 元素 JSON 对象
     * @param from    元素最小角（像素）
     * @param to      元素最大角（像素）
     * @return 元素旋转后的外接轴对齐盒
     */
    private PixelBox parseElementBox(JsonObject element, double[] from, double[] to) {
        if (!element.has("rotation") || !element.get("rotation").isJsonObject()) {
            return PixelBox.of(from[0], from[1], from[2], to[0], to[1], to[2]);
        }
        JsonObject rotation = element.getAsJsonObject("rotation");
        double angle = rotation.get("angle").getAsDouble();
        if (angle == 0.0) {
            return PixelBox.of(from[0], from[1], from[2], to[0], to[1], to[2]);
        }
        String axis = rotation.get("axis").getAsString();
        double[] origin = rotation.has("origin")
                ? readVec3(rotation.getAsJsonArray("origin"))
                : new double[]{BlockShape.CENTER, BlockShape.CENTER, BlockShape.CENTER};
        return rotatedBounds(from, to, axis, angle, origin);
    }

    /**
     * 对元素 8 个角点执行绕轴心旋转，并求旋转后角点的外接轴对齐盒。
     * <p>
     * 缺失元素自身轴心时按方块中心旋转（与渲染期 Blockbench 语义一致）。
     * </p>
     *
     * @param from   元素最小角（像素）
     * @param to     元素最大角（像素）
     * @param axis   旋转轴（{@code "x"} / {@code "y"} / {@code "z"}）
     * @param angle  旋转角度（度）
     * @param origin 旋转轴心（像素）
     * @return 旋转后 8 角点的外接盒
     */
    private PixelBox rotatedBounds(double[] from, double[] to, String axis, double angle, double[] origin) {
        double[] min = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
        double[] max = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (int[] mask : CORNER_MASK) {
            double[] corner = new double[]{
                    mask[0] == 0 ? from[0] : to[0],
                    mask[1] == 0 ? from[1] : to[1],
                    mask[2] == 0 ? from[2] : to[2]
            };
            double[] rotated = rotateCorner(corner, axis, Math.toRadians(angle), origin);
            for (int i = 0; i < 3; i++) {
                min[i] = Math.min(min[i], rotated[i]);
                max[i] = Math.max(max[i], rotated[i]);
            }
        }
        return PixelBox.of(min[0], min[1], min[2], max[0], max[1], max[2]);
    }

    /**
     * 绕轴心点旋转单个角点（右手系，绕轴反向按 Blockbench / Minecraft 约定）。
     *
     * @param point   待旋转点
     * @param axis    旋转轴标识
     * @param radians 旋转角（弧度）
     * @param origin  旋转轴心
     * @return 旋转后的新点坐标
     */
    private double[] rotateCorner(double[] point, String axis, double radians, double[] origin) {
        double x = point[0] - origin[0];
        double y = point[1] - origin[1];
        double z = point[2] - origin[2];
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double rx;
        double ry;
        double rz;
        switch (axis) {
            case "x" -> {
                rx = x;
                ry = y * cos - z * sin;
                rz = y * sin + z * cos;
            }
            case "y" -> {
                rx = x * cos + z * sin;
                ry = y;
                rz = -x * sin + z * cos;
            }
            default -> {
                rx = x * cos - y * sin;
                ry = x * sin + y * cos;
                rz = z;
            }
        }
        return new double[]{rx + origin[0], ry + origin[1], rz + origin[2]};
    }

    // ==================== 资源读取 ====================

    /**
     * 从 classpath 读取并解析 JSON 对象。
     * <p>
     * 路径基于 {@code assets/...} 资源布局，资源随模组打包进入运行时 classpath，
     * 通过 {@link Class#getResourceAsStream(String)} + 全限定资源名命中；
     * 文件缺失或解析异常时返回 null。
     * </p>
     *
     * @param path classpath 资源路径（以 {@code /assets/} 开头）
     * @return JSON 根对象；读取失败返回 null
     */
    private JsonObject readJson(String path) {
        try (InputStream in = ShapeResolver.class.getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            return GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonObject.class);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 读取长度为 3 的 JSON 数组为 double 数组（坐标/向量）。
     *
     * @param array JSON 数组
     * @return 三元 double 数组
     */
    private double[] readVec3(JsonArray array) {
        return new double[]{
                array.get(0).getAsDouble(),
                array.get(1).getAsDouble(),
                array.get(2).getAsDouble()
        };
    }

    /**
     * 构建方块 blockstate 的 classpath 资源路径。
     *
     * @param blockId 方块注册标识
     * @return blockstate JSON 资源路径
     */
    private String blockStatePath(Identifier blockId) {
        return "/assets/" + blockId.getNamespace() + "/blockstates/" + blockId.getPath() + ".json";
    }

    /**
     * 构建模型文件的 classpath 资源路径。
     * <p>
     * 模型标识的 path 段即相对 {@code models/} 的定位（如 {@code block/bench01}）。
     * </p>
     *
     * @param modelId 模型标识
     * @return 模型 JSON 资源路径
     */
    private String modelPath(Identifier modelId) {
        return "/assets/" + modelId.getNamespace() + "/models/" + modelId.getPath() + ".json";
    }

    /**
     * 模型引用记录：模型标识与变体级轴旋转角（blockstate 中声明的 x/y）。
     *
     * @param modelId   模型标识
     * @param xRotation 绕 X 轴旋转角（度）
     * @param yRotation 绕 Y 轴旋转角（度）
     */
    private record ModelRef(Identifier modelId, int xRotation, int yRotation) {
    }
}