# Chinese Core Building

> 面向中式建筑主题的装饰性方块模组（Minecraft 1.20.1 + Fabric Loader 0.16+）

---

<!-- 文档元信息（论文式标准头） -->
| 项目 | 内容 |
|------|------|
| **文档名称** | 项目索引与快速入门 |
| **编写时间** | 2026-10-29 |
| **最近修订** | 2026-12-14 |
| **作者** | Alioces &lt;1832321966@qq.com&gt; |
| **审核人** | Alioces |
| **文档状态** | 已审核，与当前代码同步 |

**修订记录**

| 版本 | 日期 | 修订人 | 摘要 |
|:----:|------|--------|------|
| v1.0 | 2026-10-29 | Alioces | 初始编写 |
| v1.1 | 2026-12-02 | Alioces | 补全连接能力接口、烘焙链能力接口清单；编译命令同步为 JDK 21 |
| v1.2 | 2026-12-03 | Alioces | 长椅系列：bench01 端头贴图约定（左右镜像共用端头贴图）；26 个木材变种物品模型统一走数据生成；编译说明同步为 JDK 21+ |
| v1.3 | 2026-12-04 | Alioces | 街道设施性能优化：`Offset.getOffset` 改为零分配常量/查找表（默认 `ZERO_OFFSET`），街区方块 `getOffset` 预构建按朝向查找表；`StreetBlock` 新增朝向形状缓存、`EmergencyTelephoneBoothBlock` 新增 outline/collision 形状缓存，消除掉刻；文档索引同步 |
| v1.4 | 2026-12-08 | Alioces | 文字渲染热路径优化（像素级不变）：`TextBlockRenderer` 装饰器链按 BlockState 缓存（`chainCache` computeIfAbsent，消除每帧链重建与重复 getLines）；`TextDecorator` 套字体 / 发光排版结果 LRU 缓存（各 128 条，消除每帧每行 `Text.copy()` 与 `wrapLines`）；旋转四元数静态常量 `FACE_OUTSIDE_ROTATION`；文档索引同步 |
| v1.5 | 2026-12-13 | Alioces | 普通方块物品模型五档统一展示：`ItemDisplayScaleProvider` 按官方 block/block.json 五档基准自适应生成 display（gui/ground/fixed/thirdperson/firstperson），统一缩放 `min(1, 16/最大跨度)` 解决大模型遮挡视野，`computeCenterFix` 中心修正消除超界模型错位；文档索引同步 |
| v1.6 | 2026-12-14 | Alioces | 新增「纹理变种批量注册（同几何·异贴图）」索引节：`TextureVariantRegistry` 批量注册独立变种方块、`BenchVariantModelResolver` 代码构造父继承子模型、`TextureOverrideModelLoader` 写入 textureMap、`resolveBlock` 双分隔符回退、`ItemDisplayScaleProvider` 双模式父模型回退与优雅降级，链接 apiWiki §4.5；文档索引同步 |

---

## 设计理念

**方块只声明能力（通过接口），客户端统一扫描接口并自动注册。**
新增方块类型不改任何客户端代码。

## 核心接口（能力声明）

### 渲染 / 放置阶段接口

| 接口 | 能力 | 消费方 |
|------|------|--------|
| `Rotatable` | 16 档任意角度旋转（22.5°/档） | `RotationBakedModel` |
| `Directional` | 4 方向水平朝向（90°/档） | `RotationBakedModel` |
| `Axial` | 旋转轴线约束（X/Y/Z，仅绕指定轴旋转） | `Rotatable.getRotationState()` |
| `Offset` | 3D 空间偏移（零分配：预构建按朝向查找表 / 共享 `ZERO_OFFSET`） | `OffsetBakedModel` + `OffsetDecorator` |
| `Layered` | 渲染层声明（CUTOUT/TRANSLUCENT） | `BlockRenderLayerMap` |
| `SignTextProvider` | 文字层渲染能力 | `TextBakedModel` + `TextBlockRenderer` |
| `GuiInteractive` | 客户端 GUI 交互 | `GuiScreenRegistry` + `UseBlockCallback` |
| `PlacementBehavior` | 放置后处理挂钩 | `CustomBlock.getPlacementState()` |

### 动态连接能力接口

