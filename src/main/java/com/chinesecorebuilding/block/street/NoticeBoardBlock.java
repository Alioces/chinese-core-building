package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.handler.TextureOverrideSupport;

import java.util.Collections;
import java.util.Map;

/**
 * 告示板方块（notice_board_01）。
 * <p>
 * 街道信息告示设施，继承 {@link ModelShapeStreetBlock}：碰撞箱 / 选择箱由模型 JSON
 * 自动计算（{@code ShapeProvider.ofModel()}），并保留 4 向朝向、CUTOUT 渲染层。
 * 同时实现 {@link StatefulTextureProvider}，支持静态纹理覆盖：
 * 一个实例对应一个变种（notice_board_01 / notice_board_01_2 / notice_board_01_3），
 * 覆盖映射在模型加载阶段写入纹理表。
 * </p>
 *
 * @see ModelShapeStreetBlock
 * @see StatefulTextureProvider
 */
public class NoticeBoardBlock extends ModelShapeStreetBlock implements StatefulTextureProvider {

    /** 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，用于基础实例）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public NoticeBoardBlock(Settings settings) {
        this(settings, Collections.emptyMap());
    }

    /**
     * 构造函数（带静态纹理覆盖，用于变种实例）。
     *
     * @param settings         方块属性配置（材质、碰撞、硬度等）
     * @param textureOverrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖
     */
    public NoticeBoardBlock(Settings settings, Map<String, String> textureOverrides) {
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