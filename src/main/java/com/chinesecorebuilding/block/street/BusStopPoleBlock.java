package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.AbstractLineConnectingBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Layered;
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
 * 公交站柱方块（轴向连接型）。
 * <p>
 * 公交站的支撑立柱，沿自身朝向左右两侧可相连。
 * 继承 {@link AbstractLineConnectingBlock} 获得朝向（{@code FACING}）与左右连接
 * （{@code LEFT}/{@code RIGHT}）能力，并实现 {@link Layered} 声明 CUTOUT 渲染层
 * 以支持镂空区域。
 * 同时实现 {@link StatefulTextureProvider}，支持静态纹理覆盖：
 * 一个实例对应一个变种（bus_stop_pole / bus_stop_pole01 / bus_stop_pole02），
 * 覆盖映射在模型加载阶段写入纹理表。
 * </p>
 * <p>
 * 与长椅不同，公交站柱没有「两侧都连接」的中间段（{@code @long}）模型变体，
 * 仅存在 {@code @left}/{@code @right} 两种连接变体；连接逻辑由地基类统一提供，
 * 模型差异在资源层（blockstate 只枚举实际存在的变体）体现。
 * </p>
 *
 * @see AbstractLineConnectingBlock
 * @see Layered
 * @see StatefulTextureProvider
 */
public class BusStopPoleBlock extends AbstractLineConnectingBlock implements Layered, StatefulTextureProvider {

    /** 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖。 */
    private final Map<String, String> textureOverrides;

    /**
     * 构造函数（无纹理覆盖，用于基础实例），初始化朝向与左右连接状态。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public BusStopPoleBlock(Settings settings) {
        this(settings, Collections.emptyMap());
    }

    /**
     * 构造函数（带静态纹理覆盖，用于变种实例），初始化朝向与左右连接状态。
     *
     * @param settings         方块属性配置（材质、碰撞、硬度等）
     * @param textureOverrides 纹理变量名（不带 # 前缀）到贴图路径的覆盖映射，空映射表示不覆盖
     */
    public BusStopPoleBlock(Settings settings, Map<String, String> textureOverrides) {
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
     * 声明使用 CUTOUT 渲染层，支持镂空区域。
     *
     * @return {@link RenderLayerType#CUTOUT}
     */
    @Override
    public RenderLayerType getRenderLayerType() {
        return RenderLayerType.CUTOUT;
    }

    /**
     * 返回公交站柱的选择箱（选中高亮轮廓），使用立柱预设，模拟柱体。
     * <p>
     * 立柱为关于 Y 轴对称的柱体，不随 {@code FACING} 朝向变化，
     * 故各朝向共用同一预设体素形状。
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
     * 返回公交站柱的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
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