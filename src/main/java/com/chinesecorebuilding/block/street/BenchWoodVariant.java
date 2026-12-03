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
import java.util.List;
import java.util.Map;

/**
 * 长椅木材变种工具类。
 * <p>
 * 聚合 bench01 / bench02 系列共有的木材变种常量、纹理路径生成与批量注册逻辑。
 * bench01 和 bench02 各拥有 13 种木材变种（见 {@link #WOOD_TYPES}），
 * 纹理路径命名规则由 {@link #texturePath(String, String, int)} 统一生成。
 * </p>
 * <p>
 * 纹理槽位统一使用 {@code _2}（Blockbench 导出的主槽位），
 * bench01 的 left / right 端头共用独立端头贴图（几何互为镜像），
 * long 中间段无独立纹理文件，复用主系列贴图。
 * </p>
 *
 * @see BenchTexturedBlock
 */
public final class BenchWoodVariant {

    /** 木材变种列表（13 种，对应 Minecraft 1.20.1 完整木材）。 */
    public static final List<String> WOOD_TYPES = Collections.unmodifiableList(Arrays.asList(
            "acacia",
            "bamboo",
            "birch",
            "cherry",
            "crimson",
            "dark_oak",
            "jungle",
            "mangrove",
            "oak",
            "pale_oak",
            "poplar",
            "spruce",
            "warped"
    ));

    /** 主纹理槽位（Blockbench 导出的主槽位，默认模型均引用 _2）。 */
    private static final int PRIMARY_SLOT = 2;

    /** bench01 主模型纹理变量名。 */
    private static final String BENCH01_MAIN_VAR = "0";
    /** bench01-left 端头模型纹理变量名。 */
    private static final String BENCH01_LEFT_VAR = "25";
    /** bench01-right 端头模型纹理变量名（复用 left 端头贴图，几何互为镜像）。 */
    private static final String BENCH01_RIGHT_VAR = "2";
    /** bench01-long 中间段模型纹理变量名（复用主系列贴图）。 */
    private static final String BENCH01_LONG_VAR = "21";
    /** bench02 全系列纹理变量名。 */
    private static final String BENCH02_UNIFORM_VAR = "0";
    /** 所有模型共有的粒子纹理变量名。 */
    private static final String PARTICLE_VAR = "particle";

    /** 方块统一属性（强度 4.0，非不透明，匹配原有 bench 注册）。 */
    private static final FabricBlockSettings BENCH_SETTINGS = FabricBlockSettings.create().strength(4.0f).nonOpaque();

    /** 私有构造函数，防止实例化。 */
    private BenchWoodVariant() {
    }

    /**
     * 生成纹理路径。
     * <p>
     * 格式：{@code chinese-core-building:block/{prefix}_{wood}_{slot}}
     * </p>
     *
     * @param prefix 纹理前缀（如 {@code "bench01"} 或 {@code "bench01-left"}）
     * @param wood   木材变种名（如 {@code "acacia"}）
     * @param slot   纹理槽位（主槽位为 2）
     * @return 带命名空间的完整纹理路径
     */
    public static String texturePath(String prefix, String wood, int slot) {
        return ChineseCoreBuildingMod.MOD_ID + ":block/" + prefix + "_" + wood + "_" + slot;
    }

    /**
     * 为 bench01 系列生成指定木材的纹理覆盖映射。
     * <p>
     * bench01 有 4 种模型变体，纹理变量名各不相同：
     * 主模型用 {@code "0"}、left 端头用 {@code "25"}、right 端头用 {@code "2"}、
     * long 中间段用 {@code "21"}。left / right 端头共用独立端头贴图
     * （right 几何为 left 的镜像，适用于镜像后的端头视觉），
     * long 中间段复用主系列贴图。
     * </p>
     *
     * @param wood 木材变种名
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> bench01Overrides(String wood) {
        String mainTex = texturePath("bench01", wood, PRIMARY_SLOT);
        String leftTex = texturePath("bench01-left", wood, PRIMARY_SLOT);

        Map<String, String> overrides = new HashMap<>(5);
        overrides.put(BENCH01_MAIN_VAR, mainTex);
        overrides.put(BENCH01_LEFT_VAR, leftTex);
        overrides.put(BENCH01_RIGHT_VAR, leftTex);
        overrides.put(BENCH01_LONG_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 为 bench02 系列生成指定木材的纹理覆盖映射。
     * <p>
     * bench02 全系列（主 / left / right / long）统一使用纹理变量 {@code "0"}，
     * 无独立端头纹理文件。
     * </p>
     *
     * @param wood 木材变种名
     * @return 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     */
    public static Map<String, String> bench02Overrides(String wood) {
        String mainTex = texturePath("bench02", wood, PRIMARY_SLOT);

        Map<String, String> overrides = new HashMap<>(2);
        overrides.put(BENCH02_UNIFORM_VAR, mainTex);
        overrides.put(PARTICLE_VAR, mainTex);
        return overrides;
    }

    /**
     * 批量注册 bench01 / bench02 的所有木材变种。
     * <p>
     * 遍历 {@link #WOOD_TYPES}，为每个木材类型各注册 bench01 和 bench02 两个独立方块。
     * 注册名格式：{@code bench01_{wood}} / {@code bench02_{wood}}。
     * </p>
     *
     * @param blocks 方块注册中心，用于调用其私有 register 方法
     * @return 包含所有已注册方块的不可变 Map（key 为注册名，方便物品组遍历）
     */
    public static Map<String, Block> registerAll() {
        Map<String, Block> registered = new HashMap<>(WOOD_TYPES.size() * 2);

        for (String wood : WOOD_TYPES) {
            String bench01Name = "bench01_" + wood;
            String bench02Name = "bench02_" + wood;

            Block bench01Block = Registry.register(
                    Registries.BLOCK,
                    Identifier.of(ChineseCoreBuildingMod.MOD_ID, bench01Name),
                    new BenchTexturedBlock(BENCH_SETTINGS, bench01Overrides(wood))
            );
            Registry.register(
                    Registries.ITEM,
                    Identifier.of(ChineseCoreBuildingMod.MOD_ID, bench01Name),
                    new BlockItem(bench01Block, new Item.Settings())
            );
            registered.put(bench01Name, bench01Block);

            Block bench02Block = Registry.register(
                    Registries.BLOCK,
                    Identifier.of(ChineseCoreBuildingMod.MOD_ID, bench02Name),
                    new BenchTexturedBlock(BENCH_SETTINGS, bench02Overrides(wood))
            );
            Registry.register(
                    Registries.ITEM,
                    Identifier.of(ChineseCoreBuildingMod.MOD_ID, bench02Name),
                    new BlockItem(bench02Block, new Item.Settings())
            );
            registered.put(bench02Name, bench02Block);
        }

        return Collections.unmodifiableMap(registered);
    }
}