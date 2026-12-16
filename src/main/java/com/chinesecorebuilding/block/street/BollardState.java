package com.chinesecorebuilding.block.street;

import net.minecraft.util.StringIdentifiable;

/**
 * 升降柱工作状态枚举。
 * <p>
 * 描述 bollard 升降柱的两种工作姿态：
 * </p>
 * <ul>
 *   <li>{@link #DOWN} — 降下（柱身完全没入地面，仅余底座安全爪），
 *       使用模型 {@code block/bollard_down}</li>
 *   <li>{@link #UP} — 升起（柱身挺立阻挡通行），使用模型 {@code block/bollard_up}</li>
 * </ul>
 * <p>
 * 状态只负责「切换模型变体」（由 blockstate multipart 在加载期处理），
 * 方块的 4 向整体旋转由 {@code Directional} 在渲染期完成，二者互不干涉。
 * 碰撞 / 选择箱由 {@link BollardBlock} 接入的模型自动算形按状态解析，
 * 升起态（柱高 17）与降下态（柱高 1.2）的几何差异随状态切换自动适配。
 * </p>
 * <p>
 * 实现 {@link StringIdentifiable} 以便作为 {@code EnumProperty} 值生成
 * blockstate 字符串（小写枚举名：{@code down/up}），与模型文件命名一一对应。
 * </p>
 *
 * @see BollardBlock
 */
public enum BollardState implements StringIdentifiable {

    /**
     * 降下状态（默认值，对应低矮底座模型）。
     */
    DOWN,

    /**
     * 升起状态（柱身挺立，对应高柱模型）。
     */
    UP;

    /**
     * 返回 blockstate 序列化名称（小写枚举名）。
     *
     * @return {@code down} 或 {@code up}
     */
    @Override
    public String asString() {
        return name().toLowerCase();
    }

    /**
     * 返回对立工作状态，用于空手右键切换（双向翻转）。
     *
     * @return 当前状态的相反状态（{@code UP ↔ DOWN}）
     */
    public BollardState toggle() {
        return this == UP ? DOWN : UP;
    }
}