# Block Properties API Wiki

> 方块能力接口体系 —— 以接口声明能力，客户端自动消费，遵循开闭原则（OCP）。

---

<!-- 文档元信息（论文式标准头） -->
| 项目 | 内容 |
|------|------|
| **文档名称** | 方块能力接口 API 文档 |
| **编写时间** | 2026-10-29 |
| **最近修订** | 2026-12-14 |
| **作者** | Alioces &lt;1832321966@qq.com&gt; |
| **审核人** | Alioces |
| **文档状态** | 已审核，接口层次与当前代码一致 |

**修订记录**

| 版本 | 日期 | 修订人 | 摘要 |
|:----:|------|--------|------|
| v1.0 | 2026-10-29 | Alioces | 初始编写 |
| v1.1 | 2026-12-02 | Alioces | 补全接口层次图（烘焙链/连接/轴向接口）；新增 §4 模型烘焙链能力接口汇总 |
| v1.2 | 2026-12-03 | Alioces | 同步长椅系列纹理变量约定（bench01 left/right 端头共享独立端头贴图、long 复用主系列贴图）；补充 `StatefulTextureProvider` 覆盖映射与物品模型统一数据生成状态 |
| v1.3 | 2026-12-04 | Alioces | §3.3 Offset 同步零分配优化：`getOffset` 返回类型修正为 `float[]`、明确禁逐查询分配数组、推荐预构建朝向查找表（`StreetBlock.buildFacingOffsetTable`）与共享 `ZERO_OFFSET` 常量范式 |
| v1.4 | 2026-12-08 | Alioces | §3.5 文字渲染热路径缓存同步：`TextBlockRenderer` 装饰器链按 BlockState 缓存（`chainCache` computeIfAbsent）、`TextDecorator` 套字体/发光排版 LRU 缓存、旋转四元数静态常量 `FACE_OUTSIDE_ROTATION`，更新文字绘制细节表与关键一致性保证说明 |
| v1.5 | 2026-12-13 | Alioces | 物品模型统一数据生成状态升级：`ItemDisplayScaleProvider` 由仅补 `display.gui` 缩放扩展为按官方 block/block.json 五档基准生成完整 display（gui/ground/fixed/thirdperson/firstperson），新增 `ModelBounds` 几何中心统计与 `computeCenterFix` 中心平移修正，统一缩放 `min(1, 16/最大跨度)` 约束超界模型；路标类特化生成逻辑不变 |
| v1.6 | 2026-12-14 | Alioces | 新增 §4.5 变种批量注册与代码构造子模型（纹理变种）专项讲解：`TextureVariantRegistry`（静态工具类 + registerAll 范式，14 个独立变种方块）、`BenchVariantModelResolver`（Series/Shape 枚举 + 空 elements 父继承子模型）、`TextureOverrideModelLoader`（Access Widener 写入 textureMap）、`ModelPluginRegistry.resolveBlock`（`stripRightmostSegment` 双分隔符逐段回退）、`ItemDisplayScaleProvider`（双模式父模型回退 + 标准基准优雅降级）；命名约定、纹理变量映射、同源覆盖语义全覆盖 |

---

## 1. 设计理念

传统 Fabric Mod 做法：每种方块在客户端写一堆 `if (block instanceof XxxBlock)` 的硬编码判断。本模块**反其道而行之**：

- **方块只声明能力**（通过接口），不关心"谁来消费"
- **客户端统一扫描接口**，自动注册渲染器 / 模型后处理 / 渲染层
- **新增能力 = 新增接口 + 新增消费方**，不改既有代码
- **非渲染能力接口**（如 `PlacementBehavior`）归于 `util` 包，确保 `model` 包职责内聚

```mermaid
flowchart LR
    subgraph Block["方块（实现接口）"]
        R[Rotatable]
        D[Directional]
        O[Offset]
        L[Layered]
        ST[SignTextProvider]
        GI[GuiInteractive]
        PB[PlacementBehavior]
        LC[LineConnectable]
        CC[Connectable]
        SPE[SubModelProvider]
        STE[StatefulTextureProvider]
        LE[LightEmissive]
    end

    subgraph Client["客户端（扫描接口）"]
        RBM[RotationBakedModel]
        OBM[OffsetBakedModel]
        BRLM[BlockRenderLayerMap]
        TBM[TextBakedModel]
        TBR[TextBlockRenderer]
        GSR[GuiScreenRegistry]
        UBC[UseBlockCallback]
        CB[CustomBlock]
        MPC[ModelBakePluginRegistry\n5 插件烘焙链]
        SUB[SubModelBakedModel]
    end

    subgraph Effect["实际效果"]
        ROT[Y 轴旋转]
        DIR[4 方向朝向]
        OFF[3D 偏移]
        CUT[CUTOUT/TRANSLUCENT]
        TXT[文字层叠加]
        GUI[GUI 编辑]
        PLC[自动放置朝向]
        LNK[左右/四向动态连接]
        TEX[状态驱动贴图覆盖]
        EMM[状态驱动发光等级]
    end

    R --> RBM --> ROT
    D --> RBM --> DIR
    O --> OBM --> OFF
    L --> BRLM --> CUT
    ST --> TBM --> TXT
    ST --> TBR --> TXT
    GI --> GSR --> GUI
    GI --> UBC --> GUI
    PB --> CB --> PLC
    LC --> MPC --> LNK
    CC --> MPC --> LNK
    SPE --> SUB --> LNK
    SPE --> MPC --> LNK
    STE --> MPC --> TEX
    LE --> MPC --> EMM
```

> **说明**：文字功能模块是公共基础设施，任何实现 `SignTextProvider` 的方块都可以复用
> 文字渲染、GUI 编辑、网络同步等完整能力，不限于特定方块类型。

---

## 2. 接口层次图

