package com.chinesecorebuilding.util.handler;

import net.minecraft.block.BlockState;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 静态贴图覆盖处理器工具类。
 * <p>
 * 为「一个方块实例绑定一组固定贴图」的场景提供共享工厂方法，
 * 消除各带纹理变种方块类中重复的「键加 # 前缀」逻辑。
 * </p>
 * <p>
 * 语义：将新的覆盖映射所有键加上 {@code #} 前缀，生成
 * {@link TextureOverrideHandler}，供 {@link com.chinesecorebuilding.block.properties.model.StatefulTextureProvider}
 * 在模型烘焙阶段写入模型纹理表。
 * </p>
 *
 * @see TextureOverrideHandler
 */
public final class TextureOverrideSupport {

    /** 私有构造函数，防止实例化。 */
    private TextureOverrideSupport() {
    }

    /**
     * 根据覆盖映射生成静态贴图覆盖处理器。
     * <p>
     * 返回的处理器忽略方块状态，始终返回同一份覆盖映射
     * （键已补全 {@code #} 前缀），并包装为不可变映射防改动。
     * </p>
     *
     * @param overrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射
     * @return 静态贴图覆盖处理器
     */
    public static TextureOverrideHandler staticHandler(Map<String, String> overrides) {
        Map<String, String> prefixed = new HashMap<>(overrides.size());
        for (Map.Entry<String, String> entry : overrides.entrySet()) {
            prefixed.put("#" + entry.getKey(), entry.getValue());
        }
        Map<String, String> immutable = Collections.unmodifiableMap(prefixed);
        return (BlockState state) -> immutable;
    }
}