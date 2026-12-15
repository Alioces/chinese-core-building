# Block Properties API Wiki

> 方块能力接口体系 —— 以接口声明能力，客户端自动消费，遵循开闭原则（OCP）。

---

<!-- 文档元信息（论文式标准头） -->
| 项目 | 内容 |
|------|------|
| **文档名称** | 方块能力接口 API 文档 |
| **编写时间** | 2026-10-29 |
| **最近修订** | 2026-12-15 |
| **作者** | Alioces &lt;1832321966@qq.com&gt; |
| **审核人** | Alioces |
| **文档状态** | 已审核，接口层次与当前代码一致；§2/§3 已补充碰撞箱/选择箱形状能力接口（`ShapeProvider`、`ShapeDetail`）、统一接线基类 `ModelShapeStreetBlock` 与 `ShapeResolver` 变种模型回退；§3.3 Offset 保持纯状态偏移（邻居依赖偏移由方块状态自计算）、§3.14 消防栓族判定收敛于 `FireHydrantBlock`（原 `FireHydrantType` 接口已移除）；§3.13.4 已同步 `Monitor01Block` 右键交互（实现 `Interactive`，`HEAD` 枚举属性 + `getInteraction()` 右键循环切换头朝向，`Monitor01Head.next()` 固定序递进，状态仅在服务端写入）；§3.10/§3.13.6/§2 已同步 `BusStopPoleBlock` 空手右键交互（不再自动连接，继承 `StreetBlock` + 实现 `Interactive`，按玩家方位写入 `LEFT`/`RIGHT`，同侧再击收回；仅复用 `LineConnectable.LEFT`/`RIGHT` 常量与 blockstate 映射）；§6.2 已同步 `BusStopSignBlock` 默认文字行播种位置（z 限定 0.3，x/y 不做限定）

**修订记录**

