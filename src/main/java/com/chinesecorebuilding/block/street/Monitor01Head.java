package com.chinesecorebuilding.block.street;

import net.minecraft.util.StringIdentifiable;

/**
 * 监控头朝向枚举。
 * <p>
 * 描述 monitor01 摄像头头的偏转方向（相对屏幕正面的本地方向）：
 * </p>
 * <ul>
 *   <li>{@link #CENTER} — 头居中，使用主模型 {@code block/monitor01}</li>
 *   <li>{@link #FRONT} — 头朝前，使用模型 {@code block/monitor01-front}</li>
 *   <li>{@link #LEFT} — 头朝左，使用模型 {@code block/monitor01-left}</li>
 *   <li>{@link #RIGHT} — 头朝右，使用模型 {@code block/monitor01-right}</li>
 * </ul>
 * <p>
 * 头朝向只负责「切换模型变体」（由 blockstate multipart 在加载期处理），
 * 不做旋转；方块的 4 向整体旋转由 {@code Directional} 在渲染期完成，
 * 二者互不干涉——参见 {@link Monitor01Block}。
 * </p>
 * <p>
 * 实现 {@link StringIdentifiable} 以便作为 {@code EnumProperty} 值
 * 生成 blockstate 字符串（小写枚举名：{@code center/front/left/right}）。
 * </p>
 *
 * @see Monitor01Block
 */
public enum Monitor01Head implements StringIdentifiable {

    /**
     * 头居中（默认值，对应基本模型）。
     */
    CENTER,

    /**
     * 头朝屏幕正前方。
     */
    FRONT,

    /**
     * 头朝屏幕正面左方。
     */
    LEFT,

    /**
     * 头朝屏幕正面右方。
     */
    RIGHT;

    /**
     * 返回 blockstate 序列化名称（小写枚举名）。
     *
     * @return {@code center}、{@code front}、{@code left} 或 {@code right}
     */
    @Override
    public String asString() {
        return name().toLowerCase();
    }

    /**
     * 返回枚举定义顺序上的下一个头朝向，用于右键循环切换。
     * <p>
     * 固定顺序为 {@code CENTER → FRONT → LEFT → RIGHT}，末尾回到 {@code CENTER}，
     * 与 blockstate multipart 的分支顺序保持视觉上的连续递进。
     * </p>
     *
     * @return 下一个头朝向，达到末尾时回到 {@link #CENTER}
     */
    public Monitor01Head next() {
        Monitor01Head[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}