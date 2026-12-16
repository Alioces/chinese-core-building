package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.handler.TextureOverrideSupport;

import java.util.Collections;
import java.util.Map;

/**
 * 街道设施通用方块（护栏 / 路障 / 隔离设施 等）。
 * <p>
 * 为「纯模型表达外观」的街道设施方块提供统一实现：
 * 几何由渲染模型 JSON 自动求解（继承 {@link ModelShapeStreetBlock}），
 * 因此本类不含任何形状代码，一个实例 + 一个模型 JSON 即完整定义一种设施。
 * </p>
 * <p>
 * 同时实现 {@link StatefulTextureProvider} 支持静态纹理覆盖：
 * 一个实例对应一个纹理变种（如 {@code cavalry_yellow}），
 * 覆盖映射在模型加载阶段写入纹理表；基础实例传空映射表示不覆盖。
 * 该设计同 {@link NoticeBoardBlock}（基础实例 + 变种实例共用同一类），
 * 避免为每个模型重复创建样板类。
 * </p>
 *
 * @see ModelShapeStreetBlock
 * @see NoticeBoardBlock
 * @see StatefulTextureProvider
 */
public class StreetFurnitureBlock extends ModelShapeStreetBlock implements StatefulTextureProvider {

    /** 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，用于基础实例）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public StreetFurnitureBlock(Settings settings) {
        this(settings, Collections.emptyMap());
    }

    /**
     * 构造函数（带静态纹理覆盖，用于变种实例）。
     *
     * @param settings         方块属性配置（材质、碰撞、硬度等）
     * @param textureOverrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖
     */
    public StreetFurnitureBlock(Settings settings, Map<String, String> textureOverrides) {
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