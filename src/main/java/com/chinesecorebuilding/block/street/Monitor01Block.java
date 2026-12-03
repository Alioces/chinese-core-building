package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.Directional;
import com.chinesecorebuilding.util.shape.ShapePreset;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/**
 * 监控摄像头方块。
 * <p>
 * 具备两层独立控制维度：
 * </p>
 * <ul>
 *   <li><strong>整体朝向</strong>：继承 {@link StreetBlock} 的 {@code Directional} 能力，
 *       水平 4 向旋转由客户端渲染期完成，放置时默认面向玩家。</li>
 *   <li><strong>头朝向</strong>：{@link Monitor01Head} 枚举属性仅负责切换模型变体，
 *       对应 blockstate multipart 在加载期完成，不做旋转。</li>
 * </ul>
 * <p>
 * 架构分工（与长椅系列等已实装方块一致）：
 * 旋转由能力接口在渲染期处理，模型文件切换由 blockstate 在加载期处理，二者互不干涉。
 * </p>
 *
 * <h3>头朝向与模型对照：</h3>
 * <pre>
 * center → block/monitor01
 * front  → block/monitor01-front
 * left   → block/monitor01-left
 * right  → block/monitor01-right
 * </pre>
 * </p>
 *
 * @see Monitor01Head
 * @see StreetBlock
 * @see com.chinesecorebuilding.block.properties.model.Directional
 */
public class Monitor01Block extends StreetBlock {

    /**
     * 头朝向属性，序列化为 {@code head}，用于 blockstate 切换模型变体。
     */
    public static final EnumProperty<Monitor01Head> HEAD = EnumProperty.of("head", Monitor01Head.class);

    /**
     * 构造函数，初始化头朝向下标（默认居中）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public Monitor01Block(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(HEAD, Monitor01Head.CENTER));
    }

    /**
     * 向状态管理器注册头朝向属性。
     * <p>
     * 先委托父类注册 FACING（由 {@link Directional} 提供），再注册 HEAD。
     * </p>
     *
     * @param builder 状态管理器构建器
     */
    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(HEAD);
    }

    /**
     * 返回监控摄像头的选择箱（选中高亮轮廓），使用头颅预设，模拟悬吊的摄像头机身。
     * <p>
     * 头颅为关于 Y 轴对称的形状，不随 {@code FACING} 朝向变化，
     * 故各朝向共用同一预设体素形状。
     * </p>
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 头颅预设对应的选择箱
     */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.HEAD.toVoxelShape();
    }

    /**
     * 返回监控摄像头的碰撞箱，与选择箱共用同一预设，保证"选得到即碰得到"。
     *
     * @param state   当前方块状态
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 头颅预设对应的碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return ShapePreset.HEAD.toVoxelShape();
    }
}