| 版本 | 日期 | 修订人 | 摘要 |
|:----:|------|--------|------|
| v1.13 | 2026-12-15 | Alioces | `BusStopSignBlock` 默认文字行位置调整：`DEFAULT_TEXT_Z` 由 1.01 改为 0.3（z 限定，贴合站牌板面），x/y 不做限定（`DEFAULT_TEXT_X` 0.5 / `DEFAULT_TEXT_Y` 0.7 起按 `LINE_SPACING` 逐行叠放）；位置经 `getDefaultLinePosition` 三端同源（方块播种 / GUI 新增行 / GUI 补空行）；§6.2 position 字段说明同步 |
| v1.12 | 2026-12-15 | Alioces | `BusStopPoleBlock` 停止自动邻居连接改为空手右键交互：不再继承 `AbstractLineConnectingBlock` / 实现 `LineConnectable`，改继承 `StreetBlock` + 实现 `Interactive`（`getInteraction()` 按玩家相对方块的水平方位点积写入 `LEFT`/`RIGHT`，同侧再击收回，手持物品返回 `PASS`）；仅复用 `LineConnectable.LEFT`/`RIGHT` 属性常量与 blockstate left/right 映射约定（`left=true→-right`、`right=true→-left`）；§2 典型组合表、§3.10、§3.13.6 末同步 |
| v1.0 | 2026-10-29 | Alioces | 初始编写 |
| v1.1 | 2026-12-02 | Alioces | 补全接口层次图（烘焙链/连接/轴向接口）；新增 §4 模型烘焙链能力接口汇总 |
| v1.2 | 2026-12-03 | Alioces | 同步长椅系列纹理变量约定（bench01 left/right 端头共享独立端头贴图、long 复用主系列贴图）；补充 `StatefulTextureProvider` 覆盖映射与物品模型统一数据生成状态 |
| v1.3 | 2026-12-04 | Alioces | §3.3 Offset 同步零分配优化：`getOffset` 返回类型修正为 `float[]`、明确禁逐查询分配数组、推荐预构建朝向查找表（`StreetBlock.buildFacingOffsetTable`）与共享 `ZERO_OFFSET` 常量范式 |
| v1.4 | 2026-12-08 | Alioces | §3.5 文字渲染热路径缓存同步：`TextBlockRenderer` 装饰器链按 BlockState 缓存（`chainCache` computeIfAbsent）、`TextDecorator` 套字体/发光排版 LRU 缓存、旋转四元数静态常量 `FACE_OUTSIDE_ROTATION`，更新文字绘制细节表与关键一致性保证说明 |
| v1.5 | 2026-12-13 | Alioces | 物品模型统一数据生成状态升级：`ItemDisplayScaleProvider` 由仅补 `display.gui` 缩放扩展为按官方 block/block.json 五档基准生成完整 display（gui/ground/fixed/thirdperson/firstperson），新增 `ModelBounds` 几何中心统计与 `computeCenterFix` 中心平移修正，统一缩放 `min(1, 16/最大跨度)` 约束超界模型；路标类特化生成逻辑不变 |
| v1.6 | 2026-12-14 | Alioces | 新增 §4.5 变种批量注册与代码构造子模型（纹理变种）专项讲解：`TextureVariantRegistry`（静态工具类 + registerAll 范式，14 个独立变种方块）、`BenchVariantModelResolver`（Series/Shape 枚举 + 空 elements 父继承子模型）、`TextureOverrideModelLoader`（Access Widener 写入 textureMap）、`ModelPluginRegistry.resolveBlock`（`stripRightmostSegment` 双分隔符逐段回退）、`ItemDisplayScaleProvider`（双模式父模型回退 + 标准基准优雅降级）；命名约定、纹理变量映射、同源覆盖语义全覆盖 |
| v1.7 | 2026-12-14 | Alioces | 新增 §3.13 形状系统（碰撞/选择箱）完整章节：`ShapeProvider`/`ShapeDetail` 能力接口（§3.13.1 / §3.13.2 接口说明、层级图）与 `util/shape` 数据层（`PixelBox`/`BlockShape`/`ShapePreset`/`ShapeLod`/`ShapeResolver` + 旋转/平移链式变换）；以 `EmergencyTelephoneBoothBlock`（§3.13.3 ofModel 解析 + 显式覆盖碰撞档位 + 按 BlockState 缓存）与 `Monitor01Block`（§3.13.4 ShapePreset.HEAD 预设接入）为实例；§2 接口层次图与典型组合表同步收录形状接口 |
| v1.8 | 2026-12-14 | Alioces | §3.13 新增 §3.13.6/§3.13.7：统一接线基类 `ModelShapeStreetBlock`（继承 `StreetBlock` + `ShapeProvider`/`ShapeDetail`，内置 `MODEL_SHAPE = ofModel()`、全局 `OUTLINE/COLLISION_SHAPE_CACHE` 与 `rotateY → translate` 变换，9 个街道方块继承即一键算形，消除 8 份重复样板；另 `BusStopPoleBlock` 脱离 StreetBlock 链独立接线，复用同范式并移除 `ShapePreset.POST`）与 `ShapeResolver` 变种模型回退（`parseFallbackParent`：先按 `SHAPE_SUFFIXES` 剥 `-left/-right/-long` 形状后缀、再从长到短截前缀命中「首个存在的基础模型」，与客户端 `BenchVariantModelResolver` 父继承回退语义一致；`modelFileExists` + `knownModelIds` 缓存命中避免重复无效 IO）；§3.13.5 缓存约定表补充 `ModelShapeStreetBlock` 全局状态缓存行；§2 模型自动解析行同步补充基类指向；§4.5 变种章节补充形状回退交叉引用 |
| v1.11 | 2026-12-15 | Alioces | `Monitor01Block` 新增右键交互：实现 `Interactive` 接口（覆写 `getInteraction()` 返回 `BlockInteraction` 处理器），通过 `Monitor01Head.next()` 枚举循环切换头朝向（center→front→left→right→center），状态更新仅在服务端写入、模型变体切换由 blockstate multipart 完成；§3.13.4 实例同步 |
| v1.10 | 2026-12-15 | Alioces | 消防栓族判定收敛到方块类：按 YAGNI 反对过度架构原则删除接口 `FireHydrantType`，静态方法 `isFireHydrantBelow` 移入 `FireHydrantBlock`（判定改为 `instanceof FireHydrantBlock`，基类与全部子类如三通连接器自动命中）；`FireHydrantBlock` 移除 `implements` 并内聚判定方法，`FireHydrantBollardBlock` / `SiameseConnectionBlock` 改用 `FireHydrantBlock.isFireHydrantBelow`；§3.3 状态自计算范式与 §3.14 章节同步 |
| v1.9 | 2026-12-15 | Alioces | §3.3 Offset 明确「偏移只由方块状态决定」约束：不新增世界感知方法，需要按邻居判定的偏移由方块在放置/邻居更新阶段把判定结果写入自身状态属性（状态自计算范式）；新增 §3.14 消防类别标识接口 `FireHydrantType`（Marker + 静态 `isFireHydrantBelow` 下方消防方块判定，`FireHydrantBlock` 实现、`SiameseConnectionBlock` 继承获得标记）；`FireHydrantBollardBlock` 新增下沉属性 `SUNK`、覆写 `getPlacementState`/`getStateForNeighborUpdate` 自计算、`getOffset(BlockState)` 按状态返回整块下沉偏移（dy=-1）与 `getCollisionShape`（下沉态返回 `VoxelShapes.empty()`，顶部不保留碰撞箱） |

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

    class ShapeProvider {
        <<interface>>
        +getShape(BlockState) → BlockShape
        +ofPreset(ShapePreset) / ofModel(): 静态工厂
    }

    class ShapeDetail {
        <<interface>>
        +getCollisionLod() → ShapeLod (默认 SIMPLE)
        +getOutlineLod() → ShapeLod (默认 FULL)
    }

    Block <|-- ModelBakeDecorator
    Block <|-- ModelWorldTransformer
    Block <|-- Layered
    Block <|-- Interactive
    Block <|-- OffsetFunction
    Block <|-- PlacementBehavior
    Block <|-- ShapeProvider
    Block <|-- ShapeDetail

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
| 轴向（左右）连接方块（长椅） | `LineConnectable`（继承 `Directional`）+ `Layered`，服务端继承 `AbstractLineConnectingBlock`，blockstate 配 multipart 变体模型 |
| 空手右键伸出左右支架（公交站柱） | `Interactive`（继承 `StreetBlock` 后的 `BusStopPoleBlock`），`getInteraction()` 按玩家相对方位写入 `LEFT`/`RIGHT`（同侧再击收回），blockstate 沿用 left/right 映射配 multipart 变体模型 |
| 四方向连接方块（栅栏类） | `Connectable`（继承 `PlacementBehavior`），服务端继承 `AbstractConnectingBlock`，blockstate 配 multipart 变体模型 |
| 碰撞/选择箱按预设取形 | 实现 `ShapeProvider`（`ofPreset` 静态工厂）或直接调用 `ShapePreset` 的 `toVoxelShape()`（如 `Monitor01Block` 共用 `ShapePreset.HEAD`） |
| 碰撞/选择箱按模型自动解析 | 实现 `ShapeProvider`（`ofModel()` 静态工厂，走 `ShapeResolver` 从 blockstate/模型 JSON 聚合几何）；街道设施方块可直接继承 `ModelShapeStreetBlock` 一键接入（见 §3.13.6） |
| 碰撞/选择箱独立精度分级 | 同时实现 `ShapeProvider` + `ShapeDetail`（分别覆写 `getCollisionLod` / `getOutlineLod`，如 `EmergencyTelephoneBoothBlock` 将碰撞档位置为 `FULL` 保留中空结构） |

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
| **BlockState 属性** | 接口不新增；需要按邻居判定的偏移由实现类自加状态属性并自计算写入（如护柱的 `SUNK`），`getOffset` 仅按状态读取 |
| **客户端消费方** | `OffsetBakedModel` + `OffsetDecorator` |