| 接口 | 能力 | 消费方 |
|------|------|--------|
| `LineConnectable` | 轴向（左右）动态连接（长椅/公交站柱等） | `AbstractLineConnectingBlock` + blockstate multipart 变体模型 |
| `Connectable` | 四方向栅栏式动态连接 | `AbstractConnectingBlock` + blockstate multipart 变体模型 |

### 模型烘焙链能力接口（Block BakedModel 附加数据）

| 接口 | 能力 | 消费方（Plugin） |
|------|------|------------------|
| `StatefulTextureProvider` | 状态驱动贴图覆盖 | `DynamicTexturePlugin`（-900） |
| `SubModelProvider` | 子模型组合 | `SubModelComposerPlugin`（-1000） |
| `LightEmissive` | 状态驱动发光等级 | `EmissivePlugin`（-400） |
| `AnimatableModel` | 逐帧动画变换 | `AnimationControllerPlugin`（-500） |
| `MultiBlockCoordinator` | 多方块组合数据 | `MultiBlockCoordinatorPlugin`（100） |
| `DynamicModelDecorator` | 延迟求值标记（渲染期按实际 BlockState 重算） | `ModelPluginRegistry` 分流 |

> ⚠️ 说明：烘焙链中贴图/发光 handler 当前已存入 `BakedModelSpec` 但缺少渲染消费端
> （`DynamicTextureBakedModel` / `EmissiveBakedModel`），动态贴图与动态发光功能暂不可用，
> 详见 [RENDERING_PIPELINE_PROPOSAL.md §3.2](RENDERING_PIPELINE_PROPOSAL.md)。

## 项目结构

```
src/
├── main/java/          ← 服务端：Block、BlockEntity、接口、工具类
└── client/java/        ← 客户端：模型管线、装饰器、渲染器、GUI、数据生成
```

## 文档

| 文档 | 内容 |
|------|------|
| [apiWiki.md](apiWiki.md) | 完整 API 文档 + 接口层次图 + 使用示例 |
| [HANDOVER_PROMPT.md](HANDOVER_PROMPT.md) | 项目交接提示词（设计方向、常见陷阱） |
| [RENDERING_PIPELINE_PROPOSAL.md](RENDERING_PIPELINE_PROPOSAL.md) | 渲染管线技术方案与实施报告 |
| [CODE_PHILOSOPHY.md](CODE_PHILOSOPHY.md) | 代码编写规范（20 条实施指南） |

## 纹理变种批量注册（同几何·异贴图）

同几何、仅贴图不同的系列批量注册为**独立方块**，且不复制任何几何 JSON——
以「代码构造子模型 + 父继承」替代。全链路分服务端注册、客户端模型拦截、数据生成三步，
详见 [apiWiki.md §4.5](apiWiki.md#45-变种批量注册与代码构造子模型纹理变种)：

| 环节 | 类 / 方法 | 职责 |
|------|-----------|------|
| 服务端注册 | `TextureVariantRegistry.registerAll()` | 批量注册 14 个独立变种方块 + BlockItem（bench03/04 序号、公交站×5、告示板01×2、盲道×2、`utility_pole_ground`），复用基础方块类 + 静态纹理覆盖构造函数 |
| 纹理覆盖映射 | `TextureVariantRegistry.*Overrides()` | 纹理变量常量与基础模型 JSON 一一对应，覆盖映射单点定义供注册与模型解析同源复用，杜绝紫黑方块 |
| 客户端拦截 | `BenchVariantModelResolver` | `Series × 变种 × Shape` 枚举展开，返回空 `elements` 父继承子模型（parent 继承几何、自有 textureMap 承载覆盖） |
| 静态消费端 | `TextureOverrideModelLoader` | `modifyModelOnLoad` 把覆盖写入 `JsonUnbakedModel.textureMap`（Access Widener 替代反射） |
| 方块回退 | `ModelPluginRegistry.resolveBlock()` | `stripRightmostSegment()` 双分隔符（`-`/`_`）逐段回退，样式装饰器全命中 |
| 物品 display | `ItemDisplayScaleProvider` | 双模式父模型回退（先剥尾部数字段、再剥 `_` 分段）+ 标准方块基准优雅降级 |

## 编译

```powershell
$env:JAVA_HOME="E:\Java-jdk\21"
./gradlew build -x test
```

> Loom 1.17-SNAPSHOT 需要 **JDK 21+** 运行 Gradle（本机系统默认 Java 17 不满足，
> 实测使用 IntelliJ JBR 25 运行 Gradle/datagen 成功），但编译目标为 Java 17。