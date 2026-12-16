package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.ChineseCoreBuildingMod;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * 街道护栏 / 路障设施方块注册中心（语义化聚类）。
 * <p>
 * 集中注册从美术资源批次
 * {@code Register-Resource/-（制作中）设施_街道(护栏）/} 导入的
 * 24 个方块（17 个基础方块 + 7 个纹理变种），按设施语义分为四类：
 * <ul>
 *     <li><b>护栏类</b>：铁马、城市护栏 01/02/03、施工围挡、拒马护栏</li>
 *     <li><b>路障类</b>：路障 01/02/03、防撞桶、钢管挡车器</li>
 *     <li><b>隔离设施类</b>：道口桩、水马</li>
 *     <li><b>升降柱类</b>：升降柱（多状态交互，空手右键切换升/降，模型变体随状态切换）</li>
 *     <li><b>其他街道设施</b>：石墩子、指引牌、减速带、停车检查</li>
 * </ul>
 * 所有方块统一复用 {@link StreetFurnitureBlock} + 对应模型 JSON，
 * 碰撞/选择箱由模型自动解析（{@code ModelShapeStreetBlock}），无需任何形状代码。
 * 多贴图变种使用同一模型的纹理覆盖机制（{@code StatefulTextureProvider}），
 * 纹理变量→贴图映射单点定义在 {@link TextureVariantRegistry}，
 * 与客户端模型解析器（{@code BenchVariantModelResolver}）同源复用。
 * </p>
 * <p>
 * 注册时机：成员全部为 {@code public static final} 的静态字段，被 {@link #initialize()}
 * 显式触发类加载后完成全部注册（含自动创建对应 BlockItem），
 * 由 {@link com.chinesecorebuilding.block.ChineseCoreBuildingBlocks#initialize()} 在
 * 创建物品组之前调用，保证创造模式物品栏能遍历到所有方块。
 * </p>
 * <p>
 * 遵循开闭原则：本类新增方块只需追加静态字段，不修改任何既有公共 API。
 * </p>
 *
 * @see StreetFurnitureBlock
 * @see TextureVariantRegistry
 */
public final class StreetGuardrailBlocks {

    /** 路口设施统一方块属性（硬度 4.0，非不透明，与既有街道设施一致）。 */
    private static final FabricBlockSettings SETTINGS = FabricBlockSettings.create().strength(4.0f).nonOpaque();

    // ==================== 护栏类 ====================

    /** 铁马（马路上常见的镀锌铁栅栏，含骑士马造型护栏板）。 */
    public static final Block cavalry = register("cavalry", new StreetFurnitureBlock(SETTINGS));
    /** 铁马（黄色变种）。 */
    public static final Block cavalry_yellow = register("cavalry_yellow",
            new StreetFurnitureBlock(SETTINGS, TextureVariantRegistry.cavalryYellowOverrides()));

    /** 城市护栏 01（默认蓝白配色护栏板）。 */
    public static final Block city_guardrail01 = register("city_guardrail01", new StreetFurnitureBlock(SETTINGS));
    /** 城市护栏 02（默认蓝色配色护栏板）。 */
    public static final Block city_guardrail02 = register("city_guardrail02", new StreetFurnitureBlock(SETTINGS));
    /** 城市护栏 02（白色变种）。 */
    public static final Block city_guardrail02_white = register("city_guardrail02_white",
            new StreetFurnitureBlock(SETTINGS, TextureVariantRegistry.cityGuardrail02WhiteOverrides()));
    /** 城市护栏 03（默认黑色配色护栏板）。 */
    public static final Block city_guardrail03 = register("city_guardrail03", new StreetFurnitureBlock(SETTINGS));
    /** 城市护栏 03（灰白变种）。 */
    public static final Block city_guardrail03_cinerous = register("city_guardrail03_cinerous",
            new StreetFurnitureBlock(SETTINGS, TextureVariantRegistry.cityGuardrail03CinerousOverrides()));

    /** 施工围挡（施工区域隔离面板）。 */
    public static final Block construction_fence = register("construction_fence", new StreetFurnitureBlock(SETTINGS));
    /** 拒马护栏（带交叉斜撑的路障式护栏）。 */
    public static final Block knife_rest = register("knife_rest", new StreetFurnitureBlock(SETTINGS));

    // ==================== 路障类 ====================

    /** 路障 01。 */
    public static final Block barricade01 = register("barricade01", new StreetFurnitureBlock(SETTINGS));
    /** 路障 02。 */
    public static final Block barricade02 = register("barricade02", new StreetFurnitureBlock(SETTINGS));
    /** 路障 03。 */
    public static final Block barricade03 = register("barricade03", new StreetFurnitureBlock(SETTINGS));
    /** 防撞桶（灌水式警示桶）。 */
    public static final Block crash_barrel = register("crash_barrel", new StreetFurnitureBlock(SETTINGS));
    /** 钢管挡车器（默认白色钢管）。 */
    public static final Block steel_pipe_car_stopper = register("steel_pipe_car_stopper", new StreetFurnitureBlock(SETTINGS));
    /** 钢管挡车器（黄色变种）。 */
    public static final Block steel_pipe_car_stopper_yellow = register("steel_pipe_car_stopper_yellow",
            new StreetFurnitureBlock(SETTINGS, TextureVariantRegistry.steelPipeCarStopperYellowOverrides()));

    // ==================== 隔离设施类 ====================

    /** 道口桩（路口隔离桩）。 */
    public static final Block crossing_piles = register("crossing_piles", new StreetFurnitureBlock(SETTINGS));
    /** 水马（灌水式隔离墩，默认红色）。 */
    public static final Block water_safety_barriers = register("water_safety_barriers", new StreetFurnitureBlock(SETTINGS));
    /** 水马（黄色变种）。 */
    public static final Block water_safety_barriers_yellow = register("water_safety_barriers_yellow",
            new StreetFurnitureBlock(SETTINGS, TextureVariantRegistry.waterSafetyBarriersYellowOverrides()));

    // ==================== 升降柱类（多状态交互） ====================

    /** 升降柱（可升降式路障柱，空手右键切换升/降状态，模型变体随状态切换）。 */
    public static final Block bollard = register("bollard", new BollardBlock(SETTINGS));

    // ==================== 其他街道设施 ====================

    /** 石墩子（默认浅色石材）。 */
    public static final Block stone_stump = register("stone_stump", new StreetFurnitureBlock(SETTINGS));
    /** 石墩子（深色石材变种）。 */
    public static final Block stone_stump_02 = register("stone_stump_02",
            new StreetFurnitureBlock(SETTINGS, TextureVariantRegistry.stoneStump02Overrides()));
    /** 指引牌（默认蓝色版面）。 */
    public static final Block signboard = register("signboard", new StreetFurnitureBlock(SETTINGS));
    /** 指引牌（黄色面板变种）。 */
    public static final Block signboard_yellow = register("signboard_yellow",
            new StreetFurnitureBlock(SETTINGS, TextureVariantRegistry.signboardYellowOverrides()));
    /** 减速带。 */
    public static final Block speed_bumps = register("speed_bumps", new StreetFurnitureBlock(SETTINGS));
    /** 停车检查（停车位检查装置）。 */
    public static final Block parking_check = register("parking_check", new StreetFurnitureBlock(SETTINGS));

    /** 私有构造函数，防止实例化。 */
    private StreetGuardrailBlocks() {
    }

    /**
     * 初始化入口。
     * <p>
     * 调用此方法会触发本类加载，使所有静态常量（方块实例）被初始化并注册，
     * 配合物品创建时的 BlockItem 自动注入。由
     * {@link com.chinesecorebuilding.block.ChineseCoreBuildingBlocks#initialize()} 调用，
     * 确保在物品组创建之前完成注册。
     * </p>
     */
    public static void initialize() {
        // 静态字段初始化即完成全部注册，本方法仅作为显式触发点
    }

    /**
     * 注册单个方块及其对应方块物品。
     * <p>
     * 执行两步注册：先注册到方块注册表（ID {@code chinese-core-building:path}），
     * 再自动创建 {@link BlockItem} 注入物品注册表。
     * </p>
     *
     * @param <T>   方块类型
     * @param path  注册名（如 {@code "city_guardrail01"}）
     * @param block 方块实例
     * @return 传入的方块实例
     */
    private static <T extends Block> T register(String path, T block) {
        Registry.register(Registries.BLOCK, Identifier.of(ChineseCoreBuildingMod.MOD_ID, path), block);
        Registry.register(Registries.ITEM, Identifier.of(ChineseCoreBuildingMod.MOD_ID, path), new BlockItem(block, new Item.Settings()));
        return block;
    }
}