**核心方法**：

| 方法 | 说明 |
|------|------|
| `getOffset(BlockState)` | 返回 `float[]{dx, dy, dz}`，单位为方块格（1.0 = 1 格）。仅接收 `BlockState` 参数，偏移只由方块状态决定，渲染热路径零世界依赖 |

**零分配约定**：`getOffset` 处于渲染热路径（每帧/每块调用），**禁止每次调用分配新数组**。
推荐预构建按朝向索引的偏移查找表（索引 = `Direction.ordinal()`），运行时 O(1) 读取；
无偏移场景直接返回共享常量（接口默认实现已返回 `Offset.ZERO_OFFSET`）。

**状态自计算范式**（需要按邻居方块动态偏移时，零分配且接口纯净）：
```java
// 消防栓护柱：下方为消防类型方块时整体下沉一格，包裹消防栓底座。
// 判定结果在放置 / 邻居更新时写入自身状态属性 SUNK，getOffset 仅做常量读取
public static final BooleanProperty SUNK = BooleanProperty.of("sunk");

@Override
public BlockState getPlacementState(ItemPlacementContext ctx) {
    return super.getPlacementState(ctx)
            .with(SUNK, FireHydrantBlock.isFireHydrantBelow(ctx.getWorld(), ctx.getBlockPos()));
}

@Override
public float[] getOffset(BlockState state) {
    return state.get(SUNK)
            ? BURY_INTO_HYDRANT_OFFSET      // {0, -1, 0}
            : Offset.ZERO_OFFSET;
}
```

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
| **用途** | 轴向连接能力：以玩家视角为准，将连接方向定义为**左右两侧**，用于长椅等单轴延伸型方块（公交站柱已改为 `Interactive` 空手右键伸出，仅复用 `LEFT`/`RIGHT` 属性常量与 blockstate 映射，见 §3.13.6 末） |
| **位置** | `model` 包 |
| **继承关系** | `LineConnectable extends Directional`，天然具备 4 方向朝向能力 |
| **消费方** | `AbstractLineConnectingBlock`（服务端连接状态计算）+ blockstate multipart 变体模型（加载期模型选择） |
| **典型实现** | 长椅系列 `BenchBlock` / `Bench02Block` / `Bench03Block`（公交站柱 `BusStopPoleBlock` 不再自动连接，改为实现 `Interactive`，仅复用 `LEFT`/`RIGHT` 常量与 blockstate 映射约定） |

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

