package com.chinesecorebuilding.block;

import com.chinesecorebuilding.block.properties.model.Connectable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;

/**
 * 连接型方块实现地基类。
 * <p>
 * 继承标示类 {@link ConnectingBlock} 并直接实现能力接口 {@link Connectable}，
 * 统一封装连接型方块共有的样板代码：
 * <ul>
 *     <li>构造函数中通过 {@link Connectable#initConnect} 初始化四个连接属性</li>
 *     <li>{@link #appendProperties} 委托注册连接属性</li>
 *     <li>{@link #canConnect} 收紧为「仅同类方块相连」，贴近原版栅栏直觉</li>
 *     <li>{@link #getStateForNeighborUpdate} 重写并委托 {@link Connectable#updateConnection}，
 *         实现邻居变化时连接状态的动态刷新</li>
 * </ul>
 * </p>
 * <p>
 * 具体连接型方块（如护栏、围栏）只需继承本类并处理自身形状/渲染层：
 * <pre>
 * public class GuardrailBlock extends AbstractConnectingBlock implements Layered {
 *     public GuardrailBlock(Settings settings) { super(settings); }
 *
 *     &#64;Override
 *     public RenderLayerType getRenderLayerType() { return RenderLayerType.CUTOUT; }
 * }
 * </pre>
 * </p>
 * <p>
 * <b>与静态朝向方块的差异：</b>本类不实现 {@code Directional}/{@code Rotatable}，
 * 因为连接型方块的方向由数据层 blockstate multipart 中的 {@code y} 旋转决定，
 * 若同时实现会触发客户端 {@code RotationBakedModel} 造成双重旋转。
 * </p>
 * <p>
 * <b>能力绑定位置说明：</b>{@link Connectable} 的 {@code appendProperties} 为 public
 * default 方法，与 {@link net.minecraft.block.Block#appendProperties} 的 protected 版本
 * 存在可见性冲突，故标示类 {@link ConnectingBlock} 不绑定该接口，而由本实现地基类直接
 * {@code implements Connectable}，使 {@code Connectable.super} 委托语法合法。
 * </p>
 *
 * @see ConnectingBlock
 * @see Connectable
 */
public abstract class AbstractConnectingBlock extends ConnectingBlock implements Connectable {

    /**
     * 构造函数，初始化默认连接状态（四方向均未连接）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    protected AbstractConnectingBlock(Settings settings) {
        super(settings);
        setDefaultState(initConnect(getDefaultState()));
    }

    /**
     * 向状态管理器注册四个连接属性。
     *
     * @param builder 状态管理器构建器
     */
    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        Connectable.super.appendProperties(builder);
    }

    /**
     * 判定是否与邻居相连。
     * <p>
     * 实现地基类收紧为「仅同类方块相连」，实现类可按需重写以扩展连接规则。
     * </p>
     *
     * @param neighborState        邻居方块的当前状态
     * @param neighborIsFullSquare 邻居面向我方的一面是否为实心面
     * @param direction            从当前方块指向邻居的方向
     * @return 邻居与当前方块为同一类时返回 {@code true}
     */
    @Override
    public boolean canConnect(BlockState neighborState, boolean neighborIsFullSquare, Direction direction) {
        return neighborState.getBlock() == this;
    }

    /**
     * 邻居变化时动态刷新连接状态。
     * <p>
     * 水平方向的邻居变化委托给 {@link Connectable#updateConnection} 刷新对应连接位；
     * 非水平方向走父类默认逻辑（本模组连接型方块无垂直连接，直接透传）。
     * </p>
     *
     * @param state        当前方块状态
     * @param direction    邻居变化发生的方向
     * @param neighborState 变化后的邻居状态
     * @param world        世界访问接口
     * @param pos          当前方块位置
     * @param neighborPos  邻居方块位置
     * @return 刷新连接位后的方块状态
     */
    // yarn 1.20.1 映射中该方法被标记 @Deprecated，但它仍是响应邻居变化的唯一标准入口
    // （原版 FenceBlock/WallBlock 亦覆盖此法），无真实替代，故显式抑制弃用警告
    @SuppressWarnings("deprecation")
    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction,
                                                BlockState neighborState, WorldAccess world,
                                                BlockPos pos, BlockPos neighborPos) {
        if (!direction.getAxis().isHorizontal()) {
            return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
        }
        return updateConnection(state, direction, neighborState, neighborPos, world);
    }
}