```mermaid
%%{init: {'classDiagram': {'curve': 'linear'}}}%%
classDiagram
    class Block {
        <<Minecraft>>
    }

    class ModelBakeDecorator {
        <<interface, 阶段标识>>
    }

    class SignTextProvider {
        <<interface>>
        +getBlockEntityType()
        +getTextEntity(World, BlockPos)
        +getTextLines(World, BlockPos)
        +getTextLineCount(World, BlockPos)
    }

    class ModelWorldTransformer {
        <<interface, 阶段标识>>
    }

    class Rotatable {
        <<interface>>
        +getRotationAngle(BlockState)
        +onPlace(BlockState, ItemPlacementContext)
        ROTATION: 0~15, 每档 22.5°
    }

    class Directional {
        <<interface>>
        +getRotationAngle(BlockState)
        +onPlace(BlockState, ItemPlacementContext)
        FACING: north/east/south/west, 90° 步进
    }

    class Offset {
        <<interface>>
        +getOffset(BlockState) → float[3]
        ZERO_OFFSET: 共享空偏移常量
    }

    class Layered {
        <<interface>>
        +getRenderLayerType()
    }

    class Interactive {
        <<interface>>
        +getInteraction()
        +blocksDefaultInteraction()
    }

    class GuiInteractive {
        <<interface>>
        +getGuiType() → String
        +getGuiTitle(BlockPos) → Text
        +shouldOpenGui() → boolean
        +canOpenGui(PlayerEntity, BlockPos)
        +onGuiOpened(PlayerEntity, BlockPos)
        GUI_TYPE_MULTI_LINE: "multi_line"
        GUI_TYPE_SINGLE_LINE: "single_line"
        GUI_TYPE_SIMPLE: "simple"
    }

    class OffsetFunction {
        <<@FunctionalInterface>>
        +getOffset()
    }

    class PlacementBehavior {
        <<interface, util 包>>
        +onPlace(BlockState, ItemPlacementContext)
    }

    class SubModelProvider {
        <<interface, 烘焙链>>
        +getAnchors() → List~AnchorPoint~
        +getSubModelHandler() → SubModelHandler
    }

    class StatefulTextureProvider {
        <<interface, 烘焙链>>
        +getTextureOverrideHandler() → TextureOverrideHandler
    }

    class LightEmissive {
        <<interface, 烘焙链>>
        +getEmissiveHandler() → EmissiveHandler
    }

    class AnimatableModel {
        <<interface, 烘焙链>>
        +getAnimationHandler() → AnimationHandler
    }

    class MultiBlockCoordinator {
        <<interface, 烘焙链>>
        +getMultiBlockHandler() → MultiBlockHandler
    }

    class DynamicModelDecorator {
        <<interface, 延迟求值标记>>
    }

    class Axial {
        <<interface>>
        +initAxis(BlockState)
        AXIS: x/y/z
    }

    class Connectable {
        <<interface, util 包>>
        +updateConnection(BlockState, WorldAccess, BlockPos)
        N/E/S/W: 四方向动态连接
    }

    class LineConnectable {
        <<interface>>
        +leftDirection(Direction) / rightDirection(Direction)
        LEFT / RIGHT: 左右侧动态连接
    }

    Block <|-- ModelBakeDecorator
    Block <|-- ModelWorldTransformer
    Block <|-- Layered
    Block <|-- Interactive
    Block <|-- OffsetFunction
    Block <|-- PlacementBehavior

    ModelBakeDecorator <|-- SignTextProvider
    ModelBakeDecorator <|-- SubModelProvider
    ModelBakeDecorator <|-- StatefulTextureProvider
    ModelBakeDecorator <|-- LightEmissive
    ModelBakeDecorator <|-- AnimatableModel
    ModelBakeDecorator <|-- MultiBlockCoordinator
    ModelBakeDecorator <|-- DynamicModelDecorator
    ModelWorldTransformer <|-- Rotatable
    ModelWorldTransformer <|-- Offset
    Interactive <|-- GuiInteractive
    Rotatable <|-- Directional
    Rotatable <|-- Axial
    PlacementBehavior <|-- Rotatable
    Directional <|-- LineConnectable
    PlacementBehavior <|-- Connectable
```

### 典型组合

| 方块类型 | 应实现的接口 |
|----------|-------------|
| 需要旋转 + 偏移的路标 | `Directional` + `Offset` + `Layered` |
| 只需旋转的装饰方块 | `Directional` + `Layered` |
| 可自由角度旋转的方块 | `Rotatable` + `Layered` |
| 半透明方块 | `Layered`（TRANSLUCENT） |
| 纯文字显示方块 | `Directional` + `Offset` + `Layered` + `BlockEntityProvider` + `SignTextProvider` + `GuiInteractive` |
| 可交互编辑的文字方块 | `GuiInteractive` + `SignTextProvider` + `BlockEntityProvider` |
| 需要权限控制的编辑方块 | `GuiInteractive`（覆盖 `canOpenGui` 添加权限检查） |
| 轴向（左右）连接方块（长椅/公交站柱） | `LineConnectable`（继承 `Directional`）+ `Layered`，服务端继承 `AbstractLineConnectingBlock`，blockstate 配 multipart 变体模型 |
| 四方向连接方块（栅栏类） | `Connectable`（继承 `PlacementBehavior`），服务端继承 `AbstractConnectingBlock`，blockstate 配 multipart 变体模型 |

---

## 3. 各接口详细说明

### 3.1 Rotatable（可旋转）

| 项目 | 说明 |
|------|------|
| **用途** | 声明方块支持任意角度旋转（0~15 档，每档 22.5°） |
| **继承** | `extends ModelWorldTransformer, PlacementBehavior` |
| **依赖** | 无（可独立使用） |
| **BlockState 属性** | `ROTATION: IntProperty`（Minecraft 内置 `Properties.ROTATION`） |
| **客户端消费方** | `RotationBakedModel` |
| **服务端消费方** | `CustomBlock.getPlacementState()` 通过 `PlacementBehavior.onPlace()` 自动设置旋转 |
| **构造要求** | `setDefaultState(initRotation(getDefaultState()))` |
| **appendProperties** | 必须显式调用 `Rotatable.super.appendProperties(builder)` |

**核心方法**：

| 方法 | 说明 |
|------|------|
| `initRotation(BlockState)` | 默认 ROTATION=0 |
| `calculateRotation(int)` | 默认原值返回，可自定义旋转值映射 |
| `getRotationAngle(BlockState)` | 从 ROTATION 属性计算弧度角（每档 22.5°） |
| `onPlace(BlockState, ItemPlacementContext)` | 实现 PlacementBehavior，放置时自动设置 ROTATION |
| `getOutlineShape(...)` / `getCollisionShape(...)` | 默认 fullCube，可自定义 |

---

### 3.2 Directional（可朝向）

| 项目 | 说明 |
|------|------|
| **用途** | 声明方块支持 4 方向水平朝向（north/east/south/west） |
| **继承** | `extends Rotatable`（间接继承 `PlacementBehavior`） |
| **依赖** | 无（可独立使用） |
| **BlockState 属性** | `FACING: DirectionProperty`（Minecraft 内置 `Properties.HORIZONTAL_FACING`） |
| **覆盖** | 用 FACING 替代 ROTATION；重写 `onPlace()` 使用 FACING；每方向 90° 增量 |
| **客户端消费方** | `RotationBakedModel`（通过父接口的 `getRotationAngle`） |
| **服务端消费方** | `CustomBlock.getPlacementState()` 通过 `PlacementBehavior.onPlace()` 自动设置朝向 |
| **构造要求** | `setDefaultState(initDirection(getDefaultState()))` |
| **appendProperties** | 必须显式调用 `Directional.super.appendProperties(builder)` |

