package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.handler.TextureOverrideSupport;

import java.util.Collections;
import java.util.Map;

/**
 * 公交站公告牌方块。
 * <p>
 * 公交站的装饰性公告牌，放置时面向玩家。
 * 与 {@link BusStopSignBlock}（公交站牌）语义不同，独立注册为单独类。
 * 继承 {@link ModelShapeStreetBlock} 获得 Directional + Layered + Offset 默认能力，
 * 碰撞箱 / 选择箱由模型 JSON 自动计算（{@code ShapeProvider.ofModel()}）。
 * 同时实现 {@link StatefulTextureProvider}，支持静态纹理覆盖：
 * 一个实例对应一个变种（bus_stop_notice_board / bus_stop_notice_board02），
 * 覆盖映射在模型加载阶段写入纹理表，无需为每个变种维护重复几何 JSON。
 * </p>
 *
 * @see BusStopSignBlock
 * @see StatefulTextureProvider
 * @see ModelShapeStreetBlock
 */
public class BusStopNoticeBoardBlock extends ModelShapeStreetBlock implements StatefulTextureProvider {

    /** 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，用于基础实例）。
     *
     * @param settings 方块属性配置
     */
    public BusStopNoticeBoardBlock(Settings settings) {
        this(settings, Collections.emptyMap());
    }

    /**
     * 构造函数（带静态纹理覆盖，用于变种实例）。
     *
     * @param settings         方块属性配置
     * @param textureOverrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖
     */
    public BusStopNoticeBoardBlock(Settings settings, Map<String, String> textureOverrides) {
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
}