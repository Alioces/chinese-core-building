package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.ChineseCoreBuildingMod;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 街道设施变种批量注册工具类。
 * <p>
 * 聚合 bench03 / bench04、公交站系列、告示板01、盲道系列共有的
 * 变种常量、纹理覆盖映射生成与批量注册逻辑，完全遵循
 * {@link BenchWoodVariant} 的「静态工具类 + registerAll」范式。
 * </p>
 * <p>
 * 变种实现原理：
 * <ul>
 *   <li>每个变种注册为独立方块（如 {@code bench03_2}、{@code bus_stop_roof02}），
 *       复用对应基础方块类 + 静态纹理覆盖构造（{@code StatefulTextureProvider}）。</li>
 *   <li>变种模型几何通过代码构造「父继承」空 elements 模型获得（见 client 侧解析器），
 *       本类只负责把「纹理变量 → 贴图路径」的覆盖映射单点定义清楚，
 *       供注册与模型解析两处复用，保证「方块看到的贴图」与「模型渲染的贴图」同源。</li>
 *   <li>所有变种贴图资源已存在（见 {@code textures/block/}），本类不产生任何资源文件。</li>
 * </ul>
 * </p>
 * <p>
 * 纹理变量映射明细（从各基础模型 JSON 的 {@code textures} 段逐一确认）：
 * <pre>
 * 系列                    变量        默认贴图                    变种（新增注册）
 * bench03（全形状统一）    "0"         bench03_1                  bench03_2 / bench03_3
 * bench04                 "1"         bench04_1                  bench04_2 / bench04_3
 * bus_stop_notice_board   "3"         01                         bus_stop_notice_board02
 * bus_stop_roof           "1"         01                         bus_stop_roof02
 * bus_stop_roof_bracket   "0"         01                         bus_stop_roof_bracket02
 * bus_stop_pole（三形状）  主"2"左"0"右"1"  主02/端01              bus_stop_pole01 / bus_stop_pole02
 * notice_board_01         "2"         03                         notice_board_01_1 / notice_board_01_2
 * tactile_paving_tile01   "3"         gray                       tactile_paving_tile01_yellow
 * tactile_paving_tile02   "3"         gray                       tactile_paving_tile02_2
 * utility_pole（单形状）   "0"         utility_pole               utility_pole_ground
 * </pre>
 * 注：utility_pole 基础块使用纯柱身贴图 {@code utility_pole.png}；
 * 带墙面底座外观的 {@code utility_pole-ground.png} 作为独立变种
 * {@code utility_pole_ground} 注册，两者对称补充完整链路。
 * </p>
 *
 * @see BenchWoodVariant
 * @see BenchTexturedBlock
 * @see UtilityPoleBlock
 * @see StatefulTextureProvider
 */
public final class TextureVariantRegistry {

    // ==================== 纹理变量常量（与各基础模型 JSON 一一对应） ====================

    /** bench03 全系列统一纹理变量名。 */
    private static final String BENCH03_VAR = "0";
    /** bench04 主模型纹理变量名。 */
    private static final String BENCH04_VAR = "1";
    /** 公交站公告牌纹理变量名。 */
    private static final String NOTICE_BOARD_BUS_STOP_VAR = "3";
    /** 公交站顶棚纹理变量名。 */
    private static final String BUS_STOP_ROOF_VAR = "1";
    /** 公交站顶棚支架纹理变量名。 */
    private static final String BUS_STOP_ROOF_BRACKET_VAR = "0";
    /** 公交站柱主模型纹理变量名。 */
    private static final String POLE_MAIN_VAR = "2";
    /** 公交站柱 left 连接模型纹理变量名。 */
    private static final String POLE_LEFT_VAR = "0";
    /** 公交站柱 right 连接模型纹理变量名。 */
    private static final String POLE_RIGHT_VAR = "1";
    /** 告示板01 纹理变量名。 */
    private static final String NOTICE_BOARD_01_VAR = "2";
    /** 盲道系列纹理变量名。 */
    private static final String TACTILE_PAVING_VAR = "3";
    /** 电线杆主模型纹理变量名。 */
    private static final String UTILITY_POLE_VAR = "0";
    /** 所有模型共有的粒子纹理变量名。 */
    private static final String PARTICLE_VAR = "particle";
    /** 铁马 / 城市护栏 02 / 03 / 钢管挡车器 主模型纹理变量名。 */
    private static final String GUARDRAIL_MAIN_VAR = "1";
    /** 指引牌主模型纹理变量名。 */
    private static final String SIGNBOARD_MAIN_VAR = "2";
    /** 石墩子主模型纹理变量名。 */
    private static final String STONE_STUMP_VAR = "3";
    /** 水马主模型纹理变量名（同时复用为粒子纹理来源）。 */
    private static final String WATER_SAFETY_MAIN_VAR = "0";

