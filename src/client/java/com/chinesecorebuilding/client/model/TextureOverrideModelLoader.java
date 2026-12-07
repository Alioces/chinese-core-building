package com.chinesecorebuilding.client.model;

import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.mojang.datafixers.util.Either;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.block.Block;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * 贴图覆盖模型加载器。
 * <p>
 * 在模型加载阶段（modifyModelOnLoad）将 {@link StatefulTextureProvider} 提供的
 * 纹理覆盖映射直接写入 {@link JsonUnbakedModel} 的 textureMap，实现「注册方块时
 * 静态指定贴图」的功能。
 * </p>
 * <p>
 * 背景：
 * <ul>
 *   <li>动态贴图管线的写入端（DynamicTexturePlugin / StatefulTextureProvider /
 *       BakedModelSpec 存储）已就绪，但缺少渲染消费端（DynamicTextureBakedModel），
 *       动态切换贴图暂不可用。</li>
 *   <li>本加载器作为静态消费端：模型加载时立即求值 handler 的 defaultState 映射，
 *       将结果写入 UnbakedModel 的纹理表，此后烘焙渲染直接使用替换后的贴图。</li>
 *   <li>1.20.1 的 blocks atlas 通过 directory source 扫描 textures/block/ 全目收录，
 *       因此替换到任意位于该目录的贴图都会被自动加载，无需额外注册。</li>
 * </ul>
 * </p>
 * <p>
 * 技术说明：1.20.1 的 {@link JsonUnbakedModel} 没有公开的 setTexture 方法（该 API 为
 * 1.21+ 新增），因此直接访问被 Access Widener 放开的 textureMap 字段引用后修改 Map 内容。
 * 旧实现使用反射 getDeclaredField("textureMap")，但 Yarn 字段名在打包重映射为
 * intermediary 命名后反射必然失败（NoSuchFieldException），已改用 Access Widener。
 * </p>
 */
public final class TextureOverrideModelLoader {

    /** 单个工具类不允许实例化。 */
    private TextureOverrideModelLoader() {}

    /**
     * 注册贴图覆盖模型加载回调。
     * <p>
     * 必须在模型链注册之前调用，保证在烘焙阶段的插件链（Decorate/Transform）
     * 看到的是已经替换完成的贴图。
     * </p>
     */
    public static void register() {
        ModelLoadingPlugin.register(pluginContext ->
                pluginContext.modifyModelOnLoad().register(TextureOverrideModelLoader::applyOverrides));
    }

    /**
     * 模型加载回调入口。
     * <p>
     * 通过模型 ID 解析方块，若方块实现 {@link StatefulTextureProvider}，
     * 则求值其 handler 得到静态覆盖映射并写入模型纹理表。
     * </p>
     *
     * @param model   未烘焙模型
     * @param context 模型加载上下文（携带模型 ID）
     * @return 若成功替换则返回原模型（原地修改 textureMap），否则原样返回
     */
    private static UnbakedModel applyOverrides(UnbakedModel model, ModelModifier.OnLoad.Context context) {
        // 仅处理 Json 模型（block/item JSON 模型）
        if (!(model instanceof JsonUnbakedModel jsonModel)) {
            return model;
        }
        // 模型 ID → 方块；解析失败或非 StatefulTextureProvider 直接跳过
        Identifier modelId = context.id();
        Block block = ModelPluginRegistry.resolveBlock(modelId);
        if (!(block instanceof StatefulTextureProvider provider)) {
            return model;
        }
        // 立即求值 defaultState 对应的静态覆盖映射（与 DynamicTexturePlugin 一致）
        TextureOverrideHandler handler = provider.getTextureOverrideHandler();
        if (handler == null) {
            return model;
        }
        Map<String, String> overrides = handler.handle(block.getDefaultState());
        if (overrides.isEmpty()) {
            return model;
        }
        applyToTextureMap(jsonModel, overrides);
        return model;
    }

    /**
     * 将覆盖映射写入 JsonUnbakedModel 的纹理表。
     * <p>
     * 覆盖映射的 key 为模型中的纹理变量名（带 {@code #} 前缀，如 {@code #1}），
     * value 为贴图路径（如 {@code chinese-core-building:block/manhole_cover01}）。
     * </p>
     *
     * @param jsonModel 未烘焙的 Json 模型
     * @param overrides 纹理变量 → 贴图路径 映射
     */
    private static void applyToTextureMap(JsonUnbakedModel jsonModel, Map<String, String> overrides) {
        for (Map.Entry<String, String> entry : overrides.entrySet()) {
            String variable = entry.getKey();
            // 去掉变量名上的 # 前缀（textureMap 的 key 不带前缀）
            if (variable.startsWith("#")) {
                variable = variable.substring(1);
            }
            Identifier textureId = Identifier.tryParse(entry.getValue());
            if (textureId == null) {
                continue;
            }
            // 直接写入被 Access Widener 放开的 textureMap 字段（只读引用 + 修改内容）
            jsonModel.textureMap.put(variable, Either.left(new SpriteIdentifier(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE, textureId)));
        }
    }
}