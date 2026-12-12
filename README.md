# HBMZZ-RBMK

HBMZZ 的独立 RBMK 附属 mod（不并入 HBMZZ 主 mod）。modid `hbmzzrbmk`。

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

## 构建

```bash
./gradlew build --offline
```

产物在 `build/libs/hbmzz-rbmk-<version>.jar`。

## 许可
与上游一致，GPL-3.0。贴图派生自 HBM's Nuclear Tech Mod（GPL-3.0）。
