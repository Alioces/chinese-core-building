package com.chinesecorebuilding.block.street;

import com.chinesecorebuilding.block.properties.BlockInteraction;
import com.chinesecorebuilding.block.properties.Interactive;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.ActionResult;

/**
 * 升降柱方块（可升降式路障柱）。
 * <p>
 * 具备两种工作状态（{@link BollardState#UP} / {@link BollardState#DOWN}），
 * 由玩家 <b>空手右键</b> 循环切换：状态只负责「切换模型变体」，
 * 柱身升起 / 降下的模型切换由 blockstate multipart 在加载期完成；
 * 方块的 4 向整体旋转由 {@link StreetBlock} 的 {@code Directional} 能力
 * 在渲染期完成，二者互不干涉。
 * </p>
 * <p>
 * 交互范式与 {@link BusStopPoleBlock} 一致（参见 {@link Interactive}）：
 * <ul>
 *   <li><b>空手右键</b>：在当前状态基础上翻转 {@code state} 属性
 *       （{@code UP → DOWN → UP}），状态更新仅在服务端写入，
 *       客户端通过 blockstate 同步自动切换模型变体。</li>
 *   <li><b>手持物品右键</b>：返回 {@link ActionResult#PASS} 放行，
 *       允许原版放置等默认行为继续执行。</li>
 * </ul>
 * </p>
 * <p>
 * 碰撞 / 选择箱由模型自动算形（继承 {@link ModelShapeStreetBlock}）：
 * {@link com.chinesecorebuilding.util.shape.ShapeResolver} 按 blockstate
 * multipart 的 {@code state} 分支匹配 {@code block/bollard_up} 或
 * {@code block/bollard_down} 模型，升起态（柱高 17）与降下态（柱高 1.2）
 * 的几何差异随状态切换自动适配，无需手写形状代码。
 * </p>
 *
 * @see BollardState
 * @see ModelShapeStreetBlock
 * @see StreetBlock
 */
public class BollardBlock extends ModelShapeStreetBlock implements Interactive {

    /**
     * 工作状态属性，序列化为 {@code state}，用于 blockstate 切换模型变体。
     */
    public static final EnumProperty<BollardState> STATE = EnumProperty.of("state", BollardState.class);

    /**
     * 构造函数，初始化工作状态（默认降下）。
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    public BollardBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(STATE, BollardState.DOWN));
    }

    /**
     * 向状态管理器注册工作状态属性。
     * <p>
     * 先委托父类注册 FACING（由 {@code Directional} 提供），再注册 STATE。
     * </p>
     *
     * @param builder 状态管理器构建器
     */
    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(STATE);
    }

    /**
     * 返回空手右键交互处理器，实现升降柱状态的翻转切换。
     * <p>
     * 行为规则：
     * <ul>
     *   <li><b>空手右键</b>：翻转 {@code state} 属性（{@code UP ↔ DOWN}），
     *       柱身随之升起 / 降下；状态更新仅在服务端写入，客户端通过
     *       blockstate 同步自动切换模型变体。</li>
     *   <li><b>手持物品右键</b>：返回 {@link ActionResult#PASS} 放行默认行为
     *       （如放置相邻方块）。</li>
     * </ul>
     * 渲染与形状均零世界依赖，与 {@link BusStopPoleBlock} / {@link Monitor01Block}
     * 交互范式一致。
     * </p>
     *
     * @return 空手右键翻转状态的交互处理器
     */
    @Override
    public BlockInteraction getInteraction() {
        return (state, world, pos, player, hand, hit) -> {
            // 仅空手触发升降切换；手持物品时放行默认行为（如放置相邻方块）
            if (!player.getStackInHand(hand).isEmpty()) {
                return ActionResult.PASS;
            }
            if (!world.isClient) {
                world.setBlockState(pos, state.with(STATE, state.get(STATE).toggle()), Block.NOTIFY_ALL);
            }
            return ActionResult.SUCCESS;
        };
    }
}