**核心方法**：

| 方法 | 说明 |
|------|------|
| `initDirection(BlockState)` | 默认 FACING=NORTH |
| `directionToRotation(Direction)` | SOUTH→0, EAST→1, NORTH→2, WEST→3 |
| `getRotationAngle(BlockState)` | 重写 Rotatable：从 FACING 算弧度（每方向 90°） |
| `calculateDirection(ItemPlacementContext)` | 默认取玩家水平朝向 |
| `onPlace(BlockState, ItemPlacementContext)` | 重写 Rotatable：使用 FACING 替代 ROTATION |
| `getOutlineShape(...)` / `getCollisionShape(...)` | 默认 fullCube，可自定义 per-direction |

**getRotationAngle 计算**：

| FACING | rotation | 角度 | 弧度 |
|--------|:--------:|:----:|:----:|
| SOUTH | 0 | 0° | 0 |
| EAST | 1 | 90° | π/2 |
| NORTH | 2 | 180° | π |
| WEST | 3 | 270° | 3π/2 |

---

### 3.3 Offset（可偏移）

| 项目 | 说明 |
|------|------|
| **用途** | 声明方块渲染时需要应用 3D 空间偏移 |
| **依赖** | 无（可与 Rotatable/Directional 任意组合） |
| **BlockState 属性** | 无新增（偏移量由实现类根据已有属性计算） |
| **客户端消费方** | `OffsetBakedModel` + `OffsetDecorator` |

**核心方法**：

| 方法 | 说明 |
|------|------|
| `getOffset(BlockState)` | 返回 `float[]{dx, dy, dz}`，单位为方块格（1.0 = 1 格） |

**零分配约定**：`getOffset` 处于渲染热路径（每帧/每块调用），**禁止每次调用分配新数组**。
推荐预构建按朝向索引的偏移查找表（索引 = `Direction.ordinal()`），运行时 O(1) 读取；
无偏移场景直接返回共享常量（接口默认实现已返回 `Offset.ZERO_OFFSET`）。

**典型实现**（与 Directional 组合，基于 `StreetBlock.buildFacingOffsetTable`）：
```java
// 偏移量 zOffset 作用于模型自身坐标系的 Z 轴后方，随 FACING 旋转到对应世界轴向
private static final float[][] FACING_OFFSETS = buildFacingOffsetTable(-0.09375f);

@Override
public float[] getOffset(BlockState state) {
    return FACING_OFFSETS[state.get(FACING).ordinal()];
}
```

> 街道设施基类 `block/street/StreetBlock.java` 提供 `buildFacingOffsetTable(float)` 静态工具与
> `ZERO_OFFSET` 共享常量，子类在静态初始化时一次性构建查找表，运行时零分配。

---

### 3.4 Layered（可声明渲染层）

| 项目 | 说明 |
|------|------|
| **用途** | 声明方块所需的 Minecraft 渲染层类型 |
| **依赖** | 无 |
| **客户端消费方** | `ChineseCoreBuildingClient.registerRenderLayers()` 自动扫描注册 |

**RenderLayerType 枚举**：

| 枚举值 | 对应 Minecraft RenderLayer | 适用场景 |
|--------|----------------------------|----------|
| `SOLID` | `RenderLayer.getSolid()` | 不透明方块（默认） |
| `CUTOUT` | `RenderLayer.getCutout()` | 带透明贴图的方块（路标、栅栏、树叶） |
| `TRANSLUCENT` | `RenderLayer.getTranslucent()` | 玻璃、冰、粘液块 |

---

### 3.5 SignTextProvider（文字层能力）

| 项目 | 说明 |
|------|------|
| **用途** | 声明方块需要在渲染时叠加可自定义文字层（独立于方块模型） |
| **依赖** | 必须同时实现 `BlockEntityProvider`（因为文字数据存于 BlockEntity） |
| **阶段标识** | 继承 `ModelBakeDecorator`（模型烘焙修饰阶段） |
| **客户端消费方** | `TextBakedModel`（模型烘焙阶段） + `TextBlockRenderer`（BlockEntityRenderer，每帧渲染） |
| **公共性** | 本接口是公共文字功能基础设施的核心，任何需要文字渲染功能的方块都应实现此接口 |

**核心方法**：

| 方法 | 类型 | 说明 |
|------|------|------|
| `getBlockEntityType()` | abstract | 返回此类方块专属的 `BlockEntityType<? extends TextBlockEntity>` |
| `getTextEntity(World, BlockPos)` | default | 类型安全地获取 TextBlockEntity（自动校验类型） |
| `getTextLines(World, BlockPos)` | default | 获取不可变文字行列表；不存在返回 `List.of()` |
| `getTextLineCount(World, BlockPos)` | default | 获取文字行数量；不存在返回 0 |

**与其他接口的关系**：

```mermaid
flowchart TD
    ST[SignTextProvider\nModelBakeDecorator 阶段] -->|追加顶点| TBM[TextBakedModel]
    TBM -->|装饰阶段| ROT[Rotatable / Directional]
    ROT -->|变换阶段| OFF[Offset / RotationBakedModel]
    OFF --> OUTPUT[最终模型输出]

    ST2[SignTextProvider] -->|BlockEntityRenderer| TBR[TextBlockRenderer]
    TBR -->|装饰器链| URP[UnifiedRenderPipelineRegistry]
    URP -->|Offset→Rotation→Text| RENDER[每帧渲染]
```

**文字绘制细节（TextDecorator）**：

| 项目 | 当前取值 | 说明 |
|------|----------|------|
| `shadow` 参数 | `false` | 关闭文字投影。路标文字是贴在板面上的"印刷字"，投影会在浅色板面上形成深色描边，既降低可读性又不符合真实路牌观感 |
| `TextLayerType` | `NORMAL` | 常规文字层，参与深度测试 |
| 发光分支 | `drawWithOutline` | 该方法无 shadow 参数，绘制的是四周描边色 + 中心填充色，用于保证任意背景下的可辨认性；同时强制亮度 `0xFFFF` 实现自发光 |
| 朝向修正 | `rotateY(PI)` | 修正 TextRenderer 默认朝向（-Z 面向方块内部），使文字面向外部玩家。复用静态常量 `FACE_OUTSIDE_ROTATION`，消除每行每帧 `new Quaternionf()` |

**渲染热路径缓存（2026-12-08，像素级输出不变）**：

