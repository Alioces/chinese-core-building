# 渲染管线技术方案与实施报告

> 状态：反映当前代码实际实现 · 最近更新包含 2026-12-03 长椅端头贴图/物品模型修复记录、2026-12-04 街道块零分配优化记录、2026-12-08 文字渲染热路径缓存优化记录与 2026-12-13 普通方块物品模型五档统一展示记录、2026-12-14 变种批量注册与样式接管修复记录、2026-12-14 碰撞/选择箱形状系统补充记录、2026-12-14 街道块模型自动算形与形状变种回退记录、2026-12-15 消防设施类别与护柱状态自计算偏移记录、2026-12-15 消防栓族判定收敛于 FireHydrantBlock 基类记录（移除 FireHydrantType 接口）、2026-12-15 Monitor01 右键交互（blockstate 驱动头朝向模型变体切换）记录、2026-12-15 BusStopPoleBlock 空手右键交互（blockstate 驱动左右支架伸出）记录、2026-12-15 BusStopSignBlock 默认文字行位置调整（z 限定 0.3，xyz 不做限定）记录

---

<!-- 文档元信息（论文式标准头） -->
| 项目 | 内容 |
|------|------|
| **文档名称** | 声明式渲染管线：方案设计与实施报告 |
| **编写时间** | 2026-10-29 |
| **最近修订** | 2026-12-15 |
| **作者** | Alioces &lt;1832321966@qq.com&gt; |
| **审核人** | Alioces |
| **文档状态** | 已审核；§3 完成/待完成状态已与 2026-12-14 变种批量注册、街道块模型自动算形同步；§7.6 关键设计决策已补充 2026-12-04 街道块零分配/形状缓存、2026-12-08 文字渲染热路径缓存、2026-12-13 五档统一展示、2026-12-14 纹理变种批量注册、碰撞/选择箱形状系统与形状变种回退、2026-12-15 护柱状态自计算偏移共七决策；§7.6 已补充 2026-12-15 `Monitor01Block` 右键交互设计决策（blockstate 驱动头朝向变体切换）；§3.1/§7.6 已同步 2026-12-15 `BusStopPoleBlock` 空手右键交互（继承 `StreetBlock`、不再自动连接，按玩家方位写入 `LEFT`/`RIGHT`，blockstate 驱动支架变体切换）；2026-12-15 `BusStopSignBlock` 默认文字行播种位置调整（z 限定 0.3、x/y 不做限定）为文字数据层变更，不影响渲染管线机制，仅记修订 |

**修订记录**

| 版本 | 日期 | 修订人 | 摘要 |
|:----:|------|--------|------|
| v1.14 | 2026-12-15 | Alioces | `BusStopSignBlock` 默认文字行位置调整：`DEFAULT_TEXT_Z` 由 1.01 改为 0.3（z 限定，贴合站牌板面），x/y 不做限定（沿 0.5/0.7 基准按 `LINE_SPACING` 逐行叠放）；位置经 `getDefaultLinePosition` 三端同源（方块播种 / GUI 新增行 / GUI 补空行），属文字数据层变更，渲染管线机制无改动 |
| v1.13 | 2026-12-15 | Alioces | `BusStopPoleBlock` 停止自动邻居连接改为空手右键交互：继承 `StreetBlock`（不再走 `AbstractLineConnectingBlock` 连接链）、实现 `Interactive`（`getInteraction()` 按玩家相对方块的水平方位点积写入 `LEFT`/`RIGHT`，同侧再击收回，手持物品返回 `PASS`），模型变体由 blockstate multipart 加载期切换、渲染期零世界依赖；blockstate left/right 映射约定不变；§3.1 独立接线段落与 §7.6 决策行同步 |
| v1.0 | 2026-10-29 | Alioces | 初始编写 |
| v1.1 | 2026-10-30 | Alioces | 补充文字渲染、装饰器重构 |
| v1.2 | 2026-12-02 | Alioces | 更新长椅系列连接/贴图修复后的完成状态；补充 multipart 模型解析与纹理变量修复说明 |
| v1.3 | 2026-12-03 | Alioces | bench01 right 端头改用独立端头贴图（左右端头几何镜像共用端面贴图）；26 个长椅木材变种物品模型纳入数据生成统一缩放管线（含 dark_oak/pale_oak 双下划线命名的父模型回退） |
| v1.4 | 2026-12-04 | Alioces | 街道块形状/偏移零分配优化：`Offset.getOffset` 零分配约定（共享 `ZERO_OFFSET` + 朝向查找表，`OffsetDecorator` 同步复用）；`StreetBlock` FACING 形状缓存、`EmergencyTelephoneBoothBlock` outline/collision 缓存，消除 `root.tick` 掉刻；阶段三新增 5.9 完成条目 |
| v1.5 | 2026-12-08 | Alioces | 文字渲染热路径缓存优化（像素级不变）：`TextBlockRenderer` 装饰器链按 BlockState 缓存 + 消除重复 `getLines()`；`TextDecorator` 套字体 / 发光排版结果 LRU 缓存；旋转四元数静态常量；阶段三新增 5.10 完成条目，§7.6 补充对应设计决策 |
| v1.6 | 2026-12-13 | Alioces | 普通方块物品模型五档统一展示：`ItemDisplayScaleProvider` 升级为按官方 block/block.json 五档基准自适应生成 display（gui/ground/fixed/thirdperson/firstperson）；新增 `ModelBounds` 统计几何中心、`computeCenterFix` 中心修正、`createDisplayEntry` 与 `writeUnifiedItemModel`；统一缩放 `min(1, 16/最大跨度)` 解决大模型遮挡视野，平移修正消除超界模型错位；§3.1 修复补充条目同步，路标类特化逻辑保持不变 |
| v1.7 | 2026-12-14 | Alioces | 变种批量注册与样式接管修复：`TextureVariantRegistry` 批量注册 14 个独立变种方块（bench03/04、公交站×5、告示板01×2、盲道×2、utility_pole_ground）+ `BenchVariantModelResolver` 代码构造空 elements 父继承子模型（Series/Shape 枚举单点声明）；`TextureOverrideModelLoader` 静态写入 textureMap（Access Widener）；`resolveBlock` 升级 `stripRightmostSegment()` 双分隔符（`-`/`_`）逐段回退；`ItemDisplayScaleProvider` 双模式父模型回退（先剥尾部数字段再剥 `_` 分段）+ 标准基准优雅降级；§3.1 新增 2026-12-14 修复补充条目 |
| v1.8 | 2026-12-14 | Alioces | 补充碰撞/选择箱形状系统：§7.6 新增「形状系统（ShapeProvider/ShapeDetail）」设计决策（按块状态缓存、ofModel 自动解析与渲染一致性、碰撞 FULL 保留中空、与渲染期变换顺序一致），§5.9 完成条目同步补充形状接口；详细 API 见 apiWiki §3.13 |
| v1.9 | 2026-12-14 | Alioces | 街道块模型自动算形与形状变种回退：新建抽象基类 `ModelShapeStreetBlock`（继承 StreetBlock + ShapeProvider/ShapeDetail，内置 ofModel + 全局状态缓存 + rotateY→translate 变换，9 个街道方块继承即一键算形，消除 8 份重复样板）；`BusStopPoleBlock` 脱离 StreetBlock 链独立接入同范式；`ShapeResolver` 新增 `parseFallbackParent` 变种模型回退（剥 SHAPE_SUFFIXES 形状后缀后从长到短截前缀命中基础模型，`modelFileExists`/`knownModelIds` 缓存命中），修复系列变种无碰撞/不可选；`build.gradle` 将 `src/main/generated` 纳入 main 资源目录（数据生成 blockstate 进入运行时 classpath）；§3.1 新增 2026-12-14 修复补充条目，§5.9/§7.6 形状条目同步 |
| v1.12 | 2026-12-15 | Alioces | `Monitor01Block` 右键交互：实现 `Interactive` 接口（覆写 `getInteraction()` 返回 `BlockInteraction` 处理器），右键经 `Monitor01Head.next()` 循环切换头朝向（center→front→left→right→center），状态仅在服务端写入，模型变体切换完全由 blockstate multipart 在加载期完成、渲染期零世界依赖；§7.6 新增「blockstate 驱动模型变体切换」设计决策 |
| v1.11 | 2026-12-15 | Alioces | 消防栓族判定收敛到方块类：按 YAGNI 删除接口 `FireHydrantType`，静态方法 `isFireHydrantBelow` 移入消防栓族基类 `FireHydrantBlock`、判定逻辑改为 `instanceof FireHydrantBlock`（覆盖消防栓 / 三通连接器等全部子类）；`FireHydrantBlock` 移除 `implements`，`FireHydrantBollardBlock` / 三通继承链改用 `FireHydrantBlock.isFireHydrantBelow`；§5.11/§7.6 同步 |
| v1.10 | 2026-12-15 | Alioces | 消防设施类别与护柱状态自计算偏移：`Offset` 明确「偏移只由方块状态决定」约束，不新增世界感知方法——需要按邻居判定的偏移由方块在放置 / 邻居更新阶段把判定结果写入自身状态属性；新增 `FireHydrantType` 消防类别标记接口（Marker + 静态 `isFireHydrantBelow`，为未来玩法预留按类别识别入口）；`SiameseConnectionBlock` 改继承 `FireHydrantBlock` 归入消防类别；`FireHydrantBollardBlock` 新增下沉属性 `SUNK`（`appendProperties` 注册），覆写 `getPlacementState`/`getStateForNeighborUpdate` 自计算：`getOffset(BlockState)` 按状态返回整块下沉偏移（dy=-1）或共享零偏移、`getCollisionShape` 下沉态返回 `VoxelShapes.empty()`（顶部不保留碰撞箱）；`OffsetDecorator` 两管线保持仅调用单状态版本；§3.3 补充状态自计算范式，§5.11/§7.6 同步 |

