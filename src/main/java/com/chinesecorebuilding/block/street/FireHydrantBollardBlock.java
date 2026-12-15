package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.model.Offset;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

/**
 * 消防栓护柱方块（fire_hydrant_bollard）。
 * <p>
 * 独立街道防护设施，继承 {@link StreetBlock} 获得 4 向朝向、CUTOUT 渲染层与渲染偏移能力。
 * </p>
 * <p>
 * <b>消防栓防护玩法：</b>护柱放置于消防栓族方块（{@link FireHydrantBlock} 及
 * 其子类，如消防栓 / 三通连接器）的正上方时，整块模型下沉一格，恰好包裹在
 * 消防栓底座四周形成防护围栏；该情况下放置格内不再保留碰撞箱（顶部镂空不碰撞）。
 * 独立放置（下方非消防方块）时按普通方块处理，不偏移且保留默认碰撞。
 * </p>
 * <p>
 * <b>设计要点（状态自计算，不动接口）：</b>是否下沉由自身新增状态属性
 * {@link #SUNK} 表示，判定结果在<b>放置时</b>（{@link #getPlacementState}）与
 * <b>下方邻居变化时</b>（{@link #getStateForNeighborUpdate}）写入状态，
 * 渲染偏移 {@link #getOffset(BlockState)} 与碰撞箱仅按状态属性读取——完全复用既有
 * {@link Offset} 接口的单状态版本，不新增接口方法、不依赖渲染期世界查询（热路径零世界依赖）。
 * </p>
 *
 * @see FireHydrantBlock
 * @see StreetBlock
 * @see Offset
 */
public class FireHydrantBollardBlock extends StreetBlock {

    /**
     * 下沉状态属性：true 表示下方为消防类型方块、本格模型整块下沉一格（顶部镂空无碰撞）；
     * false 表示独立放置、按普通方块渲染与碰撞。判定结果由放置 / 邻居更新写入，
     * 是偏移量与碰撞箱的唯一数据源。
     */
    public static final BooleanProperty SUNK = BooleanProperty.of("sunk");

    /** 整块下沉偏移量（dy = -1 格）：护柱嵌套在下方消防栓方块同一格内的底座四周。 */
    private static final float[] BURY_INTO_HYDRANT_OFFSET = new float[]{0, -1, 0};

    /**
     * 构造函数。
     * <p>
     * 在父类初始化朝向默认值后，追加下沉属性的默认值（false：独立放置）。
     * </p>
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public FireHydrantBollardBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(SUNK, false));
    }

    /**
     * 注册状态属性：在父类朝向属性基础上追加下沉属性 {@link #SUNK}。
     *
     * @param builder 状态管理器构建器
     */
    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(SUNK);
    }

    /**
     * 放置时自计算下沉状态。
     * <p>
     * 基于放置位置的下方方块是否为消防类型方块写入 {@link #SUNK}，
     * 兼容 {@link StreetBlock#getPlacementState} 返回的朝向初始状态。
     * </p>
     *
     * @param ctx 放置上下文，提供世界与放置位置
     * @return 已写入朝向与下沉属性的完整放置状态
     */
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return super.getPlacementState(ctx)
                .with(SUNK, FireHydrantBlock.isFireHydrantBelow(ctx.getWorld(), ctx.getBlockPos()));
    }

    /**
     * 下方邻居变化时重算下沉状态。
     * <p>
     * 仅当变化方向为 {@link Direction#DOWN} 时按当前下方方块重写 {@link #SUNK}
     * （如下方消防栓被拆走后，护柱自动恢复为独立放置姿态），其余方向走父类逻辑。
     * </p>
     *
     * @param state        当前状态
     * @param direction    邻居变化方向
     * @param neighborState 变化后的邻居状态
     * @param world        世界视图
     * @param pos          本方块位置
     * @param neighborPos  邻居方块位置
     * @return 重算下沉属性后的状态
     */
    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction,
                                                BlockState neighborState, WorldAccess world,
                                                BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            return state.with(SUNK, FireHydrantBlock.isFireHydrantBelow(world, pos));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    /**
     * 按方块状态计算渲染偏移量。
     * <p>
     * 完全由状态属性 {@link #SUNK} 驱动：下沉时返回整块下沉偏移常量（零分配），
     * 否则返回共享零偏移常量。不新增接口方法、不访问世界。
     * </p>
     *
     * @param state 当前方块状态（须含 {@link #SUNK} 属性）
     * @return 下沉护柱的整块偏移数组，或共享常量 {@link Offset#ZERO_OFFSET}
     */
    @Override
    public float[] getOffset(BlockState state) {
        return state.get(SUNK)
                ? BURY_INTO_HYDRANT_OFFSET
                : Offset.ZERO_OFFSET;
    }

    /**
     * 返回护柱的碰撞箱。
     * <p>
     * 下沉状态（{@link #SUNK} 为 true）时，模型已下沉嵌套进消防栓方块，
     * 本格顶部为镂空空间，返回空形状不保留碰撞箱；否则沿用父类默认碰撞箱。
     * </p>
     *
     * @param state   当前方块状态（须含 {@link #SUNK} 属性）
     * @param world   世界视图
     * @param pos     方块位置
     * @param context 形状上下文
     * @return 空形状或父类默认碰撞箱
     */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        if (state.get(SUNK)) {
            return VoxelShapes.empty();
        }
        return super.getCollisionShape(state, world, pos, context);
    }
}