| 缓存 | 键 → 值 | 说明 |
|------|---------|------|
| `TextBlockRenderer.chainCache` | `BlockState → 装饰器链` | `ConcurrentHashMap.computeIfAbsent` 按方块状态缓存 `createBlockEntityChain()` 组装结果，免每帧每方块重建 ArrayList/排序/lambda；渲染入口改用 `getLineCount()` 判空，链尾基础函数固定为 `renderTextFromContext` 方法引用，消除重复 `getLines()` |
| `TextDecorator.defaultFontResultCache` | `Text → 套字体 Text` | 同步 LRU（上限 128），缓存 `applyDefaultFont` 结果，免每帧每行 `Text.copy()` + `setStyle()` 分配 |
| `TextDecorator.glowLayoutCache` | `Text → OrderedText` | 同步 LRU（上限 128），缓存发光行 `wrapLines(Integer.MAX_VALUE)` 排版结果，免每帧每行完整排版 |

> **注意**：这些缓存只消除每帧重复的分配与计算，顶点生成、矩阵变换、字体参数均未改动，
> 渲染输出像素级等价于改造前；缓存键均为不可变对象（BlockState / Text 内容），内容变更自然生成新键。

> **注意**：关闭阴影后，若文字颜色与板面颜色对比度不足（例如白字白板）会难以辨认。当前默认色为黑色 `0x000000`，对比充足。

---

### 3.6 Interactive（方块交互能力）

| 项目 | 说明 |
|------|------|
| **用途** | 声明方块拥有右键交互能力，包括服务端处理器和默认行为阻断 |
| **依赖** | 无（可独立使用） |
| **消费方** | `CustomBlock.onUse()`（服务端分发） |

**核心方法**：

| 方法 | 返回值 | 说明 |
|------|--------|------|
| `getInteraction()` | `BlockInteraction` | 服务端交互处理器，默认 null（无服务端逻辑） |
| `blocksDefaultInteraction()` | `boolean` | 是否阻断原版右键默认行为（放置、容器等），默认 true |

**CustomBlock.onUse 两级决策链**：

```mermaid
flowchart TD
    ONUSE["CustomBlock.onUse()"] --> CHK1{"instanceof Interactive\n&& getInteraction() != null?"}
    CHK1 -->|是| HANDLER["handler.interact(...)\n完全交给 handler 处理"]
    CHK1 -->|否| CHK2{"blocksDefaultInteraction()?"}
    CHK2 -->|是| CONSUME["返回 CONSUME\n阻断原版放置"]
    CHK2 -->|否| SUPER["super.onUse()\n走原版逻辑"]
```

---

### 3.6.1 GuiInteractive（客户端 GUI 交互）

| 项目 | 说明 |
|------|------|
| **用途** | 继承 `Interactive`，特化客户端右键打开 GUI 的逻辑 |
| **继承** | `extends Interactive` |
| **依赖** | 无（可独立使用） |
| **消费方** | `GuiScreenRegistry`（客户端 Screen 工厂注册表） |

**核心方法**：

| 方法 | 返回值 | 说明 |
|------|--------|------|
| `getGuiType()` | `String` | GUI 类型标识符，默认 `"multi_line"` |
| `getGuiTitle(BlockPos)` | `Text` | 窗口标题，返回 null 时使用 Screen 默认标题 |
| `canOpenGui(PlayerEntity, BlockPos)` | `boolean` | 打开 GUI 前的前置条件检查，默认 true |
| `onGuiOpened(PlayerEntity, BlockPos)` | `void` | GUI 打开后的回调逻辑（音效、粒子等），默认无操作 |
| `shouldOpenGui()` | `boolean` | 始终返回 true（标记需要打开 GUI） |

**GUI 类型常量**：

| 常量 | 值 | 对应 Screen | 说明 |
|------|------|------------|------|
| `GUI_TYPE_MULTI_LINE` | `"multi_line"` | `TextBlockScreen` | 多行文字编辑器 |
| `GUI_TYPE_SINGLE_LINE` | `"single_line"` | `SingleLineScreen` | 单行编辑器（含 XYZ 位置框）。`SingleLineRoadSignBlock` 使用此类型，允许玩家微调文字位置 |
| `GUI_TYPE_SIMPLE` | `"simple"` | `SimpleTextScreen` | 简化编辑器（无 XYZ 位置框），位置由方块自行播种 |

**客户端处理流程**：

```mermaid
sequenceDiagram
    participant Player as 玩家
    participant UBC as UseBlockCallback
    participant GI as GuiInteractive
    participant GSR as GuiScreenRegistry
    participant Screen as Screen

    Player->>UBC: 右键方块
    UBC->>GI: instanceof GuiInteractive?
    alt 未实现 GuiInteractive
        UBC-->>Player: 走默认逻辑
    end
    GI->>UBC: shouldOpenGui() = true
    UBC->>GI: canOpenGui(player, pos)
    alt 条件不满足
        GI-->>UBC: false → 阻断
    end
    GI->>UBC: true
    UBC->>GI: getGuiType() + getGuiTitle(pos)
    UBC->>GSR: createScreen(type, pos, title)
    GSR->>Screen: new Screen(pos, title)
    GSR-->>UBC: screen 实例
    UBC->>Player: setScreen(screen)
    UBC->>GI: onGuiOpened(player, pos)
```

---

### 3.7 BlockInteraction（服务端交互处理器）

| 项目 | 说明 |
|------|------|
| **用途** | 封装完整的右键处理逻辑，由 `Interactive.getInteraction()` 返回 |
| **类型** | `@FunctionalInterface` |

**核心方法**：`ActionResult interact(BlockState, World, BlockPos, PlayerEntity, Hand, BlockHitResult)`

---

### 3.8 OffsetFunction（偏移计算函数式接口）

| 项目 | 说明 |
|------|------|
| **用途** | 向方块构造函数传递偏移配置（函数式替代子类） |
| **类型** | `@FunctionalInterface` |
| **与 Offset 的区别** | `Offset` 是方块的**实例方法**（运行时根据 BlockState 动态计算）；`OffsetFunction` 是**构造时的静态配置** |

---

### 3.9 PlacementBehavior（放置行为挂钩）

| 项目 | 说明 |
|------|------|
| **用途** | 定义方块放置时的状态后处理契约，无需子类重复覆盖 `getPlacementState` |
| **位置** | `util` 包 —— 纯工具接口，不涉及方块模型渲染能力 |
| **继承关系** | `Rotatable extends PlacementBehavior` → `Directional extends Rotatable` |
| **消费方** | `CustomBlock.getPlacementState()` 通过 `instanceof` 分派调用 |

**分派流程**：