---

## 1. 技术方案概述

### 1.1 目标

构建一套**声明式方块渲染管线**：方块通过实现接口声明能力，客户端在模型加载和渲染两个阶段自动识别并应用对应的渲染变换，实现"新增方块 → 零客户端代码改动"。

### 1.2 架构分层

```mermaid
flowchart TD
    subgraph L0["Layer 0: 接口声明层 (src/main/.../properties/model/)"]
        style L0 fill:#e1f5fe,stroke:#01579b
        L0_desc["Block implements Rotatable / SubModelProvider / ...\n→ 方块只管 declare，不关心 who consumes"]
    end

    subgraph L1["Layer 1: 函数式处理器 (src/main/.../util/handler/)"]
        style L1 fill:#e8f5e9,stroke:#1b5e20
        L1_desc["SubModelHandler, TextureOverrideHandler, EmissiveHandler,\nAnimationHandler, MultiBlockHandler\n→ 方块注入自定义 Lambda，供 Plugin 调用"]
    end

    subgraph L2["Layer 2: 烘焙数据容器 (src/main/.../util/)"]
        style L2 fill:#fff3e0,stroke:#e65100
        L2_desc["BakedModelSpec, BakeContext, AnchorPoint, Transform\n→ 跨 main↔client 共享的数据结构"]
    end

    subgraph L3["Layer 3: 插件链 (src/client/.../model/plugin/)"]
        style L3 fill:#fce4ec,stroke:#880e4f
        L3_desc["5 个 ModelBakePlugin，按优先级排序执行\n→ bake 阶段：遍历 handler 填充 BakedModelSpec"]
    end

    subgraph L4["Layer 4: 后处理包装 (src/client/.../model/postProcessing/)"]
        style L4 fill:#e8eaf6,stroke:#311b92
        L4_desc["SubModelBakedModel / RotationBakedModel / OffsetBakedModel\n/ TextBakedModel / DecoratorBakedModel(基类)\n→ modifyModelAfterBake 阶段：链式包装原模型"]
    end

    subgraph L5["Layer 5: 装饰器管线 (src/client/.../renderer/pipeline/)"]
        style L5 fill:#f3e5f5,stroke:#4a148c
        L5_desc["api/: 装饰器接口 + context/: 渲染上下文\n+ decorator/: Offset/Rotation/Text/SubModel\n+ UnifiedRenderPipelineRegistry: 注册与链式组装\n→ 统一 BakedModel 和 BlockEntityRenderer 两条渲染管线"]
    end

    L0 --> L1 --> L2 --> L3 --> L4 --> L5
```

---

## 2. 渲染管线流程（当前实际实现）

### 2.1 两阶段时序

```mermaid
flowchart TD
    START["游戏启动 → 模型资源加载"]

    subgraph BAKE["Bake 阶段: ModelBakePluginRegistry.bakeChain()"]
        BAKE_TRIG["触发: block instanceof ModelBakeDecorator\n调用: ModelPluginRegistry.registerBakeChainBridge()\n      → ModelLoadingPlugin.modifyModelAfterBake 回调\n输入: block.getDefaultState()  ⚠️ 当前用默认状态"]

        SUB["Plugin 1: SubModelComposerPlugin  (-1000)"]
        SUB --> SUB_STATIC["静态: handler.handle(anchor, defaultState) → spec.addSubModel()"]
        SUB --> SUB_DYN["动态: if DynamicModelDecorator → spec.registerDeferredSubModelHandler()"]

        DT["Plugin 2: DynamicTexturePlugin  (-900)"]
        DT --> DT_STATIC["静态: handler.handle(defaultState) → spec.applyTextureOverrides()"]
        DT --> DT_DYN["动态: if DynamicModelDecorator → spec.registerDeferredTextureHandler()"]

        ANIM["Plugin 3: AnimationControllerPlugin  (-500)"]
        ANIM --> ANIM_DO["始终: spec.setAnimationHandler(handler)"]

        EMV["Plugin 4: EmissivePlugin  (-400)"]
        EMV --> EMV_STATIC["静态: spec.setEmissiveLevel(handler.handle(defaultState))"]
        EMV --> EMV_DYN["动态: if DynamicModelDecorator → spec.registerDeferredEmissiveHandler()"]

        MB["Plugin 5: MultiBlockCoordinatorPlugin  (100)"]
        MB --> MB_DO["始终: spec.addConnectedPart(handler.handle(...))"]
    end

    subgraph AFTER["After-Bake 阶段: ModelPluginRegistry.registerAll()"]
        AFTER_DESC["Fabric 回调: modifyModelAfterBake\n包装顺序: Offset(Rotation(Text/SubModel(Original)))"]

        DEC["DECORATOR 层 (先注册 → 内层)"]
        DEC --> DEC_SUB["SubModelBakedModel ← BakedModelSpec 含 subModels + deferred handlers"]
        DEC --> DEC_TXT["TextBakedModel ← SignTextProvider"]

        TRANS["TRANSFORMER 层 (后注册 → 外层)"]
        TRANS --> TRANS_ROT["RotationBakedModel ← Rotatable / Directional"]
        TRANS --> TRANS_OFF["OffsetBakedModel ← Offset"]
    end

    subgraph DECOPIPE["装饰器管线: UnifiedRenderPipelineRegistry.initialize()"]
        DECOPIPE_DESC["注册: RotationDecorator, OffsetDecorator\nTextDecorator 由 TextBlockRenderer 自行创建（持有 TextRenderer）\nBlockEntityRenderer 管线: OffsetDecorator → RotationDecorator → TextDecorator"]

        BM_PIPE["BakedModel 管线（通过 DecoratorBakedModel 委托）"]
        BM_PIPE --> BM_OFF["OffsetBakedModel → OffsetDecorator.decorate()"]
        BM_PIPE --> BM_ROT["RotationBakedModel → RotationDecorator.decorate()"]

        BER_PIPE["BlockEntityRenderer 管线（通过 TextBlockRenderer 委托）"]
        BER_PIPE --> BER_DECO["TextDecorator.decorate(BlockEntityRendererContext)"]
    end

    START --> BAKE --> AFTER --> DECOPIPE
```