    // ==================== 变种列表 ====================

    /** 长椅03 变种序号（贴图 bench03_2 / bench03_3）。 */
    private static final List<String> BENCH03_VARIANTS = Collections.unmodifiableList(Arrays.asList("2", "3"));
    /** 长椅04 变种序号（贴图 bench04_2 / bench04_3）。 */
    private static final List<String> BENCH04_VARIANTS = Collections.unmodifiableList(Arrays.asList("2", "3"));
    /** 告示板01 变种序号（贴图 notice_board_01_1 / notice_board_01_2，基础块默认展示 _3）。 */
    private static final List<String> NOTICE_BOARD_01_VARIANTS = Collections.unmodifiableList(Arrays.asList("1", "2"));
    /** 公交站柱变种序号（贴图 bus_stop_pole01 / bus_stop_pole02）。 */
    private static final List<String> BUS_STOP_POLE_VARIANTS = Collections.unmodifiableList(Arrays.asList("01", "02"));

    /** 方块统一属性（强度 4.0，非不透明，匹配原有街道设施注册）。 */
    private static final FabricBlockSettings VARIANT_SETTINGS = FabricBlockSettings.create().strength(4.0f).nonOpaque();

    /** 私有构造函数，防止实例化。 */
    private TextureVariantRegistry() {
    }

    /**
     * 生成带命名空间的纹理路径。
     * <p>
     * 格式：{@code chinese-core-building:block/{name}}。
     * </p>
     *
     * @param name 贴图文件名（不含扩展名，如 {@code "bench03_2"}）
     * @return 带命名空间的完整纹理路径
     */
    public static String texturePath(String name) {
        return ChineseCoreBuildingMod.MOD_ID + ":block/" + name;
    }