```mermaid
flowchart TD
    CB["CustomBlock.getPlacementState(ctx)"] --> BASE["super.getPlacementState(ctx)\n= Block.getDefaultState()"]
    BASE --> CHK{"this instanceof\nPlacementBehavior?"}
    CHK -->|是| ONPLACE["behavior.onPlace(state, ctx)"]
    ONPLACE --> ROT{"Rotatable?"}
    ROT -->|是| ROT_STATE["state.with(ROTATION, ...)"]
    ONPLACE --> DIR{"Directional?"}
    DIR -->|是| DIR_STATE["state.with(FACING, ...)"]
    CHK -->|否| RETURN["返回 state"]
```

---
### 3.10 LineConnectable（轴向左右连接能力）

| 项目 | 说明 |
|------|------|
| **用途** | 轴向连接能力：以玩家视角为准，将连接方向定义为**左右两侧**，用于长椅、公交站柱等单轴延伸型方块 |
| **位置** | `model` 包 |
| **继承关系** | `LineConnectable extends Directional`，天然具备 4 方向朝向能力 |
| **消费方** | `AbstractLineConnectingBlock`（服务端连接状态计算）+ blockstate multipart 变体模型（加载期模型选择） |
| **典型实现** | 长椅系列 `BenchBlock` / `Bench02Block` / `Bench03Block`、公交站柱 `BusStopPoleBlock` |

**方向映射约定**（以玩家视角为准）：

| 目标 | 映射 |
|------|------|
| 左侧连接方向 | `leftDirection(facing) = facing.rotateYCounterclockwise()` |
| 右侧连接方向 | `rightDirection(facing) = facing.rotateYClockwise()` |

> 与栅栏式四向连接（`Connectable`）的区别：`LineConnectable` 只看**左右两侧**，
> 连接状态以 `left` / `right` 两个布尔状态字段表达，对象是**单轴延伸**的模型。

**实现方需定义**：

```java
Direction getLeftDirection();   // 左侧连接方向
Direction getRightDirection();  // 右侧连接方向
```

**blockstate 映射约定**（重要）：

```json
{ "left": true,  "right": false } → 渲染模型 "xxx-right"
{ "left": false, "right": true } → 渲染模型 "xxx-left"
```

> 约定：`left=true` 实际渲染的是「只保留东侧（+X）扶手」的 `-right` 模型，
> `right=true` 实际渲染的是「只保留西侧（-X）扶手」的 `-left` 模型。
> 这是因为模型文件本身默认朝向 NORTH 时左右与 X 轴正负相关，而 blockstate 中的
> `left`/`right` 是**以玩家朝向为基准的语义坐标**，二者在渲染期经 multipart 选择时交换。

---

### 3.11 Connectable（四方向栅栏连接能力）

| 项目 | 说明 |
|------|------|
| **用途** | 四方向动态连接能力：N/S/E/W 四个水平方向均可能连接，用于栅栏、栏杆、管道类方块 |
| **位置** | `util` 包 |
| **继承关系** | `Connectable extends PlacementBehavior` |
| **消费方** | `AbstractConnectingBlock`（服务端连接状态计算）+ blockstate multipart 变体模型 |
| **典型实现** | 栅栏系列方块 |

**核心方法**：

```java
BlockState updateConnection(BlockState state, WorldAccess world, BlockPos pos);
```

**连接判定规则**：对 N/S/E/W 四个方向，若目标方块与自身类别兼容（如同属一个连接类别），
则对应方向布尔字段置 `true`，否则为 `false`。

> 与 `LineConnectable` 的分工：`Connectable` 处理**四面均可连接**的网格状延伸；
> `LineConnectable` 处理**只认左右两侧**的单轴延伸。二者互不替代。

---

### 3.12 Axial（轴线约束辅助接口）

| 项目 | 说明 |
|------|------|
| **用途** | 指定方块的摆放轴线（X/Y/Z），用于 `initAxis` 初始化轴线状态 |
| **位置** | `model` 包 |
| **继承关系** | `Axial extends Rotatable` |
| **消费方** | `Rotatable.getRotationState()` 计算旋转时按其轴线降维 |

**设计意图**：旋转能力默认绕三轴计算，但多数世界装饰只允许绕 Y 轴旋转。`Axial`
将该自由度显式化，让 `initAxis` 先确定轴线再计算旋转，避免需要多处校验轴合法性的样板代码。

---

## 4. 模型烘焙管线架构

### 4.1 阶段标识接口

| 阶段标识 | 职责 | 属于此阶段的能力接口 |
|----------|------|---------------------|
| `ModelBakeDecorator` | 烘焙链触发标记：方块实现此接口后进入 `ModelBakePluginRegistry.bakeChain()` 插件链 | `SignTextProvider` / `SubModelProvider` / `StatefulTextureProvider` / `LightEmissive` / `AnimatableModel` / `MultiBlockCoordinator` / `DynamicModelDecorator` |
| `ModelWorldTransformer` | 对**所有已有顶点**做世界坐标变换（旋转、偏移） | `Rotatable` / `Directional` / `Offset` |

### 4.2 烘焙插件链结构（按优先级排序）

```mermaid
flowchart LR
    CHAIN["ModelBakePluginRegistry.bakeChain()\n触发条件: block instanceof ModelBakeDecorator"] --> S1["SubModelComposerPlugin\n-1000"]
    S1 --> S2["DynamicTexturePlugin\n-900"]
    S2 --> S3["AnimationControllerPlugin\n-500"]
    S3 --> S4["EmissivePlugin\n-400"]
    S4 --> S5["MultiBlockCoordinatorPlugin\n+100"]
    S5 --> SPEC["BakedModelSpec\n（静态字段 / deferred* 延迟 handler）"]
```

每个插件对实现对应能力接口的方块生效，执行 `bake(BakeContext)` 修改 `BakedModelSpec`。
静态（未实现 `DynamicModelDecorator`）路径在烘焙期用 `defaultState` 立即求值；
动态（实现 `DynamicModelDecorator`）路径仅存储 handler 引用，渲染期按实际 BlockState 重算。

### 4.3 后处理包装结构（从内向外）

```mermaid
flowchart LR
    ORIGIN["原始模型"] --> SUB["SubModelBakedModel\n烘焙链结果包装（已废弃 ⚠️）"]
    SUB --> TEXT["TextBakedModel\n最内层装饰，最先 emitBlockQuads"]
    TEXT --> ROT["RotationBakedModel\nRotatable / Directional"]
    ROT --> OFF["OffsetBakedModel\n最外层变换，最后 emitBlockQuads"]
```

> ⚠️ `SubModelBakedModel` 及其配套装饰器在 Sodium + Indium 环境存在面剔除异常，
> 已标记 `@Deprecated`，仅 vanilla 环境可用（详见 §7 后的废弃说明）。