### 2.2 装饰器管线架构

```mermaid
flowchart TD
    subgraph API["装饰器接口 (pipeline/api/)"]
        URD["UnifiedRenderDecorator&lt;T, R&gt;\n统一接口 + Priority 枚举\nPriority: SUB_MODEL(-1000) → TEXT(-500) → ROTATION(0) → OFFSET(100)"]
        BMD["BakedModelDecorator&lt;R&gt;\nBakedModel 管线专用接口\ndecorate(BakedModelContext, Function) → Void"]
        BED["BlockEntityDecorator&lt;R&gt;\nBlockEntity 管线专用接口\ndecorate(BlockEntityRendererContext&lt;?&gt;, Function) → Void"]
    end

    subgraph CTX["渲染上下文 (pipeline/context/)"]
        BMC["BakedModelContext\n封装 emitBlockQuads 全部参数\nblockView, state, pos, randomSupplier, context"]
        BEC["BlockEntityRendererContext&lt;T&gt;\n封装 BlockEntityRenderer 全部参数\nentity, tickDelta, matrices, vertexConsumers, light, overlay"]
    end

    subgraph IMPL["装饰器实现 (pipeline/decorator/)"]
        OFF["OffsetDecorator 偏移变换（双接口）\nBakedModel: pushTransform(quad.pos + offset)\nBlockEntity: matrices.translate(offset)"]
        ROT["RotationDecorator 旋转变换（双接口）\nBakedModel: pushTransform(quad 绕 Y 轴旋转)\nBlockEntity: matrices.multiply(Quaternionf.rotateY)"]
        TXT["TextDecorator 文字渲染（双接口）\nBakedModel: 当前仅代理\nBlockEntity: TextRenderer.draw() 渲染文字"]
        SUB_M["SubModelDecorator 子模型渲染（仅 BakedModel）\n解析 SubModelEntry → 加载模型 → emitSubModelQuads()"]
        BASE["SubModelRendererBase 子模型公共基类\nmodelCache, deferredCache, resolveSubModelEntries()"]
    end

    subgraph REG["注册中心 (pipeline/)"]
        UPR["UnifiedRenderPipelineRegistry\ninitialize() 注册所有装饰器\ncreateBakedModelChain()\ncreateBlockEntityChain()"]
    end

    API --> CTX --> IMPL --> REG
```

### 2.3 静态 vs 动态分流

```mermaid
flowchart TD
    CHK{"方块实现了\nDynamicModelDecorator?"}
    CHK -->|YES| DYN["动态路径\n插件存储 handler 引用到 BakedModelSpec.deferred* 字段\n渲染时 SubModelBakedModel 调用 handler 按当前 BlockState 求值\n性能开销: 渲染时每次都调用 handler Lambda"]
    CHK -->|NO| STA["静态路径\n插件立即调用 handler 并写入 BakedModelSpec 的最终字段\n渲染时直接使用预计算值，零额外开销\n⚠️ 陷阱: 使用的是 defaultState，所有状态的模型完全相同！"]
```

---

## 3. 当前实现状态 vs 技术方案差异

### 3.1 已完成项 ✅

| 组件 | 文件 | 状态 |
|------|------|:----:|
| 6 个函数式处理器 | `util/handler/*.java` | ✅ |
| 6 个能力接口 | `properties/model/*.java` | ✅ |
| AnchorPoint + Transform | `util/AnchorPoint.java`, `util/Transform.java` | ✅ |
| BakeContext + BakedModelSpec | `util/BakeContext.java`, `util/BakedModelSpec.java` | ✅ |
| ModelBakePlugin 接口 | `client/model/ModelBakePlugin.java` | ✅ |
| ModelBakePluginRegistry（5 插件链） | `client/model/ModelBakePluginRegistry.java` | ✅ |
| 5 个 Plugin 实现 | `client/model/plugin/*.java` | ✅ |
| SubModelBakedModel | `client/model/postProcessing/SubModelBakedModel.java` | ⚠️ **[已废弃]** Sodium/Indium 环境下存在面剔除异常，仅 vanilla 环境可用 |
| RotationBakedModel | `client/model/postProcessing/RotationBakedModel.java` | ✅ |
| OffsetBakedModel | `client/model/postProcessing/OffsetBakedModel.java` | ✅ |
| TextBakedModel | `client/model/postProcessing/TextBakedModel.java` | ✅ |
| DecoratorBakedModel 基类 | `client/model/postProcessing/DecoratorBakedModel.java` | ✅ |
| ModelPluginRegistry 分流 | `client/model/ModelPluginRegistry.java` | ✅ |
| DynamicModelDecorator 标记 | `properties/model/DynamicModelDecorator.java` | ✅ |
| BakedModelSpec 延迟字段 | `deferredSubModelHandler/TextureOverride/Emissive` 字段 | ✅ |
| SubModelComposerPlugin 延迟注册 | `registerDeferredSubModelHandler()` | ✅ |
| DynamicTexturePlugin 延迟注册 | `registerDeferredTextureHandler()` | ✅ |
| EmissivePlugin 延迟注册 | `registerDeferredEmissiveHandler()` | ✅ |
| **装饰器管线** | `client/renderer/pipeline/` | ✅ |
| UnifiedRenderDecorator 接口 | `pipeline/api/UnifiedRenderDecorator.java` | ✅ |
| BakedModelDecorator 接口 | `pipeline/api/BakedModelDecorator.java` | ✅ |
| BlockEntityDecorator 接口 | `pipeline/api/BlockEntityDecorator.java` | ✅ |
| BakedModelContext | `pipeline/context/BakedModelContext.java` | ✅ |
| BlockEntityRendererContext | `pipeline/context/BlockEntityRendererContext.java` | ✅ |
| OffsetDecorator | `pipeline/decorator/OffsetDecorator.java` | ✅ |
| RotationDecorator | `pipeline/decorator/RotationDecorator.java` | ✅ |
| TextDecorator | `pipeline/decorator/TextDecorator.java` | ✅ |
| TextBlockRenderer 装饰器链 | `client/renderer/TextBlockRenderer.java` | ✅ |
| SubModelDecorator | `pipeline/decorator/SubModelDecorator.java` | ⚠️ **[已废弃]** 同上，Sodium/Indium 环境下不可用 |
| SubModelRendererBase 基类 | `pipeline/decorator/SubModelRendererBase.java` | ⚠️ **[已废弃]** 同上 |
| UnifiedRenderPipelineRegistry | `pipeline/UnifiedRenderPipelineRegistry.java` | ✅ |

