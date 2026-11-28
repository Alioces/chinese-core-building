package com.chinesecorebuilding.block;

/**
 * 轴向连接型方块标示类。
 * <p>
 * 仅用于标示「该方块属于轴向（左右）连接型方块」，供数据生成器、渲染器等通过
 * {@code instanceof LineConnectingBlock} 判断方块类型。本类不承载任何实现逻辑，
 * 也不绑定连接能力接口，具体轴向连接方块应继承实现地基类
 * {@link AbstractLineConnectingBlock}（由它实现连接能力接口并封装样板代码）。
 * </p>
 * <p>
 * <b>职责划分：</b>
 * <ul>
 *     <li>本类 — 仅标示「是轴向连接型方块」（继承 {@link CustomBlock}）</li>
 *     <li>{@link AbstractLineConnectingBlock} — 绑定连接能力接口并封装样板代码的实现地基类</li>
 * </ul>
 * </p>
 * <p>
 * <b>为什么不直接 {@code implements LineConnectable}：</b>{@code LineConnectable}
 * 经由 {@code Directional} 声明了 public 的 {@code appendProperties} default 方法，
 * 而 {@link net.minecraft.block.Block} 的 {@code appendProperties} 是 protected。
 * 若本标示类实现该接口却不重写该方法，编译器会因访问权限降低而报错；
 * 若重写则违背「纯标示」定位。故将能力绑定下移到
 * {@link AbstractLineConnectingBlock}，保持标示类零实现。
 * </p>
 *
 * @see AbstractLineConnectingBlock
 * @see ConnectingBlock
 * @see CustomBlock
 */
public abstract class LineConnectingBlock extends CustomBlock {

    /**
     * 构造函数，仅透传设置到 {@link CustomBlock}。
     * <p>
     * 本类为纯标示类，不初始化任何连接属性；属性初始化与能力绑定由实现地基类
     * {@link AbstractLineConnectingBlock} 完成。
     * </p>
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    protected LineConnectingBlock(Settings settings) {
        super(settings);
    }
}