### 4.4 性能保证

- **BakedModel 是全局共享缓存的**，bake 时执行一次
- **emitBlockQuads 运行时的变换**只是在 RenderContext 上做 pushTransform → 矩阵乘法，**零额外 Draw call**
- **装饰层（文字）的顶点**与模型本体走同一个 RenderContext，同样**零额外 Draw call**
- **偏移零分配（2026-12-04）**：`getOffset` 处于渲染热路径，默认返回共享 `Offset.ZERO_OFFSET`，偏移方块预构建按朝向查找表，禁止逐查询分配 float 数组
- **朝向形状缓存（2026-12-04）**：`StreetBlock` 按 (ShapePreset, FACING) 缓存旋转后形状、`EmergencyTelephoneBoothBlock` 按 BlockState 缓存 outline/collision 形状，碰撞/选择箱查询命中缓存而非重建体素形状

### 4.5 变种批量注册与代码构造子模型（纹理变种）

**目标**：同几何、仅贴图不同的系列（长椅 bench01/02 木材 13 种 × 主/次槽位、
bench03/04 序号、公交站系列、告示板01、盲道、电线杆带底座）批量注册为**独立方块**，
且**不复制任何几何 JSON**——以「代码构造子模型 + 父继承」替代。

**命名约定**：`{基础名}{分隔符}{变种名}{形状后缀}`。
- 形状后缀见 `Shape` 枚举：`MAIN`=`""`（无后缀）、`LEFT`=`-left`、`RIGHT`=`-right`、`LONG`=`-long`，与连接型 blockstate multipart（§3.10）配对；
- 分隔符按系列声明：木材/序号/告示板01/盲道/电线杆系列为`_`，公交站系列为空串（与注册名完全一致，如 `bus_stop_roof02`、`utility_pole_ground`）。

**服务端侧：`TextureVariantRegistry`（静态工具类 + `registerAll()` 范式，仿 `BenchWoodVariant`）**
- 每个变种注册为独立方块（`ChineseCoreBuildingBlocks.registerAll()` 调用），
  复用对应基础方块类 + 静态纹理覆盖构造函数；每个变种同步注册对应 `BlockItem`。
- 各系列纹理变量常量从基础模型 JSON 逐一确认（bench03=`"0"`、bench04=`"1"`、
  公告牌=`"3"`、顶棚=`"1"`、支架=`"0"`、柱主/左/右=`"2"/"0"/"1"`、告示板01=`"2"`、
  盲道=`"3"`、电线杆=`"0"`），覆盖映射**单点定义**，方块注册与模型解析两处复用，
  保证「方块看到的贴图」与「模型渲染的贴图」同源。
- 电线杆：`utility_pole_ground` 独立变种，主纹理变量覆盖到 `utility_pole-ground.png`
  （带底座外形），与使用 `utility_pole.png` 的基础块构成两个方块变种。

**能力接口链**：`StatefulTextureProvider extends ModelBakeDecorator`（见 §4.1）→
`getTextureOverrideHandler()` 返回 `TextureOverrideHandler`；带纹理变种方块构造时用
`TextureOverrideSupport.staticHandler(overrides)` 一键补全 `#` 前缀并包装为不可变映射。

**客户端侧：`BenchVariantModelResolver`（模型加载拦截）**
- `Series` 枚举声明每条系列（基础名、分隔符、变种名清单、形状集、覆盖工厂）；
- `buildVariants()` 展开 `Series × 变种 × Shape` 生成「变体模型 ID → 父模型 + 覆盖映射」；
- 通过 Fabric `ModelResolver` 拦截变体模型 ID，返回代码构造的空 `elements`
  `JsonUnbakedModel`——parent 指针继承基础模型几何、自有 textureMap 承载覆盖，
  与 vanilla JSON parent 机制完全等价，几何零重复。

**`TextureOverrideModelLoader`（贴图覆盖静态消费端）**
- `modifyModelOnLoad` 钩子：模型 ID 经 `ModelPluginRegistry.resolveBlock()` 解析方块，
  若实现 `StatefulTextureProvider` 即把 handler 的 defaultState 覆盖映射写入
  `JsonUnbakedModel.textureMap`（Access Widener 放开字段，替代反射；
  Yarn 字段名反射在 remap 后必失败）。
- 与 `BenchVariantModelResolver` 幂等共写同一覆盖，无副作用；
  依赖 1.20.1 blocks atlas 的 directory source 自动收录 `textures/block/`，
  替换贴图无需额外注册。

**`ModelPluginRegistry.resolveBlock()`（模型 ID → 方块，样式装饰器命中关键）**
- 从右向左逐段剥离最外层分段回退匹配：`stripRightmostSegment()` 同时支持 `-`
  形状后缀与 `_` 变种分段（取最右分隔符剥除），**精确匹配优先**，已注册变种零回归。
  保证旋转/偏移等样式装饰器对任意复合变种名均可命中方块。

**数据生成：`ItemDisplayScaleProvider`（物品五档 display 统一输出）**
- 各变种物品模型由 CustomBlockModelProvider 基础生成 + 本 provider 补齐 display，
  包围盒计算对代码构造子模型按父基础模型回退：
  `resolveInheritedBaseModelPath()` 双模式逐层回退（先剥尾部数字段适配
  `bus_stop_roof02` 拼接命名，再剥 `_` 分段适配 `bench03_2` 序号命名）。
- 优雅降级：父模型也无法解析时回退标准方块基准（16 单位、中心 8,8,8），
  保证每个物品模型都具备完整五档 display，杜绝「仅 parent 无 display」残缺状态。

---

## 5. 客户端消费架构

```mermaid
flowchart TD
    CCBC["ChineseCoreBuildingClient.onInitializeClient()"]

    CCBC --> RRL["registerRenderLayers()"]
    RRL -->|"遍历 Registries.BLOCK"| SCAN1["扫描 Layered"]
    SCAN1 --> BRLM["BlockRenderLayerMap.putBlock()"]

    CCBC --> MPR["ModelPluginRegistry"]
    MPR --> REG1["DECORATOR: TextBakedModel ← SignTextProvider"]
    MPR --> REG2["TRANSFORMER: RotationBakedModel ← Rotatable"]
    MPR --> REG3["TRANSFORMER: OffsetBakedModel ← Offset"]
    MPR --> REGALL["registerAll() 先装饰后变换"]

    CCBC --> URP["UnifiedRenderPipelineRegistry.initialize()"]
    URP --> UREG1["注册 RotationDecorator"]
    URP --> UREG2["注册 OffsetDecorator"]

    CCBC --> INIT["Renderers.initRenderers()"]
    INIT --> REGDIR["BlockEntityRendererRegistry.register('text', TextBlockRenderer::new)"]

    CCBC --> BERF["registerBlockEntityRenderers()"]
    BERF -->|"遍历 SignTextProvider"| BREG["注册 BlockEntityRenderer"]

    CCBC --> GSR["GuiScreenRegistry"]
    GSR --> G_MULTI["register('multi_line', TextBlockScreen::new)"]
    GSR --> G_SINGLE["register('single_line', SingleLineScreen::new)"]
    GSR --> G_SIMPLE["register('simple', SimpleTextScreen::new)"]

    CCBC --> UBC["UseBlockCallback.EVENT.register()"]
```