**2026-12-02 修复补充（已并入上述组件）**：

| 修复项 | 说明 |
|--------|------|
| `ModelPluginRegistry.resolveBlock()` multipart 解析 | 重写为从右向左逐段剥离 `-` 后缀的回退匹配（`block/bench02-left` → `block/bench02`），使连接变体模型的旋转装饰器正确生效 |
| `lookupBlock()` 注册表存在性判定 | 改用 `Registries.BLOCK.containsId()`，规避未注册 ID 返回 `Blocks.AIR` 导致回退逻辑失效的问题 |
| 长椅系列模型纹理变量修复 | bench01/02/03 全部变体模型的 `#missing` 纹理变量替换为已定义的 `#0`，补全纹理路径命名空间前缀，根治不触发连接的方块也紫黑的问题 |
| blockstate left/right 映射约定 | bench01/02/03 与 bus_stop_pole 统一采用 `left=true → *-right` 模型、`right=true → *-left` 模型的映射（详见 apiWiki §3.10） |

**2026-12-03 修复补充（长椅系列收尾）**：

| 修复项 | 说明 |
|--------|------|
| bench01 right 端头贴图修正 | right 端头模型变量 `#2` 改用独立端头贴图 `bench01-left_{wood}_2`（left/right 几何互为镜像，共用唯一端头贴图），修复两侧连接端头视觉重复 |
| 26 个物品模型统一走数据生成 | 删除 `models/item` 下全部手写长椅物品模型 JSON（13×2 变种），改由 `ItemDisplayScaleProvider` 按包围盒自动计算 `display.gui` 缩放，全变种物品风格统一 |
| 父模型逐段回退 | `resolveInheritedBaseModelPath()` 从末尾 `_` 逐段剥离回退查找基础模型路径，兼容 `dark_oak`/`pale_oak` 等双下划线木材名的变体物品模型包围盒计算 |

**2026-12-13 修复补充（普通方块物品模型五档统一展示）**：

| 修复项 | 说明 |
|--------|------|
| `ItemDisplayScaleProvider` 升级五档统一生成 | 原实现仅补齐 `display.gui` 缩放，手持档位缺失导致大型物品在手中无约束渲染遮挡视野。现改为读取官方 `block/block.json` 五档基准参数，为所有普通方块物品模型生成 gui/ground/fixed/thirdperson_righthand/firstperson_righthand 完整五档 display |
| 自适应缩放 + 中心修正 | `readBlockModelBounds()` 同时统计包围盒最大跨度与几何中心；统一缩放因子 `min(1, 16/最大跨度)` 约束大型模型；`computeCenterFix()` 按档位旋转与缩放反推中心补偿平移 `Δ = -R·S·((C-8)/16)`，消除超界模型（几何中心 ≠ (8,8,8)）绕原点旋转导致的错位 |
| 生成范围 | 69 个普通方块物品模型均具备完整五档 display，无缺失档位；路标类保持 `RoadSignsBlockDataProvider` 硬编码特化模板不变 |
| 输入防御 | 最大跨度非正数时返回 null 跳过生成，避免除零与异常值（生成结果无 NaN/Infinity） |

**2026-12-14 修复补充（变种批量注册与样式接管）**：

| 修复项 | 说明 |
|--------|------|
| 纹理变种批量注册 | `TextureVariantRegistry.registerAll()` 新增 14 个独立变种方块（bench03/04 序号、公交站×5、告示板01×2、盲道×2、`utility_pole_ground`），复用基础方块类 + 静态纹理覆盖构造函数；纹理覆盖映射单点定义供注册与模型解析同源复用，避免紫黑方块 |
| 代码构造父继承子模型 | `BenchVariantModelResolver` 以 `Series`/`Shape` 枚举展开「变体模型 ID → 父模型 + 覆盖映射」，通过 Fabric `ModelResolver` 返回空 `elements` 的 `JsonUnbakedModel`（parent 继承几何、自有 textureMap 承载覆盖），几何 JSON 零重复 |
| `resolveBlock()` 双分隔符回退 | 从 2026-12-02 的仅剥 `-` 后缀升级为 `stripRightmostSegment()` 双分隔符（`-`/`_` 取最右）逐段回退，连接变体与变种名分段统一命中，样式装饰器（旋转/偏移）对全部非椅子变种生效 |
| `ItemDisplayScaleProvider` 双模式父模型回退 | `resolveInheritedBaseModelPath()` 升级为先剥尾部数字段（适配 `bus_stop_roof02` 拼接命名）、再剥 `_` 分段（适配 `bench03_2` 序号命名）的双模式逐层回退 |
| 优雅降级 | 父模型也无法解析时回退标准方块基准（16 单位、中心 8,8,8），保证每个物品模型都具备完整五档 display，杜绝「仅 parent 无 display」残缺状态 |

**2026-12-14 修复补充（街道块模型自动算形 + 形状变种回退）**：

| 修复项 | 说明 |
|--------|------|
| 统一接线基类 `ModelShapeStreetBlock` | 新建抽象基类（继承 `StreetBlock` + `ShapeProvider`/`ShapeDetail`）：内置 `MODEL_SHAPE = ShapeProvider.ofModel()`、全局 `OUTLINE/COLLISION_SHAPE_CACHE`（`ConcurrentHashMap`）、`toFacingShape` 先 `rotateY` 再按 `getOffset`（格→16 像素）`translate`，与渲染期 Rotation→Offset 顺序严格一致。9 个街道方块（配电箱3、马路牙子、缴费二维码牌、路灯杆、公交站牌、告示板系列、顶棚、顶棚支架、侧栏公告牌）继承即完成碰撞/选择箱接线，消除 8 份重复样板 |
| `BusStopPoleBlock` 独立接线 | 继承 `StreetBlock`（而非 `ModelShapeStreetBlock`）的方块单独实现 `ShapeProvider`/`ShapeDetail` 复用同一范式（`ofModel` + 全局状态缓存 + 按朝向旋转），并移除原 `ShapePreset.POST` 硬编码 |
| `ShapeResolver` 变种模型回退 | 系列变种无独立模型 JSON（客户端以父继承动态构造），服务端缺文件时 `parseFallbackParent` 先剥 `SHAPE_SUFFIXES`（`-left/-right/-long`）再从长到短截前缀命中「首个存在的基础模型」递归解析；`modelFileExists` + `knownModelIds` 缓存命中避免重复无效 IO；修复变种无碰撞箱/无法选中的问题 |
| `src/main/generated` 纳入资源目录 | `build.gradle` 的 `sourceSets.main.resources.srcDirs` 显式加入数据生成输出目录，blockstate 进入运行时 classpath 与最终 jar；此前生成的 blockstate 进不了 classpath 是变种无碰撞/不可选的另一关键阻断点 |

