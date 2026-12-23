# HBMZZ-RBMK

HBMZZ 的独立 RBMK 附属 mod（不并入 HBMZZ 主 mod）。modid `hbmzzrbmk`，当前版本 **1.0.3**，面向 MC 1.12.2 / Forge。依赖 `required-after:hbm`（NTM 社区版），是 coremod + mod 混合体（`FMLCorePluginContainsFMLMod: true`）。

三件事：重绘棒贴图、控制棒"能拔但不抬起"、顶盖薄片加厚成完整方块。全部纯视觉，游戏逻辑零改动。

> 全套功能在 HBMZZ 主仓文档 [`docs/ADDONS.md`](https://github.com/YSB-NOYB/HBMZZ-MOD/blob/master/docs/ADDONS.md) 也有汇总。

## 内容

### 1. 棒贴图
以两张手绘底稿（控制棒 / 燃料棒顶盖）为模板重绘，覆盖 NTM 同名贴图，覆盖全部衍生列：

- 控制棒（多色）：`rbmk_control` + `_red` / `_yellow` / `_green` / `_blue` / `_purple`
- 控制棒列顶：`rbmk_control_top` / `_auto_top` / `_mod_top` / `_reasim_top` / `_reasim_auto_top`
- 燃料顶盖（慢化同款）：`rbmk_element_cover_top` / `_mod_cover_top` / `_reasim_cover_top` / `_reasim_mod_cover_top`

### 2. 控制棒“能拔、但不抬起来”
`level` 是物理量（反应性倍率、控制台读数、reasim 耗电都靠它），**本 mod 完全不碰**，
服务端照旧按 `speed=0.00277/tick`（约 18 秒）把 `level` 推向 `targetLevel`。

NTM 的 `RenderRBMKControlRod` 只有一句位移：

```java
double lvl = lastLevel + (level - lastLevel) * partialTicks;
GlStateManager.translate(0, lvl, 0);
GroupHandle("Lid").render();
```

本 mod 把这个 TESR 包了一层：渲染那一帧把 `level` / `lastLevel` 临时归零，画完立刻写回。
于是**模型始终停在闭合位置，棒子不会抬起来**，而 `level` 的变化速度和反应堆行为与安装前
一模一样。纯客户端、纯渲染，服务端不需要装；NTM 缺席或结构变化时静默退回原版表现。

### 3. RBMK 顶盖：薄片 → 完整方块
NTM 把盖在反应堆柱顶的顶盖画成 0.25 格高的薄片；主 mod（HBMZZ）掀盖时飞出去的
板子也是同样的薄片。本 mod 用 coremod 在类加载前把两处厚度常量 `0.25F` 改成
`1.0F`，两种顶盖都变成 1×1×1 的完整方块，顶面/侧面贴图沿用本 mod 的重绘贴图。

- **静态顶盖**：patch `com.hbm.render.model.AbstractRBMKLiddedBakedModel.addLidBox`
- **飞盖**：patch `com.hbmzz.client.RenderRbmkLid`

**只改几何，不碰逻辑**：跳棒（诅咒版的 `leafia$damage`）、掀盖时序、顶盖元数据
一律不动。两个目标类各只有一处 `0.25F`，patch 按常量匹配（不依赖方法名的混淆），
命中数不是 1 就整类放弃、退回原版。类不存在（没装 NTM / 没装主 mod）时 transformer
根本不触发，无需两个 mod 同时在场。

## 构建

```bash
./gradlew build --offline
```

产物在 `build/libs/hbmzz-rbmk-<version>.jar`。

## 许可
与上游一致，GPL-3.0。贴图派生自 HBM's Nuclear Tech Mod（GPL-3.0）。
