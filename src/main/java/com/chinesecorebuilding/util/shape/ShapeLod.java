package com.chinesecorebuilding.util.shape;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 形状精度档位（LOD）枚举，定义方块体素形状在不同物理用途下的几何简化级别。
 * <p>
 * 采用"傅立叶低频简化"思想：模型中高频细节（细小凸起、镂空、装饰薄片）对碰撞体
 * 的语义贡献极小，却会显著增加物理引擎的碰撞体数量与查询开销。因此将形状按频段
 * 归档为可独立选用的档位——碰撞箱可用低频档位剔除细节、保留主体立方体以降低
 * 物理计算压力，选择框则保留全频段保证框选精确。各档位之间互不绑定，接入方可凭
 * {@code ShapeDetail} 能力接口按需为碰撞与选择分别配置档位。
 * </p>
 *
 * <h3>档位语义：</h3>
 * <ul>
 *     <li>{@link #FULL} — 全频段，原样保留全部盒集（选择框默认档位）</li>
 *     <li>{@link #SIMPLE} — 低频简化，按空间连通性合并盒集，输出不超过
 *         {@value #MAX_SIMPLE_BOXES} 个外接盒（碰撞箱默认档位）</li>
 *     <li>{@link #BASE} — 基础轮廓，全盒集合成单个整体外接盒，仅保留最粗粒度体积</li>
 * </ul>
 *
 * @see BlockShape
 * @see PixelBox
 */
public enum ShapeLod {

    /** 全频段：原样保留解析出的全部元素盒，不做任何简化。 */
    FULL {
        @Override
        public BlockShape apply(BlockShape fullShape) {
            return fullShape;
        }
    },

    /**
     * 低频简化：按空间连通性合并盒集。
     * <p>
     * 互相接触或重叠的盒归并为同一分量并取该分量的外接盒，输出不超过
     * {@value #MAX_SIMPLE_BOXES} 个盒；若连通分量仍超上限，则按 Y 轴分层聚合，
     * 保留纵向结构信息（如多层立柱、分层建筑），避免退化为单个大盒。
     * </p>
     */
    SIMPLE {
        @Override
        public BlockShape apply(BlockShape fullShape) {
            return mergeConnected(fullShape.boxes(), MAX_SIMPLE_BOXES);
        }
    },

    /**
     * 基础轮廓：全部盒集合成单个整体外接盒，仅保留最粗粒度的体积范围。
     * <p>
     * 用于对精度不敏感的兜底场景（如远距离碰撞、性能极端受限时）。
     * </p>
     */
    BASE {
        @Override
        public BlockShape apply(BlockShape fullShape) {
            return BlockShape.of(List.of(boundingBox(fullShape.boxes())));
        }
    };

    /** SIMPLE 档位允许输出的最大外接盒数量，超过则按 Y 轴分层折合。 */
    private static final int MAX_SIMPLE_BOXES = 4;

    /** 盒边界接触判定的浮点容差（单位像素），仅用于吸收坐标运算产生的浮点误差。 */
    private static final double TOUCH_EPSILON = 1e-6;

    /**
     * 将全频段形状派生为当前档位对应的简化形状。
     *
     * @param fullShape 全频段形状（来自模型解析或语义形状接口）
     * @return 当前档位下的形状实例；FULL 档位直接返回原实例（不可变共享，零拷贝）
     */
    public abstract BlockShape apply(BlockShape fullShape);

    /**
     * 连通域合并：将互相接触或重叠的盒归并为同一连通分量，再对各分量取外接盒。
     * <p>
     * 若合并结果仍超过 {@code maxBoxes} 上限，则按盒的纵向中心位均分
     * {@code maxBoxes} 层、每层取外接盒，保证输出盒数不超过上限且保留垂直层次。
     * </p>
     *
     * @param boxes    全频段盒集（像素坐标系）
     * @param maxBoxes 允许输出的最大盒数量
     * @return 合并简化后的形状
     */
    private static BlockShape mergeConnected(List<PixelBox> boxes, int maxBoxes) {
        if (boxes.size() <= maxBoxes) {
            return BlockShape.of(boxes);
        }
        DisjointSet dsu = new DisjointSet(boxes.size());
        for (int i = 0; i < boxes.size(); i++) {
            for (int j = i + 1; j < boxes.size(); j++) {
                if (isConnected(boxes.get(i), boxes.get(j))) {
                    dsu.union(i, j);
                }
            }
        }
        List<PixelBox> merged = groupBounds(boxes, dsu);
        if (merged.size() <= maxBoxes) {
            return BlockShape.of(merged);
        }
        return splitByY(merged, maxBoxes);
    }

    /**
     * 按连通分量的根索引，将盒集聚合为各分量的外接盒列表。
     *
     * @param boxes 全频段盒集
     * @param dsu   已完成的连通分量并查集
     * @return 每个连通分量一个外接盒
     */
    private static List<PixelBox> groupBounds(List<PixelBox> boxes, DisjointSet dsu) {
        Map<Integer, double[]> boundsByRoot = new HashMap<>();
        for (int i = 0; i < boxes.size(); i++) {
            PixelBox box = boxes.get(i);
            int root = dsu.find(i);
            double[] bounds = boundsByRoot.computeIfAbsent(root,
                    k -> new double[]{box.minX(), box.maxX(), box.minY(), box.maxY(), box.minZ(), box.maxZ()});
            bounds[0] = Math.min(bounds[0], box.minX());
            bounds[1] = Math.max(bounds[1], box.maxX());
            bounds[2] = Math.min(bounds[2], box.minY());
            bounds[3] = Math.max(bounds[3], box.maxY());
            bounds[4] = Math.min(bounds[4], box.minZ());
            bounds[5] = Math.max(bounds[5], box.maxZ());
        }
        List<PixelBox> merged = new ArrayList<>();
        for (double[] b : boundsByRoot.values()) {
            merged.add(PixelBox.of(b[0], b[2], b[4], b[1], b[3], b[5]));
        }
        return merged;
    }

    /**
     * 按盒的纵向中心位排序均分指定层数，每层取整体外接盒。
     * <p>
     * 与单纯取总外接盒相比，分层保留了垂直方向的结构差异，
     * 使高频分量过多时的降级更贴近真实轮廓。
     * </p>
     *
     * @param boxes     待分层的盒集
     * @param maxSlices 目标层数
     * @return 每层一个外接盒的形状
     */
    private static BlockShape splitByY(List<PixelBox> boxes, int maxSlices) {
        if (boxes.size() <= maxSlices) {
            return BlockShape.of(boxes);
        }
        List<PixelBox> sorted = new ArrayList<>(boxes);
        sorted.sort(Comparator.comparingDouble(box -> box.minY() + box.maxY()));
        int sliceSize = (sorted.size() + maxSlices - 1) / maxSlices;
        List<PixelBox> slices = new ArrayList<>();
        for (int start = 0; start < sorted.size(); start += sliceSize) {
            List<PixelBox> part = sorted.subList(start, Math.min(start + sliceSize, sorted.size()));
            slices.add(boundingBox(part));
        }
        return BlockShape.of(slices);
    }

    /**
     * 判断两个像素盒是否连通（三轴均边界接触或实心重叠）。
     * <p>
     * 像素坐标系下，两个盒仅需在某轴边界邻接（无缝隙）即可认为物理连通，
     * 因此使用"接触或重叠"判定而非仅"实心重叠"。
     * </p>
     *
     * @param a 盒 A
     * @param b 盒 B
     * @return true 表示连通，可归入同一分量
     */
    private static boolean isConnected(PixelBox a, PixelBox b) {
        return overlapOrTouch(a.minX(), a.maxX(), b.minX(), b.maxX())
                && overlapOrTouch(a.minY(), a.maxY(), b.minY(), b.maxY())
                && overlapOrTouch(a.minZ(), a.maxZ(), b.minZ(), b.maxZ());
    }

    /**
     * 判断单轴上两区间是否存在实心重叠或边界接触（含浮点容差）。
     *
     * @param aMin 区间 A 最小边界
     * @param aMax 区间 A 最大边界
     * @param bMin 区间 B 最小边界
     * @param bMax 区间 B 最大边界
     * @return true 表示该轴方向两区间连通
     */
    private static boolean overlapOrTouch(double aMin, double aMax, double bMin, double bMax) {
        return Math.min(aMax, bMax) >= Math.max(aMin, bMin) - TOUCH_EPSILON;
    }

    /**
     * 求一组像素盒的整体外接盒。
     *
     * @param boxes 盒集（可为空，空集返回全 0 的空盒）
     * @return 覆盖所有盒的最小外接盒
     */
    private static PixelBox boundingBox(List<PixelBox> boxes) {
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;
        for (PixelBox box : boxes) {
            minX = Math.min(minX, box.minX());
            minY = Math.min(minY, box.minY());
            minZ = Math.min(minZ, box.minZ());
            maxX = Math.max(maxX, box.maxX());
            maxY = Math.max(maxY, box.maxY());
            maxZ = Math.max(maxZ, box.maxZ());
        }
        return PixelBox.of(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * 最小并查集，用于盒集连通分量的快速归并。
     * <p>
     * 采用路径压缩的迭代 find，避免递归实现带来的栈开销。
     * </p>
     */
    private static final class DisjointSet {

        private final int[] parent;

        /**
         * 以节点自身初始化集合。
         *
         * @param size 节点数量
         */
        DisjointSet(int size) {
            parent = new int[size];
            for (int i = 0; i < size; i++) {
                parent[i] = i;
            }
        }

        /**
         * 查找节点所属集合的根（带路径压缩）。
         *
         * @param x 节点索引
         * @return 根节点索引
         */
        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        /**
         * 合并两个节点所在的集合。
         *
         * @param a 节点 A
         * @param b 节点 B
         */
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                parent[rootA] = rootB;
            }
        }
    }
}