### 3.2 待完成项 🚧

| 组件 | 缺失部分 | 影响 |
|------|----------|------|
| **DynamicTextureBakedModel** | 尚无 BakedModel 消费 `deferredTextureOverrideHandler` | 动态贴图无法按 BlockState 切换 |
| **EmissiveBakedModel** | 尚无 BakedModel 消费 `deferredEmissiveHandler` | 动态发光无法按 BlockState 计算 |
| **MultiBlock BakedModel** | 接口+Plugin 已有，缺渲染时合并模型的 BakedModel | 多方块组合不可见 |
| **子模型 Sodium/Indium 兼容** | SubModelBakedModel/SubModelDecorator 在 Sodium+Indium 下存在面剔除异常 | 子模型功能仅 vanilla 环境可用，代码已标记 @Deprecated |

**三个缺失项的共性问题**：handler 已存入 BakedModelSpec，但 `SubModelBakedModel.getQuads()` 只消费了 `deferredSubModelHandler`，Texture/Emissive handler 暂存但未被读取。

> ⚠️ **2026-12-02 澄清**：长椅系列方块的紫黑贴图问题**并非**缺 emitter 所致，
> 而是模型 JSON 大量使用未定义纹理变量 `#missing`；长椅系列未实现 `StatefulTextureProvider`，
> 两套机制互不相关。`DynamicTextureBakedModel` 缺失仍按上表待办跟进。

### 3.3 技术方案与实现的关键差异

| 差异点 | 方案文档描述 | 实际代码实现 | 影响评估 |
|--------|-------------|-------------|---------|
| AnchorPoint 预定义常量 | `AnchorPoint.BOTTLE_SLOT_1/2/3` 作为预定义静态常量 | `AnchorPoint` 无任何预定义常量，方块自行 `new AnchorPoint(...)` | 用户代码中需自行创建，缺少开箱即用的锚点库 |
| SubModelHandler 签名 | `(anchor, state) -> modelPath` | 完全一致 ✅ | — |
| bake 阶段使用 defaultState | 文档未明确说明 | `ModelBakePluginRegistry.bakeChain(block, block.getDefaultState(), ...)` | 静态路径正确；动态路径 handler 需在渲染时用实际 state 重新求值 |
| DynamicModelDecorator | 文档提及但未强调必要性 | 分流关键：不实现此接口 = 静态路径 = 所有状态同一模型 | 若测试方块不实现此接口，LIT 切换不会改变贴图 |
| EmissivePlugin 延迟注册 | 预期所有动态方块均可延迟 | 当前仅检查 `DynamicModelDecorator`，与 DynamicTexturePlugin 一致 | 逻辑一致，无问题 |

---

## 4. 测试方块配置（与当前架构对齐版）

### 4.1 对比：原始方案 vs 当前架构对齐版

原始测试方案中的 `AnchorPoint.BOTTLE_SLOT_1` 等预定义常量**当前不存在**，需改为：
- 方案 A：在 `AnchorPoint` 中添加预定义常量
- 方案 B：测试方块内联创建（当前 WineCabinetBlock 的做法）

推荐方案 A——一步到位，便于后续复用。但需确认不破坏现有 `WineCabinetBlock` 的独立锚点布局（6 个槽位 vs 3 个槽位）。

### 4.2 测试方块 1：TestWineCabinetBlock（子模型测试）

```java
/**
 * 测试酒柜方块——验证 SubModelComposerPlugin。
 * <p>
 * 基础模型：glass（透明玻璃外壳）
 * 子模型：3 个 oak_planks（模拟酒瓶，缩小至 30%）
 * 实现 DynamicModelDecorator：渲染时按 BlockState 动态求值子模型
 * </p>
 */
public class TestWineCabinetBlock extends CustomBlock
        implements Directional, SubModelProvider, DynamicModelDecorator, Layered {

    private static final List<AnchorPoint> ANCHORS = List.of(
        new AnchorPoint("bottle_slot_1", new Vec3d(0.25, 0.35, 0.5), Vec3d.ZERO, 0.3f),
        new AnchorPoint("bottle_slot_2", new Vec3d(0.50, 0.35, 0.5), Vec3d.ZERO, 0.3f),
        new AnchorPoint("bottle_slot_3", new Vec3d(0.75, 0.35, 0.5), Vec3d.ZERO, 0.3f)
    );

    public TestWineCabinetBlock(Settings settings) {
        super(settings);
        setDefaultState(initDirection(getDefaultState()));
    }

    @Override public List<AnchorPoint> getAnchors() { return ANCHORS; }

    @Override
    public SubModelHandler getSubModelHandler() {
        return (anchor, state) -> switch (anchor.name()) {
            case "bottle_slot_1" -> "minecraft:oak_planks";
            case "bottle_slot_2" -> "minecraft:spruce_planks";
            case "bottle_slot_3" -> "minecraft:birch_planks";
            default -> null;
        };
    }

    @Override public RenderLayerType getRenderLayerType() { return RenderLayerType.CUTOUT; }
    @Override public void appendProperties(...) { super.appendProperties(builder); Directional.super.appendProperties(builder); }
}
```

**blockstate JSON 要点**：
```json
{ "variants": { "facing=north": { "model": "chinese-core-building:block/glass" }, ... } }
```

### 4.3 测试方块 2：TestLightBulbBlock（贴图 + 发光测试）

```java
/**
 * 测试灯泡方块——验证 DynamicTexturePlugin + EmissivePlugin。
 * <p>
 * LIT=false: stone 贴图, 发光 0
 * LIT=true:  stone_bricks 贴图, 发光 15
 * 实现 DynamicModelDecorator：渲染时按实际 LIT 状态动态切换贴图和发光等级
 * </p>
 */
public class TestLightBulbBlock extends CustomBlock
        implements StatefulTextureProvider, LightEmissive, DynamicModelDecorator, Layered {

    public static final BooleanProperty LIT = Properties.LIT;

    public TestLightBulbBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(LIT, false));
    }

    @Override public TextureOverrideHandler getTextureOverrideHandler() {
        return (state) -> state.get(LIT)
            ? Map.of("#all", "minecraft:block/stone_bricks")
            : Map.of("#all", "minecraft:block/stone");
    }

    @Override public EmissiveHandler getEmissiveHandler() {
        return (state) -> state.get(LIT) ? 15 : 0;
    }

    @Override public RenderLayerType getRenderLayerType() { return RenderLayerType.CUTOUT; }
    @Override public void appendProperties(...) { super.appendProperties(builder); builder.add(LIT); }
}
```