    /**
     * 为 bench03 系列生成指定变种的纹理覆盖映射。
     * <p>
     * bench03 全部模型变体（主 / left / right / long）统一使用纹理变量 {@code "0"}，
     * 无独立端头贴图文件。
     * </p>
     *
     * @param variant 变种序号（如 {@code "2"}）
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> bench03Overrides(String variant) {
        String mainTex = texturePath("bench03_" + variant);
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(BENCH03_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为 bench04 系列生成指定变种的纹理覆盖映射。
     * <p>
     * bench04 仅主模型一个形状，纹理变量为 {@code "1"}。
     * </p>
     *
     * @param variant 变种序号（如 {@code "2"}）
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> bench04Overrides(String variant) {
        String mainTex = texturePath("bench04_" + variant);
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(BENCH04_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为公交站公告牌生成 02 变种的纹理覆盖映射。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> busStopNoticeBoardOverrides() {
        String mainTex = texturePath("bus_stop_notice_board02");
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(NOTICE_BOARD_BUS_STOP_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为公交站顶棚生成 02 变种的纹理覆盖映射。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> busStopRoofOverrides() {
        String mainTex = texturePath("bus_stop_roof02");
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(BUS_STOP_ROOF_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为公交站顶棚支架生成 02 变种的纹理覆盖映射。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> busStopRoofBracketOverrides() {
        String mainTex = texturePath("bus_stop_roof_bracket02");
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(BUS_STOP_ROOF_BRACKET_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为公交站柱生成指定变种的纹理覆盖映射。
     * <p>
     * 公交站柱有三个模型形状：主（变量 {@code "2"}）、left（变量 {@code "0"}）、
     * right（变量 {@code "1"}），变种对这三个变量统一指向同一张贴图，
     * 使整根柱子（含连接端）使用一致的外观。
     * </p>
     *
     * @param variant 变种序号（如 {@code "01"}）
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> busStopPoleOverrides(String variant) {
        String mainTex = texturePath("bus_stop_pole" + variant);
        Map<String, String> overrides = new HashMap<>(4);
        overrides.put(POLE_MAIN_VAR, mainTex);
        overrides.put(POLE_LEFT_VAR, mainTex);
        overrides.put(POLE_RIGHT_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为告示板01 生成指定变种的纹理覆盖映射。
     * <p>
     * 告示板01 仅主模型一个形状，纹理变量为 {@code "2"}；基础块默认展示 {@code _3} 贴图，
     * 本方法用于 {@code _1} / {@code _2} 两个变种。
     * </p>
     *
     * @param variant 变种序号（如 {@code "1"}）
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> noticeBoard01Overrides(String variant) {
        String mainTex = texturePath("notice_board_01_" + variant);
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(NOTICE_BOARD_01_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为盲道01 生成黄色变种的纹理覆盖映射。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> tactilePaving01YellowOverrides() {
        String mainTex = texturePath("tactile_paving_tile01_yellow");
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(TACTILE_PAVING_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为盲道02 生成 02 变种的纹理覆盖映射。
     * <p>
     * 盲道02 的 02 变种贴图文件名为 {@code tactile_paving_tile02}（作者未用 *_02 后缀命名），
     * 基础块默认展示 {@code _gray} 贴图；此处覆盖到 {@code tactile_paving_tile02} 即可。
     * 变种注册名使用 {@code tactile_paving_tile02_2}，与父模型回退规则（按 {@code _}
     * 后缀逐段剥离）兼容。
     * </p>
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> tactilePaving02Overrides() {
        String mainTex = texturePath("tactile_paving_tile02");
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(TACTILE_PAVING_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为电线杆带底座变种生成纹理覆盖映射。
     * <p>
     * 将主模型纹理变量 {@code "0"} 覆盖为独立的外观贴图
     * {@code utility_pole-ground.png}（含地面底座设计的第二套电线杆外观），
     * 粒子变量同步覆盖保持取色一致；基础块 {@code utility_pole} 使用
     * 无底座贴图 {@code utility_pole.png}，两者构成两个独立方块变种。
     * </p>
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> utilityPoleGroundOverrides() {
        String mainTex = texturePath("utility_pole-ground");
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(UTILITY_POLE_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    // ==================== 护栏 / 路障 / 隔离设施 系列（街道护栏批次） ====================

    /**
     * 生成「单主变量 + 粒子变量统一覆盖同一贴图」的覆盖映射。
     * <p>
     * 街道护栏批次的大部分模型仅一个主纹理变量，变种只需把该变量与粒子变量
     * 指向同一张变种贴图，本方法聚合这一通用构造，消除各系列工厂的重复代码。
     * </p>
     *
     * @param mainVar     主纹理变量名（不带 # 前缀，与基础模型 JSON 的 textures 键对应）
     * @param textureName 变种贴图文件名（不含扩展名，如 {@code "cavalry_yellow"}）
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    private static Map<String, String> singleTextureOverrides(String mainVar, String textureName) {
        String mainTex = texturePath(textureName);
        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(mainVar, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为铁马生成黄色变种的纹理覆盖映射（主变量 {@code "1"}）。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> cavalryYellowOverrides() {
        return singleTextureOverrides(GUARDRAIL_MAIN_VAR, "cavalry_yellow");
    }

    /**
     * 为城市护栏02 生成白色变种的纹理覆盖映射（主变量 {@code "1"}）。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> cityGuardrail02WhiteOverrides() {
        return singleTextureOverrides(GUARDRAIL_MAIN_VAR, "city_guardrail02_white");
    }

    /**
     * 为城市护栏03 生成灰白变种的纹理覆盖映射（主变量 {@code "1"}）。
     * <p>
     * 变种贴图文件名为 {@code city_guardrail03_cinerous}（作者未用 *_black 之外的
     * 常规后缀命名，保持原始文件名不变，仅作为覆盖目标）。
     * </p>
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> cityGuardrail03CinerousOverrides() {
        return singleTextureOverrides(GUARDRAIL_MAIN_VAR, "city_guardrail03_cinerous");
    }

    /**
     * 为钢管挡车器生成黄色变种的纹理覆盖映射（主变量 {@code "1"}）。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> steelPipeCarStopperYellowOverrides() {
        return singleTextureOverrides(GUARDRAIL_MAIN_VAR, "steel_pipe_car_stopper_yellow");
    }

    /**
     * 为水马生成黄色变种的纹理覆盖映射（主变量 {@code "0"}）。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> waterSafetyBarriersYellowOverrides() {
        return singleTextureOverrides(WATER_SAFETY_MAIN_VAR, "water_safety_barriers_yellow");
    }

    /**
     * 为石墩子生成 02 变种的纹理覆盖映射（主变量 {@code "3"}）。
     * <p>
     * 基础块默认使用 {@code stone_stump01} 贴图，本方法覆盖到深色石材
     * {@code stone_stump02}。
     * </p>
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> stoneStump02Overrides() {
        return singleTextureOverrides(STONE_STUMP_VAR, "stone_stump02");
    }

    /**
     * 为指引牌生成黄色面板变种的纹理覆盖映射（主变量 {@code "2"}）。
     *
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> signboardYellowOverrides() {
        return singleTextureOverrides(SIGNBOARD_MAIN_VAR, "signboard_yellow");
    }

    /**
     * 批量注册所有目标系列的变种方块。
     * <p>
     * 注册范围：
     * <ul>
     *   <li>长椅03：bench03_2、bench03_3（连接型，复用 {@link BenchTexturedBlock}）</li>
     *   <li>长椅04：bench04_2、bench04_3（独立型，复用 {@link Bench04Block}）</li>
     *   <li>公交站：bus_stop_notice_board02、bus_stop_roof02、bus_stop_roof_bracket02、
     *       bus_stop_pole01、bus_stop_pole02</li>
     *   <li>告示板01：notice_board_01_1、notice_board_01_2</li>
     *   <li>盲道：tactile_paving_tile01_yellow、tactile_paving_tile02_2</li>
     *   <li>电线杆：utility_pole_ground（带底座外观变种，复用 {@link UtilityPoleBlock}，
     *       基础块 utility_pole 仍由 {@code UtilityPoleBlock} 单独注册）</li>
     * </ul>
     * 每个变种注册独立方块与对应 BlockItem。
     * </p>
     *
     * @return 包含所有已注册方块的不可变 Map（key 为注册名，方便物品组遍历）
     */
    public static Map<String, Block> registerAll() {
        Map<String, Block> registered = new LinkedHashMap<>();

        // ------ 长椅03（连接型） ------
        for (String variant : BENCH03_VARIANTS) {
            String name = "bench03_" + variant;
            registered.put(name, registerVariant(name, new BenchTexturedBlock(VARIANT_SETTINGS, bench03Overrides(variant))));
        }

        // ------ 长椅04（无连接） ------
        for (String variant : BENCH04_VARIANTS) {
            String name = "bench04_" + variant;
            registered.put(name, registerVariant(name, new Bench04Block(VARIANT_SETTINGS, bench04Overrides(variant))));
        }

        // ------ 公交站系列 ------
        registered.put("bus_stop_notice_board02",
                registerVariant("bus_stop_notice_board02", new BusStopNoticeBoardBlock(VARIANT_SETTINGS, busStopNoticeBoardOverrides())));
        registered.put("bus_stop_roof02",
                registerVariant("bus_stop_roof02", new BusStopRoofBlock(VARIANT_SETTINGS, busStopRoofOverrides())));
        registered.put("bus_stop_roof_bracket02",
                registerVariant("bus_stop_roof_bracket02", new BusStopRoofBracketBlock(VARIANT_SETTINGS, busStopRoofBracketOverrides())));
        for (String variant : BUS_STOP_POLE_VARIANTS) {
            String name = "bus_stop_pole" + variant;
            registered.put(name, registerVariant(name, new BusStopPoleBlock(VARIANT_SETTINGS, busStopPoleOverrides(variant))));
        }

        // ------ 告示板01 ------
        for (String variant : NOTICE_BOARD_01_VARIANTS) {
            String name = "notice_board_01_" + variant;
            registered.put(name, registerVariant(name, new NoticeBoardBlock(VARIANT_SETTINGS, noticeBoard01Overrides(variant))));
        }

        // ------ 盲道系列 ------
        registered.put("tactile_paving_tile01_yellow",
                registerVariant("tactile_paving_tile01_yellow", new TactilePavingBlock(VARIANT_SETTINGS, tactilePaving01YellowOverrides())));
        registered.put("tactile_paving_tile02_2",
                registerVariant("tactile_paving_tile02_2", new TactilePavingBlock(VARIANT_SETTINGS, tactilePaving02Overrides())));

        // ------ 电线杆带底座变种 ------
        registered.put("utility_pole_ground",
                registerVariant("utility_pole_ground", new UtilityPoleBlock(VARIANT_SETTINGS, utilityPoleGroundOverrides())));

        return Collections.unmodifiableMap(registered);
    }

    /**
     * 注册单个变种方块及其对应方块物品。
     * <p>
     * 执行两步注册：先注册到方块注册表（ID {@code chinese-core-building:path}），
     * 再自动创建 {@link BlockItem} 注入物品注册表。
     * </p>
     *
     * @param path  注册名（如 {@code "bench03_2"}）
     * @param block 变种方块实例
     * @param <T>   方块类型
     * @return 传入的方块实例
     */
    private static <T extends Block> T registerVariant(String path, T block) {
        Registry.register(Registries.BLOCK, Identifier.of(ChineseCoreBuildingMod.MOD_ID, path), block);
        Registry.register(Registries.ITEM, Identifier.of(ChineseCoreBuildingMod.MOD_ID, path), new BlockItem(block, new Item.Settings()));
        return block;
    }
}