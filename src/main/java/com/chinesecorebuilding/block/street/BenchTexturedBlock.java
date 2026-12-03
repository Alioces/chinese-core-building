package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;

import java.util.Map;

/**
 * 带静态材质支持的连接型长椅方块。
 * <p>
 * 继承 {@link BenchBlock} 获得轴向连接能力（朝向 + 左右连接），
 * 同时实现 {@link StatefulTextureProvider} 接口，在模型加载阶段
 * 将构造时指定的纹理覆盖映射写入模型纹理表。
 * </p>
 * <p>
 * 一个实例对应一个木材变种（如 bench01_acacia、bench02_bamboo），
 * 覆盖映射需要包含该方块所有模型变体（主/left/right/long）使用的纹理变量：
 * <ul>
 *     <li>bench01 系列：主模型用 {@code "0"}、left 用 {@code "25"}、right 用 {@code "2"}、long 用 {@code "21"}</li>
 *     <li>bench02 系列：全部模型变体统一用 {@code "0"}</li>
 * </ul>
 * </p>
 *
 * @see BenchBlock
 * @see StatefulTextureProvider
 */
public class BenchTexturedBlock extends BenchBlock implements StatefulTextureProvider {

    /** 纹理变量名到贴图路径的覆盖映射（键不带 # 前缀，如 "0"、"25"、"particle"）。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数。
     *
     * @param settings          方块属性配置（材质、碰撞、硬度等）
     * @param textureOverrides  纹理变量名到贴图路径的覆盖映射（键不带 # 前缀）
     */
    public BenchTexturedBlock(Settings settings, Map<String, String> textureOverrides) {
        super(settings);
        this.textureOverrides = textureOverrides;
    }

    /**
     * 返回静态贴图覆盖处理器。
     * <p>
     * 将构造时传入的覆盖映射的键加上 {@code #} 前缀后返回，
     * 适配 {@code StatefulTextureProvider} 接口的契约（键需带 #）。
     * </p>
     *
     * @return 返回 {@code #变量名 → 贴图路径} 的覆盖映射
     */
    @Override
    public TextureOverrideHandler getTextureOverrideHandler() {
        return (state) -> {
            Map<String, String> withPrefix = new java.util.HashMap<>(textureOverrides.size());
            for (Map.Entry<String, String> entry : textureOverrides.entrySet()) {
                withPrefix.put("#" + entry.getKey(), entry.getValue());
            }
            return withPrefix;
        };
    }
}