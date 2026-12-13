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

import java.util.Collections;
import java.util.Map;

/**
 * 长椅04方块（简单长椅，无连接特性）。
 * <p>
 * 与 {@link BenchBlock}（可首尾相连的长椅）不同，本方块是不可连接的独立长椅，
 * 无 {@code @left}/{@code @right}/{@code @long} 连接变体。
 * 继承 {@link StreetBlock} 获得 Directional + Layered + Offset 默认能力即可。
 * 同时实现 {@link StatefulTextureProvider}，支持静态纹理覆盖：
 * 一个实例对应一个变种（bench04 / bench04_2 / bench04_3），
 * 覆盖映射在模型加载阶段写入纹理表，无需为每个变种维护重复几何 JSON。
 * </p>
 *
 * @see BenchBlock
 * @see StreetBlock
 * @see StatefulTextureProvider
 */
public class Bench04Block extends StreetBlock implements StatefulTextureProvider {

    /** 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，用于基础实例）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public Bench04Block(Settings settings) {
        this(settings, Collections.emptyMap());
    }

    /**
     * 构造函数（带静态纹理覆盖，用于变种实例）。
     *
     * @param settings         方块属性配置（材质、碰撞、硬度等）
     * @param textureOverrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖
     */
    public Bench04Block(Settings settings, Map<String, String> textureOverrides) {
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
     * 返回长椅的选择箱（选中高亮轮廓），使用下半台阶预设。
     * <p>
     * 台阶形状关于 Y 轴对称，不随 {@code FACING} 朝向变化，
     * 故各朝向共用同一预设体素形状。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 下半台阶预设对应的选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.SLAB_BOTTOM.toVoxelShape();
    }

    /**
     * 返回长椅的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 下半台阶预设对应的碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.SLAB_BOTTOM.toVoxelShape();
    }
}