**⚠️ 架构阻塞点**：此方块正确运行需要 `DynamicTextureBakedModel` 和 `EmissiveBakedModel` 两个组件完成（当前 🚧）。

---

## 5. 实施路线图

### 阶段一：补齐渲染层消费方（阻塞项，优先）

| 步骤 | 任务 | 说明 |
|:----:|------|------|
| 5.1 | 实现 `DynamicTextureBakedModel` | 渲染时从 `deferredTextureOverrideHandler` 获取贴图覆盖，替换 Quad 材质 |
| 5.2 | 实现 `EmissiveBakedModel` | 渲染时从 `deferredEmissiveHandler` 获取发光等级，设置 Quad 自发光标志 |
| 5.3 | 集成到 `ModelPluginRegistry` | 在 DECORATOR 阶段注册两个新 BakedModel 包装器 |

### 阶段二：测试方块实现

| 步骤 | 任务 | 依赖 |
|:----:|------|------|
| 5.4 | 创建 `TestWineCabinetBlock` | 阶段一完成 |
| 5.5 | 创建 `TestLightBulbBlock` | 5.1 + 5.2 完成 |
| 5.6 | 创建 `TestGearBlock`（动画测试）| 验证 AnimationHandler 的 `List<Transform>` 逐帧更新 |

### 阶段三：缓存与优化

| 步骤 | 任务 |
|:----:|------|
| 5.7 | 模型实例缓存（Caffeine 或 HashBiMap）→ 避免重复加载同一 Identifier 的 UnbakedModel |
| 5.8 | Quad 缓存 → 静态路径方块缓存 `List<BakedQuad>`，跳过重复 bake 调用 |
| 5.9 ✅ | 街道块形状/偏移缓存（2026-12-04 完成，2026-12-14 补充接口说明与统一接线基类）→ `Offset.getOffset` 零分配（共享 `ZERO_OFFSET` + 朝向查找表）；`StreetBlock` 按 (ShapePreset, FACING) 缓存旋转后形状；`EmergencyTelephoneBoothBlock` 按 BlockState 缓存 outline/collision 形状。配套能力接口 `ShapeProvider`（`getShape`/`ofPreset`/`ofModel` 静态工厂）+ `ShapeDetail`（碰撞/选择 LOD 档位）与 `util/shape` 数据层（`PixelBox`/`BlockShape`/`ShapePreset`/`ShapeLod`/`ShapeResolver`）。2026-12-14 新增统一接线基类 `ModelShapeStreetBlock`（9 个街道方块一键算形）与 `ShapeResolver` 变种模型回退（`parseFallbackParent`），详细 API 见 apiWiki §3.13 |
| 5.10 ✅ | 文字渲染热路径缓存（2026-12-08 完成）→ `TextBlockRenderer` 按 BlockState 缓存装饰器链（`ConcurrentHashMap.computeIfAbsent`，消除每帧链重建 + 重复 `getLines()`）；`TextDecorator` 套字体 / 发光排版结果 LRU 缓存（各 128 条，消除每帧每行 `Text.copy()` 与 `wrapLines`）；旋转四元数静态常量 `FACE_OUTSIDE_ROTATION` |
| 5.11 ✅ | 护柱下沉状态自计算（2026-12-15 完成）→ `Offset` 接口保持纯状态偏移（仅 `getOffset(BlockState)`，**不新增世界感知方法**）；`OffsetDecorator` 的 BakedModel 与 BlockEntityRenderer 两条管线仅调用单状态版本。需要在下方为消防类型方块时整块下沉的 `FireHydrantBollardBlock` 新增布尔状态属性 `SUNK`，判定结果在放置（`getPlacementState`）与下方邻居变化（`getStateForNeighborUpdate`）阶段通过消防栓族基类静态方法 `FireHydrantBlock.isFireHydrantBelow`（`instanceof FireHydrantBlock`，覆盖消防栓 / 三通连接器等子类）写入自身状态，`getOffset(BlockState)` 按状态返回预构建下沉偏移常量（零分配）或共享零偏移，`getCollisionShape` 下沉态返回 `VoxelShapes.empty()`（顶部不保留碰撞箱）。状态驱动 → 渲染热路径零世界依赖，偏移量完全可由 BlockState 缓存命中 |

### 阶段四：MultiBlock

| 步骤 | 任务 |
|:----:|------|
| 5.9 | 实现 MultiBlock BakedModel → 渲染时扫描相邻方块，合并顶点到当前模型 |

---

## 6. 架构风险与技术债务

### 6.1 已知风险

| 风险 | 严重度 | 说明 |
|------|:------:|------|
| bake 阶段只用 defaultState | ⚠️ 中 | 静态路径方块的所有 BlockState 实例共享同一个 BakedModelSpec（贴图/子模型完全一致）。若某方块需要按状态切换贴图，必须实现 `DynamicModelDecorator` |
| SubModelBakedModel 未消费 Texture/Emissive handler | 🔴 高 | handler 已正确存入 spec，但渲染时未读取——动态贴图和发光功能实际上不可用 |
| AnchorPoint 缺少预定义常量 | 🟡 低 | 每个测试方块手动 new 锚点，不符合"开箱即用"目标 |
| 子模型 Sodium/Indium 兼容 | 🔴 高 | SubModelBakedModel/SubModelDecorator 在 Sodium+Indium 环境下存在面剔除异常（特定朝向下子模型消失、站在方块顶部仅渲染单面）。根因涉及 transform 后 cullFace 方向失配、vanilla BakedQuad 与 Indium 顶点法线编码不兼容等。已标记为 @Deprecated，仅保留供 vanilla 环境测试，待完整重新设计后修复 |

### 6.2 技术债务

1. **subModelProvider → SubModelComposerPlugin 中的两重路径混合**：静态立即求值 + 延迟 handler 注册在同一个 plugin 中耦合，后续可拆分为 `StaticSubModelComposerPlugin` + `DeferredSubModelComposerPlugin`
2. **MultiBlockHandler 需要 World 参数**：`handle(BlockState, World, BlockPos)` 中的 World 在 bake 阶段为 null——MultiBlock 只能在渲染时按实际 World 求值，与当前架构的 bake 阶段语义冲突

---

## 7. 装饰器模式重构（2026-10-17，2026-10-18 更新文字渲染）

### 7.1 背景

原有架构中，BakedModel 管线（`postProcessing/*.java`）和 BlockEntityRenderer 管线（`TextBlockRenderer`）的变换逻辑（旋转/偏移）各自独立实现，存在代码重复和变换不一致的风险。

### 7.2 重构方案

采用**装饰器设计模式**，将两条渲染管线统一到同一套装饰器链中：