## 3.13 形状系统（碰撞箱 / 选择箱）

> 一套独立的方块取形体系，与渲染管线解耦：**谁需要谁实现，谁实现谁接线**。
> 形状几何完全由方块自身在 `getCollisionShape` / `getOutlineShape` 中接线，
> 不参与任何自动分派或全局注册。
> 街道设施方块可继承统一接线基类 `ModelShapeStreetBlock`（§3.13.6）一键接入模型自动算形，
> 形系统对系列变种（无独立模型 JSON）通过 `ShapeResolver` 父模型回退兜底（§3.13.7）。

包含两个能力接口与一个数据层：

```mermaid
%%{init: {'classDiagram': {'curve': 'linear'}}}%%
classDiagram
    class ShapeProvider {
        <<interface>>
        +getShape(BlockState) → BlockShape
        +ofPreset(ShapePreset): 静态工厂
        +ofModel(): 静态工厂
    }

    class ShapeDetail {
        <<interface>>
        +getCollisionLod() → ShapeLod (默认 SIMPLE)
        +getOutlineLod() → ShapeLod (默认 FULL)
    }

    class BlockShape {
        +toVoxelShape() → VoxelShape
        +translate(...)/ rotateX / rotateY / rotateZ
    }

    class PixelBox {
        像素坐标系轴对齐盒
    }

    class ShapePreset {
        11 个语义预设
        +toShape() → BlockShape
        +toVoxelShape() → VoxelShape
    }

    class ShapeLod {
        FULL / SIMPLE / BASE 三档
    }

    class ShapeResolver {
        +INSTANCE: 全局单例
        +resolve(BlockState) → BlockShape
    }

    ShapeProvider --> BlockShape: 产出
    ShapeProvider ..> ShapePreset: ofPreset
    ShapeProvider ..> ShapeResolver: ofModel
    ShapeDetail ..> ShapeLod: 档位
    BlockShape o-- PixelBox: 盒集
    ShapeResolver ..> BlockShape: 解析
```

### 3.13.1 ShapeProvider（语义形状提供接口）

| 项目 | 说明 |
|------|------|
| **用途** | 声明式提供方块当前状态下的**默认姿态**几何（未应用旋转 / 平移的全频段盒集） |
| **位置** | `block/properties/shape/` 包 |
| **核心方法** | `BlockShape getShape(BlockState)`——返回全频段几何（不精度简化、不含世界变换），方块可按状态返回不同形状 |
| **静态工厂** | `ofPreset(ShapePreset)`——包装固定预设，创建时构造一次、状态查询零开销；`ofModel()`——委托 `ShapeResolver.INSTANCE::resolve` 从 blockstate/模型 JSON 中聚合与渲染一致的几何 |
| **接入方式** | 实现方自行覆写 `getCollisionShape` / `getOutlineShape`，从 `getShape(state)` 取几何后按需叠加旋转 / 偏移 / LOD 派生 |
| **消费方** | 无自动分派，由方块自身接线（接口隔离设计） |

