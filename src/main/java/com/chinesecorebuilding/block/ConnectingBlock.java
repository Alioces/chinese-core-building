package com.chinesecorebuilding.block;

/**
 * 连接型方块标示类。
 * <p>
 * 仅用于标示「该方块属于连接型方块」，供数据生成器、渲染器等通过
 * {@code instanceof ConnectingBlock} 判断方块类型。本类不承载任何实现逻辑，
 * 也不绑定连接能力接口，具体连接型方块应继承实现地基类
 * {@link AbstractConnectingBlock}（由它实现连接能力接口并封装样板代码）。
 * </p>
 * <p>
 * <b>职责划分：</b>
 * <ul>
 *     <li>本类 — 仅标示「是连接型方块」（继承 {@link CustomBlock}）</li>
 *     <li>{@link AbstractConnectingBlock} — 绑定连接能力接口并封装样板代码的实现地基类</li>
 * </ul>
 * </p>
 * <p>
 * <b>为什么不直接 {@code implements Connectable}：</b>{@code Connectable} 声明了
 * public 的 {@code appendProperties} default 方法，而 {@link net.minecraft.block.Block}
 * 的 {@code appendProperties} 是 protected。若本标示类实现该接口却不重写该方法，
 * 编译器会因访问权限降低而报错；若重写则违背「纯标示」定位。故将能力绑定下移到
 * {@link AbstractConnectingBlock}，保持标示类零实现。
 * </p>
 *
 * @see AbstractConnectingBlock
 * @see CustomBlock
 */
public abstract class ConnectingBlock extends CustomBlock {

    /**
     * 构造函数，仅透传设置到 {@link CustomBlock}。
     * <p>
     * 本类为纯标示类，不初始化任何连接属性；属性初始化与能力绑定由实现地基类
     * {@link AbstractConnectingBlock} 完成。
     * </p>
     *
     * @param settings 方块属性配置（材质、碰撞、硬度等）
     */
    protected ConnectingBlock(Settings settings) {
        super(settings);
    }
}