```mermaid
flowchart TD
    subgraph API["装饰器接口层 (pipeline/api/)"]
        A_UNI["UnifiedRenderDecorator&lt;T, R&gt;\n统一接口 + Priority 枚举"]
        A_BM["BakedModelDecorator&lt;R&gt;\nBakedModel 管线专用接口"]
        A_BE["BlockEntityDecorator&lt;R&gt;\nBlockEntity 管线专用接口"]
    end

    subgraph CTX["渲染上下文层 (pipeline/context/)"]
        C_BM["BakedModelContext\n封装 emitBlockQuads 参数"]
        C_BE["BlockEntityRendererContext&lt;T&gt;\n封装 BlockEntityRenderer 参数"]
    end

    subgraph IMPL["装饰器实现层 (pipeline/decorator/)"]
        I_OFF["OffsetDecorator\n偏移变换（双接口）"]
        I_ROT["RotationDecorator\n旋转变换（双接口）"]
        I_TXT["TextDecorator\n文字渲染（由 TextBlockRenderer 创建，持有 TextRenderer）"]
        I_SUB["SubModelDecorator\n子模型渲染（仅 BakedModel 管线）"]
        I_BASE["SubModelRendererBase\n子模型渲染公共基类"]
    end

    subgraph REG["注册中心 (pipeline/)"]
        R_REG["UnifiedRenderPipelineRegistry\n装饰器注册、链式组装、自动分发"]
    end

    API --> CTX --> IMPL --> REG
```

### 7.3 装饰器链结构

**BakedModel 管线**（模型烘焙后处理）：

```mermaid
flowchart LR
    A["OffsetDecorator\nPriority.OFFSET = 100"] --> B["RotationDecorator\nPriority.ROTATION = 0"]
    B --> C["TextDecorator\nPriority.TEXT = -500"]
    C --> D["SubModelDecorator\nPriority.SUB_MODEL = -1000"]
    D --> E["原始模型"]
```

**BlockEntityRenderer 管线**（每帧渲染）：

```mermaid
flowchart LR
    A2["OffsetDecorator\nPriority.OFFSET = 100"] --> B2["RotationDecorator\nPriority.ROTATION = 0"]
    B2 --> C2["TextDecorator\nPriority.TEXT = -500"]
    C2 --> D2["原始渲染器"]
```

**优先级规则**：数值越小越先执行（越靠近内层）。

**包装方向规则（两条管线相反）**：

| 管线 | 链构建 | 包装方向 | 原因 |
|------|--------|----------|------|
| BakedModel | `BakedModelDecorator.createChain` | 降序（高优先级先包装外层） | `RenderContext.pushTransform` 后进先出 |
| BlockEntityRenderer | `BlockEntityDecorator.createChain` | 升序（低优先级先包装内层） | `MatrixStack` 右乘，执行顺序即变换顺序 |

两条管线排序规则相同（按优先级升序排序），但包装方向相反，最终矩阵统一为 `T(offset) * R(angle)`：先旋转，再沿世界方向平移。
**历史 bug**：BER 管线原用降序包装，导致偏移向量被旋转扭曲（EAST 朝向的 1.5 方块偏移被转到北侧），文字与模型分离；改为升序后修复。

**文字朝向修正**：TextDecorator 内部固定绕 Y 轴旋转 180°，修正 Minecraft 文字默认朝向（-Z 面向方块内部），使文字面向外部玩家（+Z 方向）。

**文字阴影**：`TextRenderer.draw` 的 `shadow` 参数传 `false`，关闭投影。路标文字是贴在板面上的"印刷字"，投影会在浅色板面上形成深色描边，降低可读性且不符合真实路牌观感。发光分支走 `drawWithOutline`，该方法本身无 shadow 参数（绘制描边 + 填充，同时强制满亮度实现自发光）。

### 7.4 后处理包装器重构

`OffsetBakedModel` 和 `RotationBakedModel` 现在继承公共基类 `DecoratorBakedModel<D>`，消除约 60 行重复代码：

```java
// 重构前：每个类独立实现 emitBlockQuads + getQuads
public class OffsetBakedModel extends ForwardingBakedModel {
    private static final OffsetDecorator DECORATOR = new OffsetDecorator();
    @Override
    public void emitBlockQuads(...) { /* 重复逻辑 */ }
    @Override
    public List<BakedQuad> getQuads(...) { return wrapped.getQuads(...); }
}

// 重构后：继承公共基类，仅声明装饰器和条件
public class OffsetBakedModel extends DecoratorBakedModel<OffsetDecorator> {
    private static final OffsetDecorator DECORATOR = new OffsetDecorator();
    public OffsetBakedModel(BakedModel original) {
        super(original, DECORATOR, state -> state.getBlock() instanceof Offset);
    }
}
```

### 7.5 子模型渲染重构 ⚠️ 已废弃

> **⚠️ 2026-11 废弃通知**：子模型功能在 Sodium + Indium 环境下存在面剔除异常，
> 已于 2026-11-08 标记为 `@Deprecated`。以下内容保留作为历史参考，
> 当前仅适用于无 Sodium/Indium 的 vanilla 环境。

`SubModelDecorator` 和 `SubModelBakedModel` 共享 `SubModelRendererBase` 基类，消除约 150 行重复代码：

| 提取的公共逻辑 | 说明 |
|---------------|------|
| `modelCache` | 线程安全的模型缓存（ConcurrentHashMap） |
| `deferredCache` | 延迟求值缓存（BlockState → SubModelEntry 列表） |
| `resolveSubModelEntries()` | 解析子模型条目（支持立即/延迟两种模式） |
| `initializeSubModels()` | 延迟初始化（线程安全，仅执行一次） |
| `loadModelWithFallback()` | 模型加载与回退策略 |
| `isMissingModel()` | 缺失模型判断 |

### 7.6 关键设计决策

