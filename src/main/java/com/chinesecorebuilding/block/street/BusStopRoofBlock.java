package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.handler.TextureOverrideSupport;
import net.minecraft.block.BlockState;

import java.util.Collections;
import java.util.Map;

/**
 * 公交站顶棚方块。
 * <p>
 * 公交站的屋顶结构，具有 Z=-16 像素的渲染偏移。
 * 继承 {@link ModelShapeStreetBlock} 接入模型自动算形：碰撞 / 选择箱由
 * blockstate / 模型 JSON 自动解析，变种模型缺失时回退继承基础模型几何；
 * 同时获得 Directional + Layered 能力，并覆写 {@link #getOffset} 提供朝向绑定的偏移。
 * </p>
 * <p>
 * 同时实现 {@link StatefulTextureProvider}，支持静态纹理覆盖：
 * 一个实例对应一个变种（bus_stop_roof / bus_stop_roof02），
 * 覆盖映射在模型加载阶段写入纹理表。
 * </p>
 * <p>
 * Z 偏移量 -16 像素（-1.0 方块单位），
 * 使屋顶模型从方块中心向后偏移以覆盖公交站完整范围。
 * </p>
 *
 * @see StatefulTextureProvider
 * @see ModelShapeStreetBlock
 */
public class BusStopRoofBlock extends ModelShapeStreetBlock implements StatefulTextureProvider {

    /** 顶棚的 Z 轴偏移量（单位：方块），-16 像素 */
    private static final float ROOF_OFFSET = -1.0f;

    /** 按朝向索引的偏移量查找表，静态初始化一次构建，运行时 O(1) 读取。 */
    private static final float[][] FACING_OFFSETS = buildFacingOffsetTable(ROOF_OFFSET);

    /** 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，用于基础实例）。
     *
     * @param settings 方块属性配置
     */
    public BusStopRoofBlock(Settings settings) {
        this(settings, Collections.emptyMap());
    }

    /**
     * 构造函数（带静态纹理覆盖，用于变种实例）。
     *
     * @param settings         方块属性配置
     * @param textureOverrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖
     */
    public BusStopRoofBlock(Settings settings, Map<String, String> textureOverrides) {
        super(settings);
        this.textureOverrides = textureOverrides;
    }

    /**
     * 返回静态贴图覆盖处理器，复用 {@link TextureOverrideSupport} 统一工厂。
     *
     * @return 纹理变量 → 贴图路径 的静态覆盖处理器
     */
    @Override
    public TextureOverrideHandler getTextureOverrideHandler() {
        return TextureOverrideSupport.staticHandler(textureOverrides);
    }

    /**
     * 根据朝向返回渲染偏移，Z 分量始终为 -1.0 方块。
     *
     * @param state 当前方块状态
     * @return 三维偏移向量 float[]{X, Y, Z}
     */
    @Override
    public float[] getOffset(BlockState state) {
        return FACING_OFFSETS[state.get(FACING).ordinal()];
    }

    /**
     * 声明使用 CUTOUT 渲染层。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
    }
}