### 渲染管线对比

| 阶段 | 消费方 | 时机 | 处理内容 |
|------|--------|------|----------|
| **模型烘焙（装饰）** | TextBakedModel | 资源加载 | 读取 BlockEntity 数据 → 追加文字层顶点 |
| **模型烘焙（变换）** | RotationBakedModel / OffsetBakedModel | 资源加载 | 读取 BlockState 属性 → 变换所有顶点 |
| **装饰器管线** | UnifiedRenderPipelineRegistry | 每帧渲染 | 装饰器链统一处理旋转/偏移/文字/子模型（子模型已废弃，见下注） |
| **BlockEntity 渲染** | TextBlockRenderer | 每帧渲染 | 使用完整装饰器链：Offset→Rotation→Text |
| **渲染层绑定** | BlockRenderLayerMap | 初始化一次 | Layered.getRenderLayerType() → RenderLayer 映射 |

> **关键一致性保证**：TextBlockRenderer 通过 `UnifiedRenderPipelineRegistry.createBlockEntityChain()` 获取完整装饰器链（Offset→Rotation→Text），与 BakedModel 管线使用相同的变换逻辑，保证方块模型和文字层严格对齐。
> 链组装结果按 BlockState 缓存于 `chainCache`（`ConcurrentHashMap.computeIfAbsent`），同状态方块跨帧复用，渲染输出与每次重建等价。