**配套数据层（`util/shape` 包）**：`PixelBox`（像素坐标轴对齐盒）、`BlockShape`（不可变盒集容器，支持 `translate`/`rotateX/Y/Z` 链式变换与预构建 `VoxelShape` 缓存）、`ShapePreset`（11 个语义预设：`AIR`、`FULL_BLOCK`、`SLAB_BOTTOM`、`SLAB_TOP`、`TRAPDOOR_VERTICAL`、`TRAPDOOR_VERTICAL_WALL`、`TRAPDOOR_HORIZONTAL`、`HEAD`、`WALL`、`FENCE`、`POST` 等）、`ShapeLod`（精度档位）、`ShapeResolver`（模型几何自动解析单例）。

### 3.13.2 ShapeDetail（形状精度档位配置接口）

| 项目 | 说明 |
|------|------|
| **用途** | 允许方块独立声明**碰撞箱**与**选择框**各自的 LOD 档位，两者不强绑定 |
| **位置** | `block/properties/shape/` 包 |
| **默认值** | `getCollisionLod()` 默认 `SIMPLE`（减少碰撞体数量、降低物理查询开销）；`getOutlineLod()` 默认 `FULL`（保留全频段线框、框选精准） |
| **接入方式** | 仅按需覆写档位取值，LOD 派生由方块自身在形状方法中完成 |

**LOD 档位（`ShapeLod`）语义**：

| 档位 | 语义 | 用途 |
|------|------|------|
| `FULL` | 全频段盒集，逐元素与渲染模型一致 | 选择框默认档位、中空结构碰撞箱 |
| `SIMPLE` | 连通分量合并，多于 4 盒时按 Y 轴分层聚合 | 碰撞箱默认档位 |
| `BASE` | 最粗粒度整体外接盒 | 极大减碰撞体数量 |

### 3.13.3 实例：EmergencyTelephoneBoothBlock（按模型解析 + 自定义档位）

电话亭具备中空结构（玩家可站立空间），默认 `SIMPLE` 碰撞档位会把全部元素连通合并
为单个实心外接盒而抹平镂空。该项目通过 `ShapeDetail.getCollisionLod()` 显式覆盖为
`FULL`，保留门洞与内部站立空间；几何来源使用 `ShapeProvider.ofModel()` 自动从
blockstate/模型 JSON 解析，与渲染模型天然一致。最终形状按状态缓存，消除
`root.tick` 掉刻：

```java
public class EmergencyTelephoneBoothBlock extends StreetBlock
        implements ShapeProvider, ShapeDetail {

    /** 模型自动解析形状提供者：从 blockstate / 模型 JSON 解析当前状态的默认姿态几何。 */
    private static final ShapeProvider MODEL_SHAPE = ShapeProvider.ofModel();

    /** 选择框 / 碰撞箱形状缓存：以方块状态为键，缓存朝向旋转 + 抬升后的最终体素形状。 */
    private static final Map<BlockState, VoxelShape> OUTLINE_SHAPE_CACHE = new ConcurrentHashMap<>();
    private static final Map<BlockState, VoxelShape> COLLISION_SHAPE_CACHE = new ConcurrentHashMap<>();

    /** 碰撞档位：全频段。默认 SIMPLE 会连通合并为实心外接盒，抹平门洞中空。 */
    @Override
    public ShapeLod getCollisionLod() {
        return ShapeLod.FULL;
    }

    /** 默认姿态全频形状：委托模型解析器（结果按状态缓存）。 */
    @Override
    public BlockShape getShape(BlockState state) {
        return MODEL_SHAPE.getShape(state);
    }

    /** 选择框：FULL 档位线框，旋转 + 抬升后转体素，按状态缓存。 */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world,
            BlockPos pos, ShapeContext context) {
        return OUTLINE_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getOutlineLod().apply(getShape(key)), key));
    }

    /** 碰撞箱：FULL 档位碰撞（保留中空），按状态缓存。 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world,
            BlockPos pos, ShapeContext context) {
        return COLLISION_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getCollisionLod().apply(getShape(key)), key));
    }

    /** 默认姿态形状按朝向旋转并叠加 Y 轴抬升，与渲染侧 Rotation/Offset 语义一致。 */
    private VoxelShape toFacingShape(BlockShape shape, BlockState state) {
        return shape.rotateY(Math.toDegrees(getRotationAngle(state)))
                .translate(0, Y_OFFSET_PIXELS, 0)
                .toVoxelShape();
    }
}
```

