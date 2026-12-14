package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.AbstractLineConnectingBlock;
import com.chinesecorebuilding.block.properties.RenderLayerType;
import com.chinesecorebuilding.block.properties.model.Layered;
import com.chinesecorebuilding.block.properties.model.StatefulTextureProvider;
import com.chinesecorebuilding.block.properties.shape.ShapeDetail;
import com.chinesecorebuilding.block.properties.shape.ShapeProvider;
import com.chinesecorebuilding.util.handler.TextureOverrideHandler;
import com.chinesecorebuilding.util.handler.TextureOverrideSupport;
import com.chinesecorebuilding.util.shape.BlockShape;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
 * <p>
 * 碰撞箱与选择框由模型 JSON 自动计算（接入 {@link ShapeProvider#ofModel()}）：
 * 形状解析由 {@code ShapeResolver} 按 blockstate 的 multipart 分支（left/right）
 * 匹配模型并缓存，随后按当前朝向绕 Y 轴旋转（无渲染偏移，本类非 {@code Offset}
 * 型，与渲染端 {@code RotationBakedModel} 的旋转量一致），保证碰撞/选择与
 * 视觉严格对齐。变种（bus_stop_pole01/02）缺失模型文件时由解析器回退到基础
 * 模型几何，与客户端「父继承 + 纹理覆盖」的渲染机制一致。
 * </p>
 *
 * @see AbstractLineConnectingBlock
 * @see Layered
 * @see StatefulTextureProvider
 * @see ShapeProvider
 * @see ShapeDetail
 */
public class BusStopPoleBlock extends AbstractLineConnectingBlock
        implements Layered, StatefulTextureProvider, ShapeProvider, ShapeDetail {

    /** 模型自动解析形状提供者：从 blockstate / 模型 JSON 解析当前状态的默认姿态几何。 */
    private static final ShapeProvider MODEL_SHAPE = ShapeProvider.ofModel();

    /**
     * 选择框形状缓存：以方块状态（规范实例）为键，缓存朝向旋转后的最终体素形状。
     * {@code FACING × LEFT × RIGHT} 共 16 个状态，全局共享安全（BlockState 内含方块引用隔离）。
     */
    private static final Map<BlockState, VoxelShape> OUTLINE_SHAPE_CACHE = new ConcurrentHashMap<>();

    /**
     * 碰撞箱形状缓存：语义与 {@link #OUTLINE_SHAPE_CACHE} 相同，按方块状态缓存最终体素形状。
     */
    private static final Map<BlockState, VoxelShape> COLLISION_SHAPE_CACHE = new ConcurrentHashMap<>();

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
     * 返回当前状态下的默认姿态全频形状。
     * <p>
     * 委托模型自动解析器：从 blockstate 的 multipart 分支（left/right 连接位）
     * 匹配生效模型并聚合像素盒，结果按状态共享缓存，首个查询后零解析开销。
     * 后续朝向旋转在形状方法中按需应用。
     * </p>
     *
     * @param state 当前方块状态
     * @return 默认姿态模型形状（不可变缓存实例）
     */
    @Override
    public BlockShape getShape(BlockState state) {
        return MODEL_SHAPE.getShape(state);
    }

    /**
     * 返回公交站柱的选择箱（选中高亮轮廓），由模型 JSON 自动计算。
     * <p>
     * 全频段几何按当前朝向绕 Y 轴旋转后转体素，与渲染模型逐元素一致。
     * 结果按状态缓存：{@code FACING} 与左右连接共 16 个状态，全局共享安全。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 朝向对齐后的完整模型体素形状
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return OUTLINE_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getOutlineLod().apply(getShape(key)), key));
    }

    /**
     * 返回公交站柱的碰撞箱，与选择框共用同一模型几何（默认碰撞档位 SIMPLE），
     * 保证"选得到即碰得到"且底部立柱完整参与碰撞。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 朝向对齐并简化后的模型碰撞体素形状
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return COLLISION_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getCollisionLod().apply(getShape(key)), key));
    }

    /**
     * 将默认姿态形状按当前朝向旋转为世界姿态后转体素。
     * <p>
     * 旋转角度沿用 {@code Directional#getRotationAngle}（弧度转度），与客户端
     * {@code RotationBakedModel} 的旋转量一致。本类非 {@code Offset} 型、渲染端
     * 不叠加平移，故形状不做偏移，保证碰撞/选择与视觉位置严格对齐。
     * </p>
     *
     * @param shape 默认姿态形状
     * @param state 当前方块状态（须含 FACING 属性）
     * @return 朝向对齐后的体素形状
     */
    private VoxelShape toFacingShape(BlockShape shape, BlockState state) {
        return shape.rotateY(Math.toDegrees(getRotationAngle(state))).toVoxelShape();
    }
}