> **⚠️ 子模型功能已废弃（2026-11-08）**：SubModelBakedModel、SubModelDecorator 及其基类
> SubModelRendererBase 已标记 `@Deprecated`。在 Sodium + Indium 环境下存在面剔除异常
> （特定朝向下子模型面片消失、站在方块顶部时仅渲染单面），仅 vanilla 环境可用。
> 详见 [RENDERING_PIPELINE_PROPOSAL.md §7.5](./RENDERING_PIPELINE_PROPOSAL.md#75-子模型渲染重构)。

#### 两条管线的包装方向差异（重要）

两条管线的装饰器**排序规则相同**（按优先级升序，数值小的靠近内层），但**链的包装方向相反**：

| 管线 | 链构建方法 | 包装方向 | 依据 |
|------|-----------|----------|------|
| BakedModel（模型本体） | `BakedModelDecorator.createChain` | **降序**包装 | Fabric 的 `RenderContext.pushTransform` 是"后 push 先应用" |
| BlockEntityRenderer（文字层） | `BlockEntityDecorator.createChain` | **升序**包装 | `MatrixStack` 右乘，矩阵顺序直接对应顶点变换顺序 |

**为何必须相反**：两种机制应用变换的先后与"push 顺序"的对应关系正好颠倒。

- BakedModel 管线：`pushTransform` 后进先出，降序包装才能让 `Offset` 最后 push、最先应用 → 得到 `Offset(Rotation(v))`
- BER 管线：`MatrixStack` 右乘，升序包装（先遍历低优先级）使 `Offset` 处于外层 → 得到 `T(offset) * R(angle)`

两条管线虽包装方向不同，**最终数学顺序完全一致**：先旋转模型/文字，再沿世界方向平移偏移量。若 BER 管线误用降序包装，偏移向量会被旋转扭曲（例如 EAST 朝向的 1.5 方块偏移会被转到北侧），导致文字与模型分离。

---

## 6. 数据流与网络通信

### 6.1 文字数据流

```mermaid
sequenceDiagram
    participant GUI as 客户端 GUI<br/>TextBlockScreen / SingleLineScreen / SimpleTextScreen
    participant Service as SignBlockClientService
    participant Net as ClientPlayNetworking
    participant Server as 服务端 TextBlockService
    participant Entity as TextBlockEntity
    participant World as World

    GUI->>GUI: 编辑 editingLines（副本列表）
    GUI->>GUI: 点击"保存"
    GUI->>Service: saveLines(pos, lines)
    Service->>Service: TextBlockPayload.encode(buf, pos, lines)
    Service->>Net: send(ID, buf)
    Net-->>Server: 接收数据包
    Server->>Server: TextBlockPayload.decode(buf)
    Server->>Entity: setLines(lines)
    Entity->>Entity: markDirty() → 持久化到磁盘
    Entity->>World: syncToClient() → 广播更新包
```

### 6.2 核心数据结构

**TextLine（文字行记录）**：

| 字段 | 类型 | 说明 |
|------|------|------|
| `text` | `Text` | 文字内容（支持 JSON 富文本） |
| `position` | `Vec3d` | 方块空间相对偏移（`TextLine.DEFAULT_POSITION` = 0.5, 0.6, 1.01 = +Z 面外侧，避免 Z-fighting）。注意：方块可通过 `createBlockEntity` 播种自己的初始位置，例如 `SingleLineRoadSignBlock` 播种 (0.5, 0.6, 0.9) 以贴合路标板面 |
| `color` | `int` | 文字颜色 0xAARRGGBB |
| `scale` | `float` | 缩放因子（默认 1.0） |
| `glowing` | `boolean` | 是否发光 |

**TextBlockEntity（文字方块 BlockEntity）**：
- 继承 `CustomBlockEntity`（统一基类）
- 存储 `List<TextLine>`，支持增删改查
- 自动 `markModified()` → 持久化 + 客户端同步

---

## 7. BlockEntity 统一基类

### 7.1 CustomBlockEntity

```mermaid
%%{init: {'classDiagram': {'curve': 'linear'}}}%%
classDiagram
    class BlockEntity {
        <<Minecraft>>
    }
    class CustomBlockEntity {
        +markModified()
        +syncToClient()
        +toInitialChunkDataNbt()
        +toUpdatePacket()
    }
    class TextBlockEntity {
        +List~TextLine~ lines
        +getLines()
        +setLines()
    }

    BlockEntity <|-- CustomBlockEntity
    CustomBlockEntity <|-- TextBlockEntity
```

**核心方法**：

| 方法 | 说明 |
|------|------|
| `markModified()` | 标记数据已修改并同步到客户端（markDirty + syncToClient） |
| `syncToClient()` | 向客户端推送当前状态更新（仅服务端有效） |
| `toInitialChunkDataNbt()` | 构造初始区块数据 NBT（追加 writeNbt 自定义字段） |
| `toUpdatePacket()` | 生成客户端同步用的更新数据包 |

---

## 8. GUI 继承层次

```mermaid
%%{init: {'classDiagram': {'curve': 'linear'}}}%%
classDiagram
    class Screen {
        <<Minecraft>>
    }
    class AbstractTextScreen {
        <<abstract>>
        #BlockPos blockPos
        #List~TextLine~ editingLines
        #TextFieldWidget textField, posXField, posYField, posZField
        #TextFieldWidget colorField, scaleField
        #ButtonWidget glowBtn, saveBtn, cancelBtn
        +refreshEditFields(int)
        +saveEditToIndex(int)
        +save()
        +drawColorPreview(DrawContext, int)
    }
    class BaseSingleLineTextScreen {
        <<abstract>>
        +showPositionFields()* boolean
        +getEditorTitle()* String
        +init()
        +render(DrawContext, int, int, float)
        +createPositionFields(int, int)
        -loadLines(BlockPos) List~TextLine~
    }
    class TextBlockScreen {
        多行编辑器
        +selectedIndex
        +listScroll
        +renderListRows(DrawContext)
        +drawScrollbar(DrawContext)
    }
    class SingleLineScreen {
        单行编辑器（含 XYZ 位置）
        showPositionFields() = true
        使用方: SingleLineRoadSignBlock
    }
    class SimpleTextScreen {
        简化编辑器（无 XYZ 位置）
        showPositionFields() = false
        +getDefaultPosition() Vec3d
        使用方: simple_text_sign
    }

    Screen <|-- AbstractTextScreen
    AbstractTextScreen <|-- TextBlockScreen
    AbstractTextScreen <|-- BaseSingleLineTextScreen
    BaseSingleLineTextScreen <|-- SingleLineScreen
    BaseSingleLineTextScreen <|-- SimpleTextScreen
```

---

## 9. 实现规范 Checklist

实现一个带文字层的方块需满足：

- [ ] Block 类 `implements Directional, Offset, Layered, BlockEntityProvider, SignTextProvider, GuiInteractive`
- [ ] 构造函数：`setDefaultState(initDirection(getDefaultState()))`
- [ ] `appendProperties`：显式调用 `Directional.super.appendProperties(builder)`
- [ ] `getRenderLayerType()` 返回 CUTOUT（文字方块通常有透明区域）
- [ ] `getOffset(BlockState)` 根据 FACING 返回正确的偏移（用预构建查找表或常量，禁止 new float[]）
- [ ] `createBlockEntity(pos, state)` 返回正确类型的 TextBlockEntity 子类
- [ ] `getBlockEntityType()` 返回注册的 BlockEntityType
- [ ] **注册时 BlockEntityType 的 factory 必须与构造函数签名匹配（三元 `(type, pos, state)`）**
- [ ] **方块必须列入 `FabricBlockEntityTypeBuilder.create(...)` 的方块参数列表**——否则 `World.addBlockEntity` 校验 `type.supports(state)` 失败，方块实体会被静默丢弃（方块能放置、无文字、GUI 打开为空，且无任何报错日志）
- [ ] `blocksDefaultInteraction()` 返回 true（阻断原版放置逻辑）
- [ ] （可选）覆盖 `canOpenGui(player, pos)` 添加权限/距离检查
- [ ] （可选）覆盖 `onGuiOpened(player, pos)` 添加音效/粒子回调
- [ ] （可选）覆盖 `createBlockEntity` 播种初始文字行，让 GUI 与渲染器使用方块自定义的默认位置（如 `SingleLineRoadSignBlock` 的 (0.5, 0.6, 0.9)）

---

## 10. 渲染器注册机制

> **历史问题**：原设计通过 `Renderers.Registry` 枚举 + 类字面量 `TextBlockRenderer.class` 触发静态块，
> 但 JVM 类字面量不触发类初始化（JLS §12.4.1），导致 `BlockEntityRendererRegistry` 工厂从未注册，
> 所有文字方块均无 BlockEntityRenderer。

当前实现：`Renderers.initRenderers()` 直接调用 `BlockEntityRendererRegistry.register("text", TextBlockRenderer::new)`，
确保工厂在 `registerBlockEntityRenderers()` 之前注册完毕。

```mermaid
sequenceDiagram
    participant Init as ChineseCoreBuildingClient
    participant RR as Renderers.initRenderers()
    participant Reg as BlockEntityRendererRegistry
    participant BER as registerBlockEntityRenderers()

    Init->>RR: initRenderers()
    RR->>Reg: register("text", TextBlockRenderer::new)
    Note over Reg: 工厂已注册 ✅
    Init->>BER: registerBlockEntityRenderers()
    BER->>Reg: factories.get("text")
    Reg-->>BER: TextBlockRenderer::new ✅
    BER->>BER: 遍历 SignTextProvider 方块
    BER->>BER: 每个方块注册 BlockEntityRenderer
```

---

## 11. 扩展新能力（开闭原则实践）

想给方块加一种新的渲染能力？

**三步**，不改一行既有代码：

```java
// 1. 新建接口
interface Glowable extends ModelWorldTransformer {
    default boolean shouldGlow(BlockState state) { return false; }
}

// 2. 新建消费方
class GlowBakedModel extends ForwardingBakedModel { ... }

// 3. 在 ChineseCoreBuildingClient.onInitializeClient() 中注册
ModelPluginRegistry.register(
    Phase.TRANSFORMER,
    block -> block instanceof Glowable,
    GlowBakedModel::new
);
```

方块类想获得发光能力？`implements Glowable` 就行。客户端自动扫描。

---

## 12. 常见问题

### Q: 为什么文字渲染在两个地方都有？

- **TextBakedModel**（模型烘焙阶段）：当前版本仅代理原始模型，为未来升级预留
- **TextBlockRenderer**（BlockEntityRenderer）：当前实际渲染文字的地方，每帧调用

两者使用完全一致的装饰器链（Offset→Rotation→Text），保证文字与模型同步。

### Q: 如何添加新的交互逻辑？

实现 `Interactive` 接口的 `getInteraction()` 方法，返回一个 `BlockInteraction` 函数式接口实例即可。

### Q: Renderers 为什么不再使用 Registry 枚举？

枚举 + 类字面量模式在 JVM 中不触发类初始化，导致静态块不执行。改用直接注册方式更简单可靠。