### 3.13.4 实例：Monitor01Block（按预设直接取形 + 右键循环切换头朝向）

监控摄像头机身是典型的小体积悬吊形态，直接用语义预设 `HEAD`（头颅形）作为碰撞/选择箱，
不引入模型解析与 LOD 派生，是最轻量的接线方式：头颅关于 Y 轴对称，不随 `FACING` 变化，
故各朝向共用同一预设体素形状。

除形状外，`Monitor01Block` 还实现 `Interactive`（方块交互能力，见 §3.6）——通过
`getInteraction()` 返回的 `BlockInteraction` 处理器，玩家**右键点击即可循环切换头朝向**
（`center → front → left → right → center`）。头朝向由 `HEAD` 枚举属性 + `Monitor01Head` 枚举承载，
`Monitor01Head.next()` 返回枚举定义顺序上的下一个朝向并在末尾回到 `CENTER`；
状态更新仅在服务端写入，模型变体切换由 blockstate multipart 在加载期完成，
与渲染期旋转（`Directional`）互不干涉：

```java
public class Monitor01Block extends StreetBlock implements Interactive {

    public static final EnumProperty<Monitor01Head> HEAD =
            EnumProperty.of("head", Monitor01Head.class);

    public Monitor01Block(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(HEAD, Monitor01Head.CENTER));
    }

    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(HEAD);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world,
            BlockPos pos, ShapeContext context) {
        return ShapePreset.HEAD.toVoxelShape();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world,
            BlockPos pos, ShapeContext context) {
        return ShapePreset.HEAD.toVoxelShape();   // 选得到即碰得到
    }

    @Override
    public BlockInteraction getInteraction() {
        return (state, world, pos, player, hand, hit) -> {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(HEAD, state.get(HEAD).next()), Block.NOTIFY_ALL);
            }
            return ActionResult.SUCCESS;
        };
    }
}
```

### 3.13.5 形状缓存约定

| 场景 | 约定 |
|------|------|
| `ShapePreset.toShape()` / `toVoxelShape()` | 预设形状构造一次，之后零分配 |
| `ShapeProvider.ofPreset()` | 同左，状态查询零分配 |
| `ShapeResolver.resolve()` | 按 BlockState 缓存解析结果（`computeIfAbsent`），首查过后共享 |
| 方块自身 `getOutlineShape` / `getCollisionShape` | 建议按 BlockState 缓存派生结果（参考 `StreetBlock.FACING_SHAPE_CACHE` 与上述 `SHAPE_CACHE`），避免热路径每查询重建 `VoxelShape` |
| `ModelShapeStreetBlock` 统一基类 | 全局 `OUTLINE/COLLISION_SHAPE_CACHE`（`ConcurrentHashMap`）缓存全部子类的「旋转 + 偏移」最终体素形状——`BlockState` 内含方块引用，不同方块不同状态天然隔离，全局共享缓存安全，子类无需再自建缓存（见 §3.13.6） |

### 3.13.6 统一接线基类：ModelShapeStreetBlock

为消除多份重复的形状接线样板，街道设施方块新增抽象基类
[`ModelShapeStreetBlock`](block/street/ModelShapeStreetBlock.java)（继承 `StreetBlock` 并实现
`ShapeProvider` + `ShapeDetail`），子类**继承即完成全部算形接线**，无需再手写任何形状方法：