| 决策 | 说明 |
|------|------|
| **分离两个装饰器接口** | Java 泛型限制：一个类不能实现相同接口不同泛型参数，因此创建 `BakedModelDecorator` 和 `BlockEntityDecorator` 两个独立接口 |
| **TextDecorator 独立创建** | TextDecorator 持有 TextRenderer 引用，由 TextBlockRenderer 构造函数创建，避免 MinecraftClient.getInstance().textRenderer 在初始化阶段返回 null |
| **BlockEntityRenderer 完整装饰器链** | TextBlockRenderer 通过 `createBlockEntityChain()` 获取 Offset→Rotation→Text 完整链，保证与 BakedModel 管线变换一致 |
| **两条管线包装方向相反（2026-10 修复）** | BakedModel 侧降序（`pushTransform` 后进先出），BER 侧升序（`MatrixStack` 右乘）。原 BER 侧误用降序导致偏移被旋转扭曲、文字与模型分离 |
| **文字 180° 翻转** | TextDecorator 内部固定绕 Y 轴旋转 180°，修正 Minecraft 文字默认朝向（-Z），使文字面向外部玩家 |
| **文字关闭阴影（2026-10）** | `TextRenderer.draw` 的 `shadow` 传 `false`，避免投影在浅色板面上形成深色描边；发光分支走 `drawWithOutline`（本身无 shadow 参数） |
| **共享装饰器实例** | Offset/Rotation 装饰器在两条管线间共享，保证变换逻辑完全一致 |
| **偏移零分配（2026-12-04）** | `Offset.getOffset` 返回共享常量/预构建查找表，禁止逐查询分配新的 float 数组。默认实现返回 `Offset.ZERO_OFFSET`，`OffsetDecorator` 对非 Offset 方块同样复用该常量，消除渲染热路径的小对象分配与 GC 压力 |
| **朝向形状缓存（2026-12-04）** | `StreetBlock` 按 (ShapePreset, FACING) 缓存旋转后的最终 `VoxelShape`，`EmergencyTelephoneBoothBlock` 按 BlockState 缓存 outline/collision 形状，避免每查询重建体素形状（消除 `root.tick` 数百毫秒掉刻） |
| **装饰器链按 BlockState 缓存（2026-12-08）** | `TextBlockRenderer` 用 `Map<BlockState, Function> chainCache`（`ConcurrentHashMap.computeIfAbsent`）缓存装饰器链。链内容仅由方块状态确定（装饰器注册为静态实例），每帧每方块重建 ArrayList/遍历排序/lambda 包装是无意义开销；同状态方块只组装一次，且渲染入口改用 `getLineCount()` 判空、消除链内重复 `getLines()`。链内基础渲染函数改为 `renderTextFromContext` 方法引用，行为与逐帧重建完全一致 |
| **套字体 / 发光排版结果 LRU 缓存（2026-12-08）** | `TextDecorator` 用同步 LRU 缓存（`LinkedHashMap` 访问序 + `removeEldestEntry`，上限 128 条）缓存两种跨帧稳定中间产物：`applyDefaultFont` 结果（免每帧每行 `Text.copy()` 分配）与发光行 `wrapLines(Integer.MAX_VALUE)` 排版结果（`OrderedText`，免每帧每行完整排版）。字体渲染器引用在生命周期内不变（字段化缓存），缓存输出与逐帧计算像素级一致 |
| **旋转四元数静态常量（2026-12-08）** | 文字 180° 朝向修正统一复用 `FACE_OUTSIDE_ROTATION`（`Quaternionf.rotateY(PI)` 静态实例）。`MatrixStack.multiply` 只读入参，跨行复用安全，消除每行每帧 `new Quaternionf()` |
| **护柱下沉状态自计算（2026-12-15）** | 部分方块需按邻居方块判定偏移（如消防栓护柱在下方为消防类型方块时整块下沉一格嵌入底座）。为避免修改既有 `Offset#getOffset(BlockState)` 公共签名并保持渲染热路径零世界依赖，采用<b>状态自计算</b>而非世界感知查询：`FireHydrantBollardBlock` 新增布尔状态属性 `SUNK`，判定结果在放置 / 下方邻居更新阶段写入自身状态（`getPlacementState` / `getStateForNeighborUpdate`，通过消防栓族基类静态方法 `FireHydrantBlock.isFireHydrantBelow` 判定下方方块——`instanceof FireHydrantBlock`，覆盖消防栓 / 三通连接器等子类），`getOffset(BlockState)` 仅按状态返回预构建下沉偏移常量（零分配）或共享零偏移，`getCollisionShape` 下沉态返回 `VoxelShapes.empty()`。渲染期不访问世界、不新增接口方法，偏移量完全由 BlockState 决定，天然适配按状态缓存（BakedModel / 形状缓存均按 BlockState 命中） |
| **形状系统（2026-12-14 补充，2026-12-14 扩展统一基类与变种回退）** | 碰撞/选择箱独立于渲染管线：`ShapeProvider`（`ofPreset`/`ofModel` 静态工厂）提供按状态默认姿态几何，`ShapeDetail` 独立声明碰撞/选择 LOD 档位（默认碰撞 SIMPLE、选择 FULL）。`ShapeResolver` 从 blockstate/模型 JSON 自动解析并与渲染模型天然一致；电话亭（`EmergencyTelephoneBoothBlock`）将碰撞档位置为 FULL 保留中空结构，最终形状按 BlockState 缓存（`OUTLINE/COLLISION_SHAPE_CACHE`），且转换顺序（`rotateY` 后 `translate`）与渲染期 `RotationBakedModel`/`OffsetDecorator` 严格一致。2026-12-14 扩展：抽象基类 `ModelShapeStreetBlock` 统一 9 个街道方块的算形接线（内置 `ofModel` + 全局状态缓存，变换顺序仍为旋转→偏移）；`ShapeResolver` 对无独立模型 JSON 的系列变种按客户端同款的「形状后缀剥离 + 逐段前缀回退」（`parseFallbackParent`）取基础模型几何；`src/main/generated` 纳入资源目录保证 blockstate 可读。详见 apiWiki §3.13 |
| **blockstate 驱动模型变体切换（2026-12-15，Monitor01）** | `Monitor01Block` 的头朝向模型变体切换不进入渲染期热路径：方块实现 `Interactive`（覆写 `getInteraction()` 返回 `BlockInteraction` 处理器），右键点击时**仅在服务端**把 `HEAD` 枚举属性写为 `Monitor01Head.next()`（center→front→left→right→center 循环），模型变体由 blockstate multipart 在**加载期**完成选择——与长椅连接变体同机制。渲染侧零运行时代码：变体模型在烘焙/加载时静态确定，朝向右旋仍由 `Directional` 渲染期完成，交互与渲染完全解耦 |
| **blockstate 驱动支架伸出（2026-12-15，BusStopPole）** | `BusStopPoleBlock` 的支架左右伸出变体同样不进入渲染期热路径：方块改继承 `StreetBlock`（移除自动邻居连接）、实现 `Interactive`，`getInteraction()` 空手右键时**仅在服务端**按玩家相对方块的水平方位（点积比较左/右手侧方向）写入 `LEFT`/`RIGHT` 布尔属性，同侧再击收回（双 false 归位），手持物品时返回 `PASS` 放行放置；模型变体由 blockstate multipart 在**加载期**按 `left=true→-right` / `right=true→-left` 选定；形状系统沿用 `ShapeProvider.ofModel()` + 全局状态缓存 + 按朝向旋转（无偏移）。渲染侧零世界依赖，交互状态完全由 BlockState 表达 |
| **BlockEntityDecorator.getPriorityValue() 声明为抽象** | 避免与 BakedModelDecorator 的默认方法继承冲突，由实现类显式委托 |
| **DecoratorBakedModel 泛型约束** | `D extends BakedModelDecorator<Void>`，确保类型安全 |
| **渲染器注册机制（2026-10 修复）** | 原 `Renderers.Registry` 枚举 + 类字面量模式因 JLS §12.4.1（类字面量不触发初始化）导致工厂从未注册，已改为 `Renderers.initRenderers()` 直接调用 `BlockEntityRendererRegistry.register()` |

---

## 8. 附录：原版模型纹理变量参考

| 模型 | JSON 路径 | 纹理变量 | 可用贴图 |
|------|----------|----------|----------|
| `cube_all` | `block/cube_all` | `#all` | 任意 16×16 贴图 |
| `cube` | `block/cube` | `#up`, `#down`, `#north`, `#south`, `#east`, `#west` | 各面独立 |
| `cube_column` | `block/cube_column` | `#end`, `#side` | 顶底 + 侧面 |
| `glass` | `block/glass`（继承 `cube_all`） | `#all` | `block/glass` |
| `stone` | `block/stone`（继承 `cube_all`） | `#all` | `block/stone` |
| `stone_bricks` | `block/stone_bricks`（继承 `cube_all`） | `#all` | `block/stone_bricks` |
| `oak_planks` | `block/oak_planks`（继承 `cube_all`） | `#all` | `block/oak_planks` |