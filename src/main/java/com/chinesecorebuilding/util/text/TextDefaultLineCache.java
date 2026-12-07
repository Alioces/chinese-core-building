package com.chinesecorebuilding.util.text;

import com.chinesecorebuilding.block.entity.TextLine;
import com.chinesecorebuilding.block.properties.model.SignTextProvider;
import net.minecraft.block.BlockState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文字默认行单次计算缓存。
 * <p>
 * 默认行由 {@link SignTextProvider#getDefaultLineFor(BlockState, int)} 统一下发，
 * 而"默认值只允许计算一次，后续调用直接复用"是本模块的硬约束。
 * 本类以 {@link ConcurrentHashMap} + {@code computeIfAbsent} 实现该约束，
 * 与碰撞箱缓存的既有范式（{@code ShapeResolver}）保持一致，不引入新机制。
 * </p>
 * <p>
 * 缓存键 = (默认值提供者, 方块状态, 行索引)。状态参与键值计算的原因：
 * 默认位置可能依赖朝向等状态属性（如 {@code SimpleTextSignBlock} 按 FACING
 * 决定文字落在方块的哪一面上），携带状态可保证不同朝向的默认行互不串用。
 * </p>
 * <p>
 * <b>优先级语义</b>（与 GUI 无关，仅定义默认值本身）：
 * <ul>
 *   <li>默认行始终来自方块能力（是否能覆写位置）→ 能力默认值；</li>
 *   <li>新建行时若该 {@code (状态, 索引)} 已有缓存默认值（此前已产生过），
 *       则直接复用并覆盖能力接口此时的计算结果，否则才从未缓存的能力默认值兜底；</li>
 *   <li>玩家的显式修改保存在 BlockEntity / editingLines 中，不进入本缓存，
 *       天然拥有最高优先级。</li>
 * </ul>
 * </p>
 * <p>
 * 因 {@code TextLine} 是不可变记录，缓存对象可安全跨 GUI / 渲染器共享。
 * 缓存键中的 {@code Block}（provider 实例）与 {@code BlockState} 均为注册表常驻单例，
 * 生命周期与方块注册一致，不存在内存泄漏。
 * </p>
 *
 * @see SignTextProvider#getDefaultLineFor(BlockState, int)
 * @see SignTextProvider#createDefaultLine(BlockState, int)
 */
public final class TextDefaultLineCache {

    /** 不允许实例化的工具类。 */
    private TextDefaultLineCache() {}

    /** 默认行缓存：键 → 该 {@code (提供者, 状态, 索引)} 的默认行，仅计算一次。 */
    private static final Map<DefaultLineKey, TextLine> CACHE = new ConcurrentHashMap<>();

    /**
     * 缓存键。
     *
     * @param provider 默认行提供者（方块单例）
     * @param state    方块状态（可能决定默认位置，如朝向）
     * @param index    行索引（多行堆叠时逐行下移）
     */
    private record DefaultLineKey(SignTextProvider provider, BlockState state, int index) {}

    /**
     * 获取指定状态与索引下的默认行，缓存命中直接复用，未命中才计算一次。
     *
     * @param provider 默认行提供者
     * @param state    方块状态
     * @param index    行索引
     * @return 默认 TextLine，同一 {@code (状态, 索引)} 直到游戏重启前只计算一次
     */
    public static TextLine getOrCompute(SignTextProvider provider, BlockState state, int index) {
        return CACHE.computeIfAbsent(new DefaultLineKey(provider, state, index),
                key -> key.provider().createDefaultLine(key.state(), key.index()));
    }
}