```java
public abstract class ModelShapeStreetBlock extends StreetBlock implements ShapeProvider, ShapeDetail {

    /** 模型自动解析形状提供者：从 blockstate / 模型 JSON 解析当前状态的默认姿态几何。 */
    private static final ShapeProvider MODEL_SHAPE = ShapeProvider.ofModel();

    /** 全局选择框 / 碰撞箱缓存：以方块状态为键，缓存旋转 + 偏移后的最终体素形状。 */
    private static final Map<BlockState, VoxelShape> OUTLINE_SHAPE_CACHE = new ConcurrentHashMap<>();
    private static final Map<BlockState, VoxelShape> COLLISION_SHAPE_CACHE = new ConcurrentHashMap<>();

    @Override
    public BlockShape getShape(BlockState state) { return MODEL_SHAPE.getShape(state); }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return OUTLINE_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getOutlineLod().apply(getShape(key)), key));  // 选择框 FULL
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return COLLISION_SHAPE_CACHE.computeIfAbsent(state,
                key -> toFacingShape(getCollisionLod().apply(getShape(key)), key));  // 碰撞箱默认 SIMPLE
    }

    /** 默认姿态按朝向旋转并叠加渲染偏移（getOffset 格 → 16 像素/格）后转体素，与渲染变换顺序严格一致。 */
    protected VoxelShape toFacingShape(BlockShape shape, BlockState state) {
        float[] offset = getOffset(state);
        return shape.rotateY(Math.toDegrees(getRotationAngle(state)))
                .translate(offset[0] * 16.0, offset[1] * 16.0, offset[2] * 16.0)
                .toVoxelShape();
    }
}
```

**已接入方块（9 个，覆盖用户指定的所有街道目标方块）**：
`ElectricalBoxBlock`（配电箱3）、`CurbBlock`（马路牙子）、`ParkingFeeQrCodeBlock`（停车缴费二维码牌）、
`StreetLampPoleBlock`（路灯杆）、`BusStopSignBlock`（公交站牌）、`BusStopNoticeBoardBlock` / `NoticeBoardBlock`
（告示板系列）、`BusStopRoofBlock`（顶棚）、`BusStopRoofBracketBlock`（顶棚支架系列）。
子类按需覆写 `getOffset`（如路灯杆、顶棚、支架的朝向偏移）与 `getCollisionLod()`（如中空结构保留 `FULL`）。

**未走统一接线基类的独立接线**：`BusStopPoleBlock`（公交站柱，继承 `StreetBlock` 而非
`ModelShapeStreetBlock`）单独实现 `ShapeProvider` + `ShapeDetail` 并复用同一范式
（`MODEL_SHAPE = ShapeProvider.ofModel()` + 全局 `OUTLINE/COLLISION_SHAPE_CACHE`），
`toFacingShape` 仅按朝向旋转（无偏移），并移除原 `ShapePreset.POST` 硬编码。
按其 `Interactive` 交互语义（沿用 `LEFT`/`RIGHT` 属性与 blockstate 映射），`left=true` 渲染
`-right` 模型、`right=true` 渲染 `-left` 模型，见 §3.10 末。

### 3.13.7 变种模型缺失的父模型回退（ShapeResolver）

系列变种方块（如 `bus_stop_roof02`、`notice_board_01_1`）不落盘独立模型 JSON，客户端
`BenchVariantModelResolver`（§4.5）运行时动态构造「空 `elements` + parent 指向基础模型」的继承模型。
服务端 `ShapeResolver` 解析到此类变种的 blockstate 时模型文件同样缺失，若直接返回空形状会导致
**变种无碰撞箱 / 无法选中**。`ShapeResolver` 现以与客户端一致的语义回退：先剥离几何形状后缀
（`SHAPE_SUFFIXES`：`-left` / `-right` / `-long`），再从长到短截取前缀、以「首个存在的模型文件」
作为基础模型递归解析（`parseFallbackParent`）——该前缀恰好是变种名剥除变种号后的基础名。

| 回退实现 | 说明 |
|----------|------|
| `parseFallbackParent(Identifier)` | 缺模型文件时执行：剥形状后缀 → 逐前缀探测存在的基础模型 → 递归 `parseModelFile` 继承几何；前缀过短（不足 `block/` 目录段）即放弃 |
| `modelFileExists(Identifier)` | 模型文件存在性探测，命中结果写入 `knownModelIds`（`ConcurrentHashMap.newKeySet()`），避免回退路径重复无效 IO |
| 示例解析链 | `block/bus_stop_pole01-left` 剥 `-left` 后逐前缀命中 `block/bus_stop_pole` → 父模型 `bus_stop_pole-left`；`block/notice_board_01_1` 逐前缀命中 `block/notice_board_01` |
| 与客户端一致性 | 与 `BenchVariantModelResolver` 的「父继承 + 纹理覆盖」约定同源，几何完全继承自基础模型，碰撞 / 选择与渲染逐元素一致 |

