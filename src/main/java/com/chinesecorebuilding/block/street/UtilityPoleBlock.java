package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.handler.TextureOverrideSupport;
import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Map;

/**
 * 电力杆柱方块（utility_pole）。
 * <p>
 * 横向横担已拆分为独立的 {@link CrossarmBlock}，本类仅表示单根杆柱；
 * 继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * 放置时默认面向玩家。
 * </p>
 * <p>
 * 实现 {@link StatefulTextureProvider}，支持静态纹理覆盖：
 * 基础块 {@code utility_pole} 使用纯柱身贴图 {@code utility_pole.png}（空覆盖）；
 * 带地面底座外观的独立变种 {@code utility_pole_ground} 通过带覆盖的构造函数
 * 覆写主纹理变量，两个方块复用同一几何模型，仅贴图不同。
 * </p>
 *
 * @see CrossarmBlock
 * @see StreetBlock
 * @see TextureVariantRegistry
 */
public class UtilityPoleBlock extends StreetBlock implements StatefulTextureProvider {

    /** 静态纹理覆盖：纹理变量名（不带 # 前缀）→ 贴图路径，见 {@link TextureVariantRegistry}。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，基础块使用）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public UtilityPoleBlock(Settings settings) {
        this(settings, Map.of());
    }

    /**
     * 带静态纹理覆盖的构造函数（变种方块使用）。
     * <p>
     * 例如带底座变种 {@code utility_pole_ground} 通过
     * {@link TextureVariantRegistry#utilityPoleGroundOverrides()} 将主纹理变量
     * 指向 {@code utility_pole-ground.png}。
     * </p>
     *
     * @param settings         方块属性配置（材质、碰撞、硬度等）
     * @param textureOverrides 纹理变量名到贴图路径的覆盖映射（可为空）
     */
    public UtilityPoleBlock(Settings settings, Map<String, String> textureOverrides) {
        super(settings);
        this.textureOverrides = textureOverrides;
    }

    /**
     * 返回静态贴图覆盖处理器。
     * <p>
     * 委托 {@link TextureOverrideSupport#staticHandler} 将覆盖映射的键补全
     * {@code #} 前缀并包装为不可变映射，适配接口契约。
     * </p>
     *
     * @return 静态贴图覆盖处理器
     */
    @Override
    public TextureOverrideHandler getTextureOverrideHandler() {
        return TextureOverrideSupport.staticHandler(textureOverrides);
    }

    /**
     * 返回电力杆柱的选择箱（选中高亮轮廓），使用立柱预设，模拟单根杆柱。
     * <p>
     * 立柱为轴对称形状，不随 {@code FACING} 朝向变化，故各朝向共用同一预设体素形状。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 立柱预设对应的选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.POST.toVoxelShape();
    }

    /**
     * 返回电力杆柱的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 立柱预设对应的碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.POST.toVoxelShape();
    }
}