> **配套资源约定**：`src/main/generated`（`runDatagen` 输出的 blockstate）已由 `build.gradle`
> 通过 `sourceSets.main.resources.srcDirs` 显式纳入资源目录，否则 blockstate 进不了运行时 classpath，
> `ShapeResolver` 读不到 blockstate 同样会导致变种无碰撞 / 无法选择。

---

### 3.14 FireHydrantBlock 消防栓族与下沉判定

| 项目 | 说明 |
|------|------|
| **用途** | 消防设施族基类（消防栓 / 三通连接器等的公共父类），并内聚"下方是否为消防栓族方块"的判定入口，供消防栓护柱状态自计算复用 |
| **类型** | 普通方块基类（非接口），子类通过继承自动归入消防栓族 |
| **位置** | `com.chinesecorebuilding.block.street.FireHydrantBlock` |

**识别语义**：消防栓族以 `FireHydrantBlock` 为基类，玩法代码只需
`instanceof FireHydrantBlock` 即可覆盖基类与全部子类（如 `SiameseConnectionBlock`
继承后自动命中），无需依赖具体方块类。

**静态工厂方法**：

| 方法 | 说明 |
|------|------|
| `isFireHydrantBelow(BlockView, BlockPos)` | 判定指定位置的下方方块是否为消防栓族（`pos.down()` 方块 `instanceof FireHydrantBlock`，覆盖消防栓 / 三通连接器等子类）；`world` / `pos` 为 null 时防御性返回 false |

**典型消费方**（`FireHydrantBollardBlock` 消防栓护柱）：`isFireHydrantBelow` 仅在<b>放置 / 下方邻居更新</b>阶段调用，
判定结果写入自身状态属性 `SUNK`；渲染偏移与碰撞箱按状态读取，接口保持纯净、热路径零世界依赖。

```java
// 下沉状态属性：下方为消防类型方块时置 true
public static final BooleanProperty SUNK = BooleanProperty.of("sunk");

// 状态自计算：放置时按下方方块确定是否下沉
@Override
public BlockState getPlacementState(ItemPlacementContext ctx) {
    return super.getPlacementState(ctx)
            .with(SUNK, FireHydrantBlock.isFireHydrantBelow(ctx.getWorld(), ctx.getBlockPos()));
}

// 邻居更新：下方消防方块被拆走后自动恢复独立放置姿态
@Override
public BlockState getStateForNeighborUpdate(BlockState state, Direction direction,
                                            BlockState neighborState, WorldAccess world,
                                            BlockPos pos, BlockPos neighborPos) {
    if (direction == Direction.DOWN) {
        return state.with(SUNK, FireHydrantBlock.isFireHydrantBelow(world, pos));
    }
    return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
}

// 渲染偏移：下沉态 → 整块下沉一格（护柱嵌套包裹消防栓底座），零分配
@Override
public float[] getOffset(BlockState state) {
    return state.get(SUNK)
            ? BURY_INTO_HYDRANT_OFFSET   // {0, -1, 0}
            : Offset.ZERO_OFFSET;
}

// 碰撞箱：下沉态本格顶部为镂空空间，不保留碰撞箱
@Override
public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
    if (state.get(SUNK)) {
        return VoxelShapes.empty();
    }
    return super.getCollisionShape(state, world, pos, context);
}
```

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
- **服务端形状回退**：`ShapeResolver` 缺模型 JSON 时按同一命名约定回退基础模型取形
  （`parseFallbackParent`，见 §3.13.7）；两条回退链分别位于 client（装饰器）/ main（形状），互不耦合。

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
| `position` | `Vec3d` | 方块空间相对偏移（`TextLine.DEFAULT_POSITION` = 0.5, 0.6, 1.01 = +Z 面外侧，避免 Z-fighting）。注意：方块可通过 `createBlockEntity` 播种自己的初始位置，例如 `SingleLineRoadSignBlock` 播种 (0.5, 0.6, 0.9) 以贴合路标板面；`BusStopSignBlock` 播种 (0.5, 0.7, 0.3)（z 限定 0.3 贴合站牌板